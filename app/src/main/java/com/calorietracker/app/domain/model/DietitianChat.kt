package com.calorietracker.app.domain.model

enum class ChatRole {
  USER,
  ASSISTANT
}

/** JPEG payload, already downscaled and base64-encoded (no line wraps). */
data class ChatImage(val base64: String, val mimeType: String = "image/jpeg")

/** One message in the provider-facing conversation history. */
data class ChatTurn(val role: ChatRole, val text: String, val image: ChatImage? = null)

/**
 * ASK = dietitian needs more info, FINAL = meal estimate is ready, CHAT = no meal involved,
 * PROPOSAL = the profile interview is done and targets are ready for the user to apply.
 */
enum class ReplyStatus {
  ASK,
  FINAL,
  CHAT,
  PROPOSAL
}

enum class MemoryOp {
  ADD,
  UPDATE,
  DELETE
}

data class MemoryUpdate(val op: MemoryOp, val id: Long?, val category: String, val content: String)

/**
 * A complete profile and daily targets worked out by the dietitian. Nothing is saved until applied.
 */
data class ProfileProposal(
  val dateOfBirth: String,
  val gender: String,
  val heightCm: Float,
  val weightKg: Float,
  val targetWeightKg: Float,
  val activityLevel: String,
  val goalType: String,
  val weeklyRateKg: Float,
  val cuisine: String,
  val dietType: String,
  val calories: Int,
  val proteinGrams: Float,
  val carbsGrams: Float,
  val fatGrams: Float,
  val waterLiters: Float,
  val creatineGrams: Float
)

data class DietitianReply(
  val status: ReplyStatus,
  val message: String,
  val questions: List<String> = emptyList(),
  val meal: Meal? = null,
  val memoryUpdates: List<MemoryUpdate> = emptyList(),
  /** Current body weight if the user reported it in this message. */
  val weightKg: Float? = null,
  /** Set only when [status] is [ReplyStatus.PROPOSAL]. */
  val profile: ProfileProposal? = null,
  /** Up to four short answers the user can tap instead of typing, e.g. "Male" / "Female". */
  val options: List<String> = emptyList()
)
