package com.calorietracker.app.domain.usecase

import com.calorietracker.app.domain.model.ProfileProposal
import com.calorietracker.app.domain.util.ageOn
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The standard formula result next to a dietitian proposal, with the calories actually offered
 * (never below the safe floor) and a plain-language list of anything the user should look at.
 */
data class ProposalReview(
  val formula: NutritionPlan,
  val calories: Int,
  val warnings: List<String>
)

/**
 * Sanity-checks AI-proposed targets against [GoalPlanner] before the user is asked to apply them.
 */
class ProposalReviewer(private val planner: GoalPlanner = GoalPlanner()) {

  fun review(proposal: ProfileProposal, today: LocalDate): ProposalReview {
    val age = ageOn(proposal.dateOfBirth, today) ?: DEFAULT_AGE
    val formula =
      planner.plan(
        PlanInput(
          weightKg = proposal.weightKg,
          heightCm = proposal.heightCm,
          age = age,
          gender = proposal.gender,
          activity = ActivityLevel.fromName(proposal.activityLevel),
          goal = GoalType.fromName(proposal.goalType),
          targetWeightKg = proposal.targetWeightKg,
          weeklyRateKg = proposal.weeklyRateKg
        )
      )
    val warnings = formula.warnings.toMutableList()

    val floor = GoalPlanner.floorFor(proposal.gender)
    var calories = proposal.calories
    if (calories < floor) {
      warnings += "Calories were raised to $floor kcal, the lowest generally considered safe."
      calories = floor
    }

    val gap = abs(calories - formula.targetCalories) / formula.targetCalories.toFloat()
    if (gap > MAX_DEVIATION) {
      warnings +=
        "These calories are ${(gap * PERCENT).roundToInt()}% away from the standard formula " +
          "(${formula.targetCalories} kcal). Check that your activity and goal are right."
    }
    return ProposalReview(formula, calories, warnings)
  }

  private companion object {
    const val MAX_DEVIATION = 0.15f
    const val PERCENT = 100
    const val DEFAULT_AGE = 30
  }
}
