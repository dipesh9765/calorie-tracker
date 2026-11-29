package com.calorietracker.app.domain.model

/**
 * Enumeration of supported AI provider backends for natural language meal parsing.
 *
 * Each provider corresponds to a distinct REST API integration (Google Gemini, OpenAI, or Anthropic
 * Claude).
 *
 * @property displayName User-facing title displayed in setting screens and UI dropdowns.
 */
enum class AiProviderType(val displayName: String) {
  /** Google Gemini API (`gemini-3.8-flash`, falling back to `gemini-3.6-flash`) */
  GEMINI("Gemini"),

  /** OpenAI Chat Completions API (`gpt-6-luna`) */
  OPENAI("OpenAI"),

  /** Anthropic Messages API (`claude-sonnet-5-5`) */
  CLAUDE("Claude");

  companion object {
    /**
     * Resolves an [AiProviderType] enum from a string name, defaulting to [GEMINI] if unrecognised.
     *
     * @param name Name string to match against [displayName].
     * @return Resolved [AiProviderType].
     */
    fun fromString(name: String): AiProviderType {
      return entries.find { it.displayName.equals(name, ignoreCase = true) } ?: GEMINI
    }
  }
}
