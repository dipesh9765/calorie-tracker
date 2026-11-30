package com.calorietracker.app.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.calorietracker.app.data.model.UserProfile
import com.calorietracker.app.data.remote.adapter.ClaudeAdapter
import com.calorietracker.app.data.remote.adapter.GeminiAdapter
import com.calorietracker.app.data.remote.adapter.OpenAiAdapter
import com.calorietracker.app.data.security.SecretCipher
import com.calorietracker.app.domain.model.AiProviderType
import com.calorietracker.app.domain.repository.IUserProfileRepository
import com.google.gson.Gson
import com.google.gson.JsonParseException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Persists the [UserProfile] locally and publishes every change as a [StateFlow].
 *
 * The AI provider API keys are never written in plain text: the profile JSON is stored with the
 * keys blanked out, and each key is encrypted separately through [SecretCipher]. A profile saved by
 * an older version (keys inside the JSON) is migrated the first time it is read.
 */
@Singleton
class UserProfileRepository
@Inject
constructor(
  @Named(PROFILE_PREFS) private val prefs: SharedPreferences,
  private val gson: Gson,
  private val cipher: SecretCipher
) : IUserProfileRepository {

  private val state = MutableStateFlow(load())
  override val profile: StateFlow<UserProfile> = state.asStateFlow()

  override suspend fun update(profile: UserProfile) {
    withContext(Dispatchers.IO) { persist(profile) }
    state.value = profile
  }

  private fun load(): UserProfile {
    val stored = parseStored()?.let(::upgradeOldDefaultModels) ?: return UserProfile()
    val hasLegacyKeys = SECRETS.any { it.get(stored).isNotBlank() }
    if (hasLegacyKeys) {
      // Pre-encryption data: move the keys into encrypted storage and drop them from the JSON.
      persist(stored)
      return dropRemovedProviders(stored)
    }
    val withKeys = SECRETS.fold(stored) { p, secret -> secret.set(p, readSecret(secret.id)) }
    return dropRemovedProviders(withKeys)
  }

  /**
   * DeepSeek support was removed. A profile that still points at it is moved to Gemini and its
   * orphaned encrypted key is deleted, so the provider picker never shows an unknown selection.
   */
  private fun dropRemovedProviders(profile: UserProfile): UserProfile {
    if (prefs.contains(REMOVED_DEEPSEEK_SECRET)) prefs.edit { remove(REMOVED_DEEPSEEK_SECRET) }
    val removed = profile.primaryAiProvider.equals(REMOVED_PROVIDER, ignoreCase = true)
    if (!removed) return profile
    return profile.copy(primaryAiProvider = AiProviderType.GEMINI.displayName).also { persist(it) }
  }

  /**
   * Profiles store the model name, so a newer default never reaches existing users on its own. A
   * model that still equals a previous default is replaced; any name the user typed is kept.
   */
  private fun upgradeOldDefaultModels(profile: UserProfile): UserProfile =
    profile.copy(
      geminiModel = upgraded(profile.geminiModel, OLD_GEMINI_MODELS, GeminiAdapter.DEFAULT_MODEL),
      openAiModel = upgraded(profile.openAiModel, OLD_OPENAI_MODELS, OpenAiAdapter.DEFAULT_MODEL),
      claudeModel = upgraded(profile.claudeModel, OLD_CLAUDE_MODELS, ClaudeAdapter.DEFAULT_MODEL)
    )

  private fun upgraded(stored: String, previousDefaults: Set<String>, current: String) =
    if (stored.trim() in previousDefaults) current else stored

  private fun parseStored(): UserProfile? {
    val json = prefs.getString(KEY_PROFILE, null) ?: return null
    return try {
      gson.fromJson(json, UserProfile::class.java)
    } catch (_: JsonParseException) {
      null
    }
  }

  private fun persist(profile: UserProfile) {
    val blanked = SECRETS.fold(profile) { p, secret -> secret.set(p, "") }
    prefs.edit {
      putString(KEY_PROFILE, gson.toJson(blanked))
      SECRETS.forEach { secret ->
        val value = secret.get(profile)
        if (value.isBlank()) remove(secret.prefKey)
        else putString(secret.prefKey, cipher.encrypt(value))
      }
    }
  }

  private fun readSecret(id: String): String {
    val token = prefs.getString(SECRET_PREFIX + id, null) ?: return ""
    return cipher.decrypt(token).orEmpty()
  }

  /** One encrypted field of [UserProfile]. */
  private class Secret(
    val id: String,
    val get: (UserProfile) -> String,
    val set: (UserProfile, String) -> UserProfile
  ) {
    val prefKey = SECRET_PREFIX + id
  }

  companion object {
    const val PROFILE_PREFS = "profile_prefs"
    const val PREFS_NAME = "user_profile_prefs"
    private const val KEY_PROFILE = "key_user_profile"
    private const val SECRET_PREFIX = "secret_"
    private const val REMOVED_PROVIDER = "DeepSeek"
    private val OLD_GEMINI_MODELS = setOf("gemini-3.6-flash", "gemini-3.5-flash")
    private val OLD_OPENAI_MODELS = setOf("gpt-4o-mini")
    private val OLD_CLAUDE_MODELS = setOf("claude-3-5-sonnet-20240620")
    private const val REMOVED_DEEPSEEK_SECRET = SECRET_PREFIX + "deepseek"

    private val SECRETS =
      listOf(
        Secret("gemini", { it.geminiApiKey }, { p, v -> p.copy(geminiApiKey = v) }),
        Secret("openai", { it.openAiApiKey }, { p, v -> p.copy(openAiApiKey = v) }),
        Secret("claude", { it.claudeApiKey }, { p, v -> p.copy(claudeApiKey = v) })
      )
  }
}
