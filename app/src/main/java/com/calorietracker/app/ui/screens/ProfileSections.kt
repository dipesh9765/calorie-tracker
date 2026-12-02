package com.calorietracker.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.data.local.WeightEntity
import com.calorietracker.app.data.model.TargetsSource
import com.calorietracker.app.data.model.UserProfile
import com.calorietracker.app.domain.model.AiProviderType
import com.calorietracker.app.domain.model.MacroTargets
import com.calorietracker.app.domain.usecase.ActivityLevel
import com.calorietracker.app.domain.usecase.GoalPlanner
import com.calorietracker.app.domain.usecase.GoalType
import com.calorietracker.app.domain.usecase.PlanInput
import com.calorietracker.app.domain.util.ageOn
import com.calorietracker.app.domain.util.parseIsoDate
import com.calorietracker.app.ui.components.KeyValueRow
import com.calorietracker.app.ui.components.LabeledField
import com.calorietracker.app.ui.components.PillRow
import com.calorietracker.app.ui.components.SectionTitle
import com.calorietracker.app.ui.components.SubText
import com.calorietracker.app.ui.components.TiffinButton
import com.calorietracker.app.ui.components.TiffinChip
import com.calorietracker.app.ui.components.TiffinPanel
import com.calorietracker.app.ui.components.TiffinSegmented
import com.calorietracker.app.ui.components.TiffinSwitch
import com.calorietracker.app.ui.components.TiffinTextField
import com.calorietracker.app.ui.theme.Tiffin
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private val DIET_TYPES =
  listOf("No restriction", "Vegetarian", "Eggetarian", "Vegan", "Pescatarian", "Jain")
private val RATES = listOf(0.25f, 0.5f, 0.75f, 1.0f)
private val planner = GoalPlanner()
private const val MIN_AGE = 12
private const val MAX_AGE = 100
private const val RECENT_WEIGHTS = 6

private fun UserProfile.detailsKey() =
  listOf(
    name,
    dateOfBirth,
    age,
    gender,
    heightCm,
    weightKg,
    targetWeightKg,
    goalType,
    weeklyRateKg,
    activityLevel,
    cuisine,
    dietType,
    targetsSource,
    targetDailyCalories,
    targetDailyProteinGrams
  )

private fun trimZero(v: Float): String = if (v % 1f == 0f) v.toInt().toString() else v.toString()

@Composable
private fun NumberInput(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  isError: Boolean = false,
  decimal: Boolean = true
) {
  TiffinTextField(
    value = value,
    onValueChange = onValueChange,
    placeholder = placeholder,
    modifier = modifier,
    isError = isError,
    keyboardOptions =
      KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number)
  )
}

@Composable
private fun Choices(options: List<String>, selected: String, onSelect: (String) -> Unit) {
  PillRow {
    options.forEach { option ->
      TiffinChip(
        text = option,
        onClick = { onSelect(option) },
        selected = option.equals(selected, ignoreCase = true)
      )
    }
  }
}

/** The editable details, the daily targets they produce, and the recent weigh-ins. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsAndTargets(
  profile: UserProfile,
  weightHistory: List<WeightEntity>,
  onSave: (UserProfile) -> Unit,
  onSetupWithDietitian: () -> Unit
) {
  val key = profile.detailsKey()
  var name by remember(key) { mutableStateOf(profile.name) }
  var dob by remember(key) { mutableStateOf(profile.dateOfBirth) }
  var showDobPicker by remember { mutableStateOf(false) }
  var keepAiTargets by remember(key) { mutableStateOf(profile.source == TargetsSource.AI) }
  var gender by remember(key) { mutableStateOf(profile.gender) }
  var height by remember(key) { mutableStateOf(trimZero(profile.heightCm)) }
  var weight by remember(key) { mutableStateOf(trimZero(profile.weightKg)) }
  var targetWeight by remember(key) { mutableStateOf(trimZero(profile.targetWeightKg)) }
  var goal by remember(key) { mutableStateOf(GoalType.fromName(profile.goalType)) }
  var rate by remember(key) { mutableFloatStateOf(profile.weeklyRateKg) }
  var activity by remember(key) { mutableStateOf(ActivityLevel.fromName(profile.activityLevel)) }
  var cuisine by remember(key) { mutableStateOf(profile.cuisine) }
  var diet by remember(key) { mutableStateOf(profile.dietType) }
  var manual by remember(key) { mutableStateOf(profile.source == TargetsSource.MANUAL) }
  var manualCalories by remember(key) { mutableStateOf(profile.targetDailyCalories.toString()) }
  var manualProtein by
    remember(key) { mutableStateOf(profile.targetDailyProteinGrams.toInt().toString()) }

  val today = remember { LocalDate.now() }
  // Profiles saved before date of birth existed keep their stored age until a date is picked.
  val ageV =
    (if (dob.isBlank()) profile.age else ageOn(dob, today))?.takeIf { it in MIN_AGE..MAX_AGE }
  val heightV = height.toFloatOrNull()?.takeIf { it in 100f..250f }
  val weightV = weight.toFloatOrNull()?.takeIf { it in 30f..300f }
  val targetV = targetWeight.toFloatOrNull()?.takeIf { it in 30f..300f }
  val valid = ageV != null && heightV != null && weightV != null && targetV != null

  val plan =
    if (valid) {
      planner.plan(PlanInput(weightV!!, heightV!!, ageV!!, gender, activity, goal, targetV!!, rate))
    } else {
      null
    }
  val manualCal = manualCalories.toIntOrNull()?.takeIf { it in 800..6000 }
  val manualPro = manualProtein.toFloatOrNull()?.takeIf { it in 20f..400f }
  val canSave = valid && (!manual || (manualCal != null && manualPro != null))

  if (showDobPicker) {
    val pickerState =
      rememberDatePickerState(
        initialSelectedDateMillis =
          parseIsoDate(dob)?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
      )
    DatePickerDialog(
      onDismissRequest = { showDobPicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let {
              dob = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
            }
            showDobPicker = false
          }
        ) {
          Text("OK")
        }
      },
      dismissButton = { TextButton(onClick = { showDobPicker = false }) { Text("Cancel") } }
    ) {
      DatePicker(state = pickerState)
    }
  }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    SectionTitle("About you")
    LabeledField("Name") {
      TiffinTextField(
        value = name,
        onValueChange = { name = it },
        placeholder = "What should your dietitian call you?"
      )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      LabeledField("Date of birth", Modifier.weight(1f)) {
        TiffinButton(
          text = dob.ifBlank { "Pick a date" },
          onClick = { showDobPicker = true },
          modifier = Modifier.fillMaxWidth()
        )
      }
      LabeledField("Height (cm)", Modifier.weight(1f)) {
        NumberInput(height, { height = it }, "170", isError = heightV == null)
      }
    }
    if (ageV != null) {
      SubText(
        "Age $ageV" + if (dob.isBlank()) ". Pick your date of birth for an exact age." else ""
      )
    }
    LabeledField("Sex") { Choices(listOf("Male", "Female"), gender) { gender = it } }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      LabeledField("Weight (kg)", Modifier.weight(1f)) {
        NumberInput(weight, { weight = it }, "70", isError = weightV == null)
      }
      LabeledField("Target weight (kg)", Modifier.weight(1f)) {
        NumberInput(targetWeight, { targetWeight = it }, "65", isError = targetV == null)
      }
    }
    LabeledField("Goal") {
      Choices(GoalType.entries.map { it.label }, goal.label) { label ->
        goal = GoalType.entries.first { it.label == label }
      }
    }
    if (goal != GoalType.MAINTAIN) {
      LabeledField("Pace (kg per week)") {
        Choices(RATES.map { trimZero(it) }, trimZero(rate)) { rate = it.toFloat() }
      }
    }
    LabeledField("Activity") {
      Choices(ActivityLevel.entries.map { it.label }, activity.label) { label ->
        activity = ActivityLevel.entries.first { it.label == label }
      }
    }
    SubText(activity.description)
    LabeledField("Usual cuisine") {
      TiffinTextField(
        value = cuisine,
        onValueChange = { cuisine = it },
        placeholder = "e.g. North Indian, South Indian, Mediterranean"
      )
    }
    LabeledField("How you eat") { Choices(DIET_TYPES, diet) { diet = it } }

    SectionTitle("Daily targets", modifier = Modifier.padding(top = 10.dp))
    TiffinPanel {
      if (keepAiTargets) {
        AiTargets(profile)
      } else if (plan != null) {
        val calories = if (manual && manualCal != null) manualCal else plan.targetCalories
        val protein = if (manual && manualPro != null) manualPro else plan.proteinGrams
        val macros = MacroTargets.from(calories, protein)
        TargetRows(
          calories,
          protein.toInt(),
          macros.carbsGrams.toInt(),
          macros.fatGrams.toInt(),
          plan.waterLiters
        )
      } else {
        Text(
          "Enter a valid date of birth, height and weights to see your targets.",
          color = Tiffin.colors.over,
          fontSize = 14.sp
        )
      }
    }
    TargetsHint(
      keepAiTargets,
      manual,
      plan?.let {
        "BMR ${it.bmr} kcal, maintenance ${it.tdee} kcal" +
          (it.weeksToGoal?.let { weeks -> ", about $weeks weeks to goal" } ?: "")
      }
    )
    if (!keepAiTargets) {
      plan?.warnings?.forEach { Text(it, color = Tiffin.colors.over, fontSize = 13.sp) }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        TiffinSwitch(checked = manual, onCheckedChange = { manual = it })
        Text("Set calories and protein myself", color = Tiffin.colors.ink2, fontSize = 14.sp)
      }
      if (manual) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          LabeledField("Calories", Modifier.weight(1f)) {
            NumberInput(
              manualCalories,
              { manualCalories = it },
              "2000",
              isError = manualCal == null,
              decimal = false
            )
          }
          LabeledField("Protein (g)", Modifier.weight(1f)) {
            NumberInput(
              manualProtein,
              { manualProtein = it },
              "110",
              isError = manualPro == null,
              decimal = false
            )
          }
        }
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      TiffinButton(
        text = "Save changes",
        primary = true,
        enabled = canSave,
        onClick = {
          val p = plan ?: return@TiffinButton
          onSave(
            profile.copy(
              name = name.trim(),
              dateOfBirth = dob,
              age = ageV!!,
              gender = gender,
              heightCm = heightV!!,
              weightKg = weightV!!,
              targetWeightKg = targetV!!,
              goalType = goal.name,
              weeklyRateKg = rate,
              activityLevel = activity.name,
              cuisine = cuisine.trim().ifBlank { "Indian" },
              dietType = diet,
              bmrCalories = p.bmr,
              tdeeMaintenanceCalories = p.tdee,
              targetDailyCalories =
                when {
                  keepAiTargets -> profile.targetDailyCalories
                  manual -> manualCal!!
                  else -> p.targetCalories
                },
              targetDailyProteinGrams =
                when {
                  keepAiTargets -> profile.targetDailyProteinGrams
                  manual -> manualPro!!
                  else -> p.proteinGrams
                },
              targetWaterLiters = if (keepAiTargets) profile.targetWaterLiters else p.waterLiters,
              targetDailyCarbsGrams = if (keepAiTargets) profile.targetDailyCarbsGrams else 0f,
              targetDailyFatGrams = if (keepAiTargets) profile.targetDailyFatGrams else 0f,
              targetsSource =
                when {
                  keepAiTargets -> TargetsSource.AI
                  manual -> TargetsSource.MANUAL
                  else -> TargetsSource.FORMULA
                }.name,
              profileConfigured = true
            )
          )
        }
      )
      TiffinButton("Re-profile with your dietitian", onSetupWithDietitian)
    }
    if (keepAiTargets) {
      TiffinButton("Use the formula instead", { keepAiTargets = false })
    }

    WeightHistory(weightHistory)
  }
}

@Composable
private fun TargetRows(calories: Int, protein: Int, carbs: Int, fat: Int, waterLiters: Float) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    KeyValueRow("Calories", "$calories kcal")
    KeyValueRow("Protein", "$protein g")
    KeyValueRow("Carbs", "$carbs g")
    KeyValueRow("Fat", "$fat g")
    KeyValueRow("Water", "${trimZero(waterLiters)} L")
  }
}

@Composable
private fun AiTargets(profile: UserProfile) {
  val macros = profile.macroTargets()
  TargetRows(
    profile.targetDailyCalories,
    profile.targetDailyProteinGrams.toInt(),
    macros.carbsGrams.toInt(),
    macros.fatGrams.toInt(),
    profile.targetWaterLiters
  )
}

@Composable
private fun TargetsHint(fromDietitian: Boolean, manual: Boolean, formula: String?) {
  val text =
    when {
      fromDietitian ->
        "Worked out by your dietitian from your answers. Your other details can change and " +
          "these stay the same until you redo the interview."
      manual -> "Set by you. Your dietitian will not change them."
      formula != null -> "$formula. Calculated from your details with the standard formula."
      else -> ""
    }
  if (text.isNotEmpty()) SubText(text)
}

@Composable
private fun WeightHistory(weights: List<WeightEntity>) {
  if (weights.isEmpty()) return
  Column(
    verticalArrangement = Arrangement.spacedBy(6.dp),
    modifier = Modifier.padding(top = 6.dp)
  ) {
    SectionTitle("Weight history")
    weights.take(RECENT_WEIGHTS).forEachIndexed { i, w ->
      val previous = weights.getOrNull(i + 1)
      val delta = previous?.let { w.weightKg - it.weightKg }
      KeyValueRow(
        w.dateIso,
        "${"%.1f".format(w.weightKg)} kg" +
          (delta?.let { " (${if (it > 0) "+" else ""}${"%.1f".format(it)})" } ?: "")
      )
    }
  }
}

private fun UserProfile.providerKey() =
  listOf(
    primaryAiProvider,
    geminiApiKey,
    openAiApiKey,
    claudeApiKey,
    geminiModel,
    openAiModel,
    claudeModel
  )

/** Which AI provider to use and its key and model. Keys are stored encrypted on the device. */
@Composable
fun ProviderSection(profile: UserProfile, onSave: (UserProfile) -> Unit) {
  val key = profile.providerKey()
  val providers = AiProviderType.entries
  var selected by remember(key) { mutableStateOf(profile.provider) }
  var geminiKey by remember(key) { mutableStateOf(profile.geminiApiKey) }
  var openAiKey by remember(key) { mutableStateOf(profile.openAiApiKey) }
  var claudeKey by remember(key) { mutableStateOf(profile.claudeApiKey) }
  var geminiModel by remember(key) { mutableStateOf(profile.geminiModel) }
  var openAiModel by remember(key) { mutableStateOf(profile.openAiModel) }
  var claudeModel by remember(key) { mutableStateOf(profile.claudeModel) }
  var showKey by remember { mutableStateOf(false) }

  val apiKey =
    when (selected) {
      AiProviderType.GEMINI -> geminiKey
      AiProviderType.OPENAI -> openAiKey
      AiProviderType.CLAUDE -> claudeKey
    }
  val model =
    when (selected) {
      AiProviderType.GEMINI -> geminiModel
      AiProviderType.OPENAI -> openAiModel
      AiProviderType.CLAUDE -> claudeModel
    }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SectionTitle("AI provider")
    TiffinSegmented(
      options = providers.map { it.displayName },
      selectedIndex = providers.indexOf(selected),
      onSelect = { selected = providers[it] }
    )
    LabeledField("API key") {
      TiffinTextField(
        value = apiKey,
        onValueChange = {
          when (selected) {
            AiProviderType.GEMINI -> geminiKey = it
            AiProviderType.OPENAI -> openAiKey = it
            AiProviderType.CLAUDE -> claudeKey = it
          }
        },
        placeholder = "Paste your ${selected.displayName} API key",
        visualTransformation =
          if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
      )
    }
    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      TiffinSwitch(checked = showKey, onCheckedChange = { showKey = it })
      Text("Show the key", color = Tiffin.colors.ink2, fontSize = 14.sp)
    }
    LabeledField("Model") {
      TiffinTextField(
        value = model,
        onValueChange = {
          when (selected) {
            AiProviderType.GEMINI -> geminiModel = it
            AiProviderType.OPENAI -> openAiModel = it
            AiProviderType.CLAUDE -> claudeModel = it
          }
        },
        placeholder = "Model name"
      )
    }
    val saved = profile.apiKeyFor(selected).isNotBlank()
    SubText(
      if (saved) "A ${selected.displayName} key is saved on this phone."
      else "No ${selected.displayName} key is saved yet."
    )
    SubText(
      "Saved on this phone, encrypted with the Android Keystore. It is only sent to your chosen provider."
    )
    TiffinButton(
      text = "Save AI settings",
      primary = true,
      onClick = {
        onSave(
          profile.copy(
            primaryAiProvider = selected.displayName,
            geminiApiKey = geminiKey.trim(),
            openAiApiKey = openAiKey.trim(),
            claudeApiKey = claudeKey.trim(),
            geminiModel = geminiModel.trim(),
            openAiModel = openAiModel.trim(),
            claudeModel = claudeModel.trim()
          )
        )
      }
    )
  }
}
