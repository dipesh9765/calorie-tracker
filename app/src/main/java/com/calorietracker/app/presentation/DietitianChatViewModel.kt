package com.calorietracker.app.presentation

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calorietracker.app.data.model.TargetsSource
import com.calorietracker.app.data.model.UserProfile
import com.calorietracker.app.data.repository.DietitianChatRepository
import com.calorietracker.app.data.repository.DietitianContext
import com.calorietracker.app.data.repository.MemoryRepository
import com.calorietracker.app.data.repository.WeightRepository
import com.calorietracker.app.domain.model.ChatImage
import com.calorietracker.app.domain.model.ChatRole
import com.calorietracker.app.domain.model.ChatTurn
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.domain.model.ProfileProposal
import com.calorietracker.app.domain.model.ReplyStatus
import com.calorietracker.app.domain.repository.IMealRepository
import com.calorietracker.app.domain.repository.IUserProfileRepository
import com.calorietracker.app.domain.usecase.GoalPlanner
import com.calorietracker.app.domain.usecase.ProposalReview
import com.calorietracker.app.domain.usecase.ProposalReviewer
import com.calorietracker.app.domain.usecase.toPlanInput
import com.calorietracker.app.domain.usecase.withPlan
import com.calorietracker.app.domain.util.ageOn
import com.calorietracker.app.domain.util.daysAgoIso
import com.calorietracker.app.domain.util.todayIso
import com.calorietracker.app.util.ImageEncoder
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MealCardState {
  PENDING,
  SAVED,
  SUPERSEDED
}

data class ChatMessageUi(
  val id: Long,
  val role: ChatRole,
  val text: String,
  val image: ChatImage? = null,
  val questions: List<String> = emptyList(),
  val meal: Meal? = null,
  val mealState: MealCardState = MealCardState.PENDING,
  val memoryNotes: List<String> = emptyList(),
  /** Tap-to-answer suggestions; only shown while this is the latest message. */
  val options: List<String> = emptyList(),
  val proposal: ProfileProposal? = null,
  val proposalReview: ProposalReview? = null,
  /** Reuses [MealCardState]: SAVED means the targets were applied to the profile. */
  val proposalState: MealCardState = MealCardState.PENDING,
  val isError: Boolean = false,
  /** What is replayed to the provider on later turns. */
  val historyText: String = text
)

/**
 * Holds one dietitian conversation: user turns (text + optional photo), the dietitian's clarifying
 * questions, and finally a meal estimate the user can save. Kept in memory; "New chat" resets it.
 */
@HiltViewModel
class DietitianChatViewModel
@Inject
constructor(
  @ApplicationContext private val appContext: Context,
  private val mealRepository: IMealRepository,
  private val memoryRepository: MemoryRepository,
  private val weightRepository: WeightRepository,
  private val profileRepository: IUserProfileRepository,
  private val chatRepository: DietitianChatRepository,
  private val clock: Clock
) : ViewModel() {

  private val _messages = MutableStateFlow<List<ChatMessageUi>>(emptyList())
  val messages: StateFlow<List<ChatMessageUi>> = _messages.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  private val _pendingImage = MutableStateFlow<ChatImage?>(null)
  val pendingImage: StateFlow<ChatImage?> = _pendingImage.asStateFlow()

  private val _profileSetup = MutableStateFlow(false)
  /** True while the dietitian is interviewing the user to build their profile. */
  val profileSetup: StateFlow<Boolean> = _profileSetup.asStateFlow()

  private val planner = GoalPlanner()
  private val reviewer = ProposalReviewer(planner)
  private var nextId = 1L
  private var stashedChat: List<ChatMessageUi> = emptyList()
  private var stashedSetup: List<ChatMessageUi> = emptyList()

  fun attachImage(uri: Uri) {
    viewModelScope.launch {
      val resolver = appContext.contentResolver
      val encoded = withContext(Dispatchers.Default) { ImageEncoder.encode(resolver, uri) }
      if (encoded != null) {
        _pendingImage.value = encoded
      } else {
        appendError("Couldn't read that image. Please try another one.")
      }
    }
  }

  fun clearImage() {
    _pendingImage.value = null
  }

  /** Clears the visible conversation; in setup mode this restarts the interview. */
  fun newChat() {
    if (_isLoading.value) return
    if (_profileSetup.value) {
      startProfileSetup()
      return
    }
    _messages.value = emptyList()
    _pendingImage.value = null
  }

  /** Starts a fresh conversation in which the dietitian interviews the user to build a profile. */
  fun startProfileSetup() {
    if (_isLoading.value) return
    if (!_profileSetup.value) stashedChat = _messages.value
    stashedSetup = emptyList()
    _messages.value = emptyList()
    _pendingImage.value = null
    _profileSetup.value = true
    send(SETUP_OPENER)
  }

  /** Shows the normal chat again; an unfinished interview is kept for when the user returns. */
  fun showChat() {
    if (!_profileSetup.value || _isLoading.value) return
    stashedSetup = _messages.value
    _messages.value = stashedChat
    _pendingImage.value = null
    _profileSetup.value = false
  }

  /** Shows the interview, resuming an earlier one or starting a new one. */
  fun showSetup() {
    if (_profileSetup.value || _isLoading.value) return
    if (stashedSetup.isEmpty()) {
      startProfileSetup()
      return
    }
    stashedChat = _messages.value
    _messages.value = stashedSetup
    _pendingImage.value = null
    _profileSetup.value = true
  }

  fun send(rawText: String) {
    val image = _pendingImage.value
    val text =
      rawText.trim().ifEmpty { if (image != null) "What are the calories in this meal?" else "" }
    if (text.isEmpty() || _isLoading.value) return

    _messages.update { it + ChatMessageUi(nextId++, ChatRole.USER, text, image) }
    _pendingImage.value = null
    _isLoading.value = true

    viewModelScope.launch {
      val profile = profileRepository.profile.value
      val provider = profile.provider
      val reply =
        chatRepository.reply(
          turns = historyForProvider(),
          provider = provider,
          apiKey = profile.apiKeyFor(provider),
          modelName = profile.modelFor(provider),
          context = buildContext(profile, _profileSetup.value)
        )

      reply
        .onSuccess { r ->
          val notes =
            runCatching { memoryRepository.apply(r.memoryUpdates) }.getOrDefault(emptyList()) +
              listOfNotNull(r.weightKg?.let { recordWeight(it, profile) })
          _messages.update { list ->
            // A new estimate replaces any earlier unsaved one.
            val base =
              if (r.status == ReplyStatus.FINAL) {
                list.map {
                  if (it.meal != null && it.mealState == MealCardState.PENDING) {
                    it.copy(mealState = MealCardState.SUPERSEDED)
                  } else {
                    it
                  }
                }
              } else {
                list
              }
            val review = r.profile?.let { reviewer.review(it, LocalDate.now(clock)) }
            val withoutOldProposals =
              if (r.profile != null) {
                base.map {
                  if (it.proposal != null && it.proposalState == MealCardState.PENDING) {
                    it.copy(proposalState = MealCardState.SUPERSEDED)
                  } else {
                    it
                  }
                }
              } else {
                base
              }
            withoutOldProposals +
              ChatMessageUi(
                id = nextId++,
                role = ChatRole.ASSISTANT,
                text = r.message,
                questions = r.questions,
                meal = r.meal,
                memoryNotes = notes,
                options = r.options,
                proposal = r.profile,
                proposalReview = review,
                historyText = historyTextFor(r.message, r.questions, r.meal, r.profile, review)
              )
          }
        }
        .onFailure { appendError(it.localizedMessage ?: "Something went wrong. Please retry.") }
      _isLoading.value = false
    }
  }

  /** Logs a weight reported in chat, refreshes the targets, and returns a note for the chat. */
  private suspend fun recordWeight(weightKg: Float, profile: UserProfile): String? =
    withContext(Dispatchers.IO) {
      runCatching {
          val added = weightRepository.logIfChanged(weightKg)
          if (!added) return@runCatching null
          var updated = profile.copy(weightKg = weightKg)
          // Targets the user or the dietitian chose are theirs to change; only formula targets
          // follow
          // the weight automatically.
          val recalculate = profile.profileConfigured && profile.source == TargetsSource.FORMULA
          if (recalculate) {
            updated = updated.withPlan(planner.plan(updated.toPlanInput(LocalDate.now(clock))))
          }
          profileRepository.update(updated)
          if (recalculate && updated.targetDailyCalories != profile.targetDailyCalories) {
            "Logged ${"%.1f".format(weightKg)} kg. New targets: ${updated.targetDailyCalories} kcal, " +
              "${updated.targetDailyProteinGrams.toInt()} g protein"
          } else {
            "Logged ${"%.1f".format(weightKg)} kg"
          }
        }
        .getOrNull()
    }

  fun saveMeal(messageId: Long) {
    val msg = _messages.value.find { it.id == messageId } ?: return
    val meal = msg.meal ?: return
    if (msg.mealState != MealCardState.PENDING) return
    // Flip the state first so a double tap can't insert the meal twice.
    _messages.update { list ->
      list.map { if (it.id == messageId) it.copy(mealState = MealCardState.SAVED) else it }
    }
    viewModelScope.launch {
      withContext(Dispatchers.IO) { mealRepository.insertMeal(meal.copy(action = "CREATE")) }
    }
  }

  /** Writes an accepted proposal into the profile, logs the weight and ends the interview. */
  fun applyProposal(messageId: Long) {
    val msg = _messages.value.find { it.id == messageId } ?: return
    val proposal = msg.proposal ?: return
    val review = msg.proposalReview ?: return
    if (msg.proposalState != MealCardState.PENDING) return
    // Flip the state first so a double tap can't apply twice.
    setProposalState(messageId, MealCardState.SAVED)

    viewModelScope.launch {
      val result =
        withContext(Dispatchers.IO) {
          runCatching {
            // Read the profile now, not before the network call, so edits made meanwhile survive.
            val current = profileRepository.profile.value
            val today = LocalDate.now(clock)
            profileRepository.update(
              current.copy(
                dateOfBirth = proposal.dateOfBirth,
                age = ageOn(proposal.dateOfBirth, today) ?: current.age,
                gender = proposal.gender,
                heightCm = proposal.heightCm,
                weightKg = proposal.weightKg,
                targetWeightKg = proposal.targetWeightKg,
                activityLevel = proposal.activityLevel,
                goalType = proposal.goalType,
                weeklyRateKg = proposal.weeklyRateKg,
                cuisine = proposal.cuisine,
                dietType = proposal.dietType,
                bmrCalories = review.formula.bmr,
                tdeeMaintenanceCalories = review.formula.tdee,
                targetDailyCalories = review.calories,
                targetDailyProteinGrams = proposal.proteinGrams,
                targetDailyCarbsGrams = proposal.carbsGrams,
                targetDailyFatGrams = proposal.fatGrams,
                targetWaterLiters = proposal.waterLiters,
                targetDailyCreatineGrams = proposal.creatineGrams,
                targetsSource = TargetsSource.AI.name,
                profileConfigured = true
              )
            )
            weightRepository.logIfChanged(proposal.weightKg)
          }
        }
      if (result.isSuccess) {
        _profileSetup.value = false
        _messages.update {
          it +
            ChatMessageUi(
              id = nextId++,
              role = ChatRole.ASSISTANT,
              text =
                "Done. Your profile and targets are saved: ${review.calories} kcal and " +
                  "${proposal.proteinGrams.toInt()} g protein a day. Tell me whenever your " +
                  "weight, training or goal changes and I will update them."
            )
        }
      } else {
        setProposalState(messageId, MealCardState.PENDING)
        appendError("Couldn't save your profile. Please tap Apply again.")
      }
    }
  }

  private fun setProposalState(messageId: Long, state: MealCardState) {
    _messages.update { list ->
      list.map { if (it.id == messageId) it.copy(proposalState = state) else it }
    }
  }

  private fun appendError(text: String) {
    _messages.update { it + ChatMessageUi(nextId++, ChatRole.ASSISTANT, text, isError = true) }
  }

  /** Error bubbles stay out of the history; only the 2 most recent photos are re-sent. */
  private fun historyForProvider(): List<ChatTurn> {
    // Providers require the conversation to open with a user turn.
    val turns =
      _messages.value
        .filterNot { it.isError }
        .takeLast(MAX_HISTORY)
        .dropWhile { it.role != ChatRole.USER }
    val imageIdsToKeep =
      turns.filter { it.image != null }.takeLast(MAX_IMAGES_IN_HISTORY).map { it.id }.toSet()
    return turns.map {
      ChatTurn(it.role, it.historyText, if (it.id in imageIdsToKeep) it.image else null)
    }
  }

  /**
   * Plain-text replay of an assistant turn, including the estimate so later turns can refine it.
   */
  private fun historyTextFor(
    message: String,
    questions: List<String>,
    meal: Meal?,
    proposal: ProfileProposal? = null,
    review: ProposalReview? = null
  ): String {
    val parts = mutableListOf(message)
    if (questions.isNotEmpty()) {
      parts += questions.mapIndexed { i, q -> "${i + 1}. $q" }.joinToString("\n")
    }
    if (meal != null) {
      parts +=
        "[Estimate: ${meal.foodName}, ${meal.portionDescription}: ${meal.calories} kcal, " +
          "${meal.proteinGrams} g protein, ${meal.carbsGrams} g carbs, ${meal.fatGrams} g fat]"
    }
    if (proposal != null && review != null) {
      parts +=
        "[Proposal: ${review.calories} kcal, ${proposal.proteinGrams.toInt()} g protein, " +
          "${proposal.carbsGrams.toInt()} g carbs, ${proposal.fatGrams.toInt()} g fat, " +
          "${proposal.waterLiters} L water; ${proposal.gender}, born ${proposal.dateOfBirth}, " +
          "${proposal.heightCm} cm, ${proposal.weightKg} kg, goal ${proposal.goalType}, " +
          "activity ${proposal.activityLevel}]"
    }
    return parts.joinToString("\n")
  }

  private suspend fun buildContext(profile: UserProfile, interview: Boolean): DietitianContext =
    withContext(Dispatchers.IO) {
      val today = clock.todayIso()
      val yesterday = clock.daysAgoIso(1)
      val meals = mealRepository.getAllMeals().first()
      DietitianContext(
        profile = profile,
        memories = memoryRepository.getAll(),
        todayIso = today,
        yesterdayIso = yesterday,
        dayOfWeek =
          LocalDate.now(clock).dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
        todaySummary = summarize(meals.filter { it.dateIso == today }, "Nothing logged yet."),
        yesterdaySummary = summarize(meals.filter { it.dateIso == yesterday }, "Nothing logged."),
        weekSummary = weekSummary(meals),
        weightTrend = weightRepository.trendSummary(),
        interview = interview
      )
    }

  private fun summarize(meals: List<Meal>, empty: String): String {
    if (meals.isEmpty()) return empty
    val protein = meals.sumOf { it.proteinGrams.toDouble() }
    val items =
      meals.joinToString("; ") {
        "${it.foodName} (${it.calories} kcal, ${"%.0f".format(it.proteinGrams)} g protein)"
      }
    return "${meals.sumOf { it.calories }} kcal, ${"%.0f".format(protein)} g protein. $items"
  }

  private fun weekSummary(meals: List<Meal>): String =
    (WEEK_DAYS - 1 downTo 0).joinToString("\n") { daysAgo ->
      val day = clock.daysAgoIso(daysAgo.toLong())
      val dayMeals = meals.filter { it.dateIso == day }
      if (dayMeals.isEmpty()) {
        "$day: nothing logged"
      } else {
        "$day: ${dayMeals.sumOf { it.calories }} kcal, " +
          "${"%.0f".format(dayMeals.sumOf { it.proteinGrams.toDouble() })} g protein"
      }
    }

  private companion object {
    const val MAX_HISTORY = 24
    const val MAX_IMAGES_IN_HISTORY = 2
    const val WEEK_DAYS = 7
    const val SETUP_OPENER = "Hi! Please help me set up my profile and daily targets."
  }
}
