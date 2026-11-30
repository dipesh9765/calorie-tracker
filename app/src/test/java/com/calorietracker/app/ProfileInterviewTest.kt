package com.calorietracker.app

import com.calorietracker.app.data.model.TargetsSource
import com.calorietracker.app.data.model.UserProfile
import com.calorietracker.app.data.repository.DietitianContext
import com.calorietracker.app.data.repository.DietitianPrompt
import com.calorietracker.app.data.repository.DietitianReplyParser
import com.calorietracker.app.domain.model.ProfileProposal
import com.calorietracker.app.domain.model.ReplyStatus
import com.calorietracker.app.domain.usecase.ProposalReviewer
import com.calorietracker.app.domain.usecase.toPlanInput
import com.calorietracker.app.domain.util.ageOn
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileInterviewTest {

  private val today = "2026-10-26"
  private val todayDate = LocalDate.parse(today)

  // ---------- date of birth to age ----------

  @Test
  fun `age counts whole years and a birthday counts on the day itself`() {
    assertEquals(28, ageOn("1998-03-14", todayDate))
    assertEquals(28, ageOn("1998-10-26", todayDate))
    assertEquals(27, ageOn("1998-10-27", todayDate))
  }

  @Test
  fun `a leap day birthday is reached on 1 March in a non leap year`() {
    assertEquals(21, ageOn("2004-02-29", LocalDate.parse("2026-02-28")))
    assertEquals(22, ageOn("2004-02-29", LocalDate.parse("2026-03-01")))
  }

  @Test
  fun `blank malformed impossible and future dates have no age`() {
    listOf("", "yesterday", "1998-02-30", "14/03/1998", "2027-01-01").forEach {
      assertNull(it, ageOn(it, todayDate))
    }
  }

  @Test
  fun `profile age comes from the date of birth and falls back to the stored age`() {
    assertEquals(28, UserProfile(age = 40, dateOfBirth = "1998-03-14").ageYears(todayDate))
    assertEquals(40, UserProfile(age = 40).ageYears(todayDate))
    assertEquals(40, UserProfile(age = 40, dateOfBirth = "garbage").ageYears(todayDate))
  }

  @Test
  fun `the plan uses the age worked out from the date of birth`() {
    val profile = UserProfile(age = 99, dateOfBirth = "1998-03-14")
    assertEquals(28, profile.toPlanInput(todayDate).age)
  }

  // ---------- profile model ----------

  @Test
  fun `macro targets are derived unless carbs and fat were stored`() {
    val derived = UserProfile(targetDailyCalories = 2000, targetDailyProteinGrams = 110f)
    assertTrue(derived.macroTargets().carbsGrams > 0f)

    val stored = derived.copy(targetDailyCarbsGrams = 250f, targetDailyFatGrams = 60f)
    assertEquals(250f, stored.macroTargets().carbsGrams, 0.001f)
    assertEquals(60f, stored.macroTargets().fatGrams, 0.001f)
  }

  @Test
  fun `unknown target source reads as FORMULA`() {
    assertEquals(TargetsSource.FORMULA, UserProfile(targetsSource = "???").source)
    assertEquals(TargetsSource.AI, UserProfile(targetsSource = "AI").source)
  }

  // ---------- proposal parsing ----------

  private fun proposalJson(profileOverrides: String = "", status: String = "PROPOSAL") =
    """
    {"status":"$status","message":"Maintenance is about 2,700 kcal.","questions":[],
     "profile":{"dateOfBirth":"1998-03-14","gender":"male","heightCm":176,"weightKg":84,
       "targetWeightKg":78,"activityLevel":"moderate","goalType":"lose","weeklyRateKg":0.4,
       "cuisine":"Indian","dietType":"Eggetarian","calories":2300,"proteinGrams":150,
       "carbsGrams":260,"fatGrams":65,"waterLiters":2.9,"creatineGrams":5$profileOverrides},
     "memoryUpdates":[{"op":"ADD","id":null,"category":"Supplement","content":"Takes creatine, 5 g"}]}
    """
      .trimIndent()

  @Test
  fun `a complete proposal is parsed and normalised`() {
    val r = DietitianReplyParser.parse(proposalJson(), today)

    assertEquals(ReplyStatus.PROPOSAL, r.status)
    val p = r.profile!!
    assertEquals("1998-03-14", p.dateOfBirth)
    assertEquals("Male", p.gender)
    assertEquals("MODERATE", p.activityLevel)
    assertEquals("LOSE", p.goalType)
    assertEquals(2300, p.calories)
    assertEquals(150f, p.proteinGrams, 0.001f)
    assertEquals(1, r.memoryUpdates.size)
  }

  @Test
  fun `missing carbs fat and water are derived`() {
    val raw =
      """{"status":"PROPOSAL","message":"ok","profile":{"dateOfBirth":"1998-03-14","gender":"Female",
        "heightCm":165,"weightKg":60,"goalType":"MAINTAIN","calories":1900,"proteinGrams":100}}"""
    val p = DietitianReplyParser.parse(raw, today).profile!!

    assertTrue(p.carbsGrams > 0f)
    assertTrue(p.fatGrams > 0f)
    assertEquals(60f * 0.035f, p.waterLiters, 0.001f)
    assertEquals(0f, p.weeklyRateKg, 0.001f) // maintain means no pace
    assertEquals(60f, p.targetWeightKg, 0.001f)
  }

  @Test
  fun `out of range or incomplete proposals fall back to chat`() {
    val bad =
      listOf(
        proposalJson(",\"dateOfBirth\":\"2020-01-01\""), // 6 years old
        proposalJson(",\"dateOfBirth\":\"1998-02-30\""),
        proposalJson(",\"heightCm\":20"),
        proposalJson(",\"weightKg\":900"),
        proposalJson(",\"calories\":200"),
        proposalJson(",\"gender\":\"unsure\""),
        """{"status":"PROPOSAL","message":"Almost there"}"""
      )
    bad.forEach {
      val r = DietitianReplyParser.parse(it, today)
      assertEquals(it, ReplyStatus.CHAT, r.status)
      assertNull(it, r.profile)
    }
  }

  @Test
  fun `a profile object is ignored unless the status is PROPOSAL`() {
    val r = DietitianReplyParser.parse(proposalJson(status = "CHAT"), today)
    assertEquals(ReplyStatus.CHAT, r.status)
    assertNull(r.profile)
  }

  @Test
  fun `an invalid proposal with no message still says what is missing`() {
    val r = DietitianReplyParser.parse("""{"status":"PROPOSAL","profile":{}}""", today)
    assertEquals(ReplyStatus.CHAT, r.status)
    assertTrue(r.message.contains("date of birth"))
  }

  // ---------- safety net ----------

  private fun proposal(calories: Int = 2300, gender: String = "Male") =
    ProfileProposal(
      dateOfBirth = "1998-03-14",
      gender = gender,
      heightCm = 176f,
      weightKg = 84f,
      targetWeightKg = 78f,
      activityLevel = "MODERATE",
      goalType = "LOSE",
      weeklyRateKg = 0.4f,
      cuisine = "Indian",
      dietType = "Eggetarian",
      calories = calories,
      proteinGrams = 150f,
      carbsGrams = 260f,
      fatGrams = 65f,
      waterLiters = 2.9f,
      creatineGrams = 5f
    )

  private val reviewer = ProposalReviewer()

  @Test
  fun `calories close to the formula raise no warning`() {
    val formula = reviewer.review(proposal(), todayDate).formula.targetCalories
    val review = reviewer.review(proposal(calories = formula + 50), todayDate)

    assertEquals(formula + 50, review.calories)
    assertTrue(review.warnings.isEmpty())
  }

  @Test
  fun `calories far from the formula are flagged but kept`() {
    val formula = reviewer.review(proposal(), todayDate).formula.targetCalories
    val high = reviewer.review(proposal(calories = (formula * 1.4).toInt()), todayDate)

    assertEquals((formula * 1.4).toInt(), high.calories)
    assertTrue(high.warnings.any { it.contains("standard formula") })
  }

  @Test
  fun `calories below the safe floor are raised`() {
    val male = reviewer.review(proposal(calories = 1000), todayDate)
    assertEquals(1500, male.calories)
    assertTrue(male.warnings.any { it.contains("1500") })

    val female = reviewer.review(proposal(calories = 1000, gender = "Female"), todayDate)
    assertEquals(1200, female.calories)
  }

  // ---------- prompt ----------

  private fun context(interview: Boolean) =
    DietitianContext(
      profile = UserProfile(name = "Asha"),
      memories = emptyList(),
      todayIso = today,
      yesterdayIso = "2026-10-25",
      dayOfWeek = "Monday",
      todaySummary = "Nothing logged yet.",
      yesterdaySummary = "Nothing logged.",
      interview = interview
    )

  @Test
  fun `the interview prompt asks for date of birth and describes the proposal format`() {
    val prompt = DietitianPrompt.build(context(interview = true))

    assertTrue(prompt.contains("Date of birth"))
    assertTrue(prompt.contains("\"PROPOSAL\""))
    assertTrue(prompt.contains(today))
    assertTrue(prompt.contains("1500")) // the safe floors are quoted from GoalPlanner
    assertFalse(prompt.contains("FOOD LOG"))
  }

  @Test
  fun `the normal prompt is unchanged outside the interview`() {
    val prompt = DietitianPrompt.build(context(interview = false))

    assertTrue(prompt.contains("FOOD LOG"))
    assertFalse(prompt.contains("PROPOSAL"))
    assertNotNull(prompt)
  }
}
