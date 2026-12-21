package com.calorietracker.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.presentation.home.HomeUiEvent
import com.calorietracker.app.presentation.home.HomeUiState
import com.calorietracker.app.ui.components.BarAction
import com.calorietracker.app.ui.components.ConfirmDeleteSheet
import com.calorietracker.app.ui.components.EmptyState
import com.calorietracker.app.ui.components.GlassScaffold
import com.calorietracker.app.ui.components.InsetCard
import com.calorietracker.app.ui.components.ListBar
import com.calorietracker.app.ui.components.LocalBarInset
import com.calorietracker.app.ui.components.MacroCard
import com.calorietracker.app.ui.components.ProgressBar
import com.calorietracker.app.ui.components.PublishSelectionBar
import com.calorietracker.app.ui.components.SectionLabel
import com.calorietracker.app.ui.components.SelectionHeader
import com.calorietracker.app.ui.components.WaterCard
import com.calorietracker.app.ui.components.appendSpoken
import com.calorietracker.app.ui.components.mealItems
import com.calorietracker.app.ui.components.rememberHaptics
import com.calorietracker.app.ui.components.rememberSelectionState
import com.calorietracker.app.ui.components.rememberVoiceInput
import com.calorietracker.app.ui.theme.AccentEmerald
import com.calorietracker.app.ui.theme.AccentOrange
import com.calorietracker.app.ui.theme.HeroColor
import com.calorietracker.app.ui.theme.LocalAppPalette
import com.calorietracker.app.ui.theme.Macro
import com.calorietracker.app.ui.theme.PrimaryBlue
import com.calorietracker.app.ui.theme.TextPrimary
import com.calorietracker.app.ui.theme.TextSecondary
import com.calorietracker.app.ui.theme.TextTertiary
import com.calorietracker.app.ui.theme.macroStyle
import com.calorietracker.app.ui.theme.mealStyle
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  state: HomeUiState,
  onEvent: (HomeUiEvent) -> Unit,
  onSetupProfile: () -> Unit = {},
) {
  val profile = state.profile
  val meals = state.todayMeals
  val macroTargets =
    remember(
      profile.targetDailyCalories,
      profile.targetDailyProteinGrams,
      profile.targetDailyCarbsGrams,
      profile.targetDailyFatGrams,
    ) {
      profile.macroTargets()
    }
  val haptics = rememberHaptics()
  val selection = rememberSelectionState<String>()
  var pendingDelete by remember { mutableStateOf<List<Meal>?>(null) }
  val today = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM")) }

  BackHandler(enabled = selection.active) { selection.exit() }

  pendingDelete?.let { toDelete ->
    ConfirmDeleteSheet(
      title = "Delete ${toDelete.size} ${if (toDelete.size == 1) "meal" else "meals"}?",
      message = "Your calories and macros will update. You can undo right after.",
      confirmLabel = "Delete ${toDelete.size} ${if (toDelete.size == 1) "Meal" else "Meals"}",
      onConfirm = {
        onEvent(HomeUiEvent.DeleteMeals(toDelete))
        selection.exit()
        pendingDelete = null
      },
      onDismiss = { pendingDelete = null },
    )
  }

  val allSelected = selection.selected.size == meals.size && meals.isNotEmpty()
  PublishSelectionBar(
    count = if (selection.active) selection.selected.size else null,
    onDelete = { pendingDelete = meals.filter { it.id in selection.selected } },
  )
  val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
  GlassScaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      ListBar(
        title = "Today",
        scrollBehavior = scrollBehavior,
        selection =
          if (selection.active) {
            SelectionHeader(
              count = selection.selected.size,
              total = meals.size,
              onCancel = { selection.exit() },
              onToggleAll = {
                haptics.tick()
                if (allSelected) selection.clearSelection()
                else selection.selectAll(meals.map { it.id })
              },
            )
          } else null,
        actions = { if (meals.isNotEmpty()) BarAction("Select") { selection.enter() } },
      )
    },
  ) { padding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = padding.calculateTopPadding() + 4.dp,
          bottom = LocalBarInset.current + 24.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      if (!profile.profileConfigured) {
        item { SetupCard(hasKey = profile.activeApiKey.isNotBlank(), onClick = onSetupProfile) }
      }

      item { HeroCard(state = state, today = today) }

      item {
        InsetCard {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(
              "Macros",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = TextPrimary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
              MacroCard(
                "Protein",
                state.totals.protein,
                profile.targetDailyProteinGrams,
                macroStyle(Macro.PROTEIN).solid,
                Modifier.weight(1f),
              )
              MacroCard(
                "Carbs",
                state.totals.carbs,
                macroTargets.carbsGrams,
                macroStyle(Macro.CARBS).solid,
                Modifier.weight(1f),
              )
              MacroCard(
                "Fat",
                state.totals.fat,
                macroTargets.fatGrams,
                macroStyle(Macro.FAT).solid,
                Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        MealComposer(isLoading = state.isLoadingAi) { onEvent(HomeUiEvent.SubmitMealInput(it)) }
      }

      item {
        CoachTip(
          text = state.coachAdvice,
          proteinLeft = (profile.targetDailyProteinGrams - state.totals.protein).coerceAtLeast(0f),
        )
      }

      item {
        WaterCard(
          liters = state.dailyLog.waterLiters,
          targetLiters = profile.targetWaterLiters,
          onAdd = { ml -> onEvent(HomeUiEvent.AddWater(ml)) },
        )
      }

      item {
        CreatineRow(taken = state.dailyLog.creatineTaken) { onEvent(HomeUiEvent.ToggleCreatine) }
      }

      item { SectionLabel("Meals, ${meals.size}") }

      if (meals.isEmpty()) {
        item {
          InsetCard {
            EmptyState(
              icon = Icons.Default.Restaurant,
              title = "Nothing logged yet",
              message = "Type or say what you ate above and I'll work out the calories.",
            )
          }
        }
      } else {
        mealItems(
          meals = meals,
          selection = selection,
          haptics = haptics,
          onDelete = { meal -> onEvent(HomeUiEvent.DeleteMeal(meal)) },
        )
      }
    }
  }
}

/** Shown until the dietitian has interviewed the user and set their daily targets. */
@Composable
private fun SetupCard(hasKey: Boolean, onClick: () -> Unit) {
  val haptics = rememberHaptics()
  InsetCard {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clickable {
            haptics.tick()
            onClick()
          }
          .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.size(40.dp).background(PrimaryBlue, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color.White)
      }
      Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
        Text(
          "Set up your profile",
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
          color = TextPrimary,
        )
        Text(
          if (hasKey)
            "Your dietitian asks a few questions, then works out your BMI and daily targets."
          else "Add your AI key in Profile first, then your dietitian can work out your targets.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
      Text("Start", color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
    }
  }
}

/** The day at a glance on the brand colour: calories left, then eaten and target. */
@Composable
private fun HeroCard(state: HomeUiState, today: String) {
  val target = state.profile.targetDailyCalories
  val eaten = state.totals.calories
  val left = target - eaten
  val progress = if (target > 0) eaten.toFloat() / target else 0f
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .background(HeroColor, RoundedCornerShape(28.dp))
        .padding(horizontal = 22.dp, vertical = 20.dp)
  ) {
    Text(today, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 6.dp)) {
      Text(
        if (left >= 0) "$left" else "${-left}",
        style = MaterialTheme.typography.displayMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
      )
      Text(
        if (left >= 0) " kcal left" else " kcal over",
        style = MaterialTheme.typography.titleMedium,
        color = Color.White.copy(alpha = 0.85f),
        modifier = Modifier.padding(bottom = 8.dp),
      )
    }
    ProgressBar(
      progress = progress,
      color = Color.White,
      modifier = Modifier.padding(vertical = 14.dp),
      height = 8,
    )
    Row {
      HeroStat("Eaten", "$eaten kcal", Modifier.weight(1f))
      HeroStat("Target", "$target kcal", Modifier.weight(1f))
      HeroStat(
        "Goal",
        "${state.profile.weightKg.toInt()} to ${state.profile.targetWeightKg.toInt()} kg",
        Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun HeroStat(label: String, value: String, modifier: Modifier = Modifier) {
  Column(modifier) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
    Text(
      value,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.SemiBold,
      color = Color.White,
    )
  }
}

@Composable
private fun CreatineRow(taken: Boolean, onClick: () -> Unit) {
  val haptics = rememberHaptics()
  InsetCard {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clickable {
            haptics.tick()
            onClick()
          }
          .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(40.dp).background(mealStyle("supplement").solid, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Color.White)
      }
      Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
        Text(
          "Creatine, 5 g",
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
          color = TextPrimary,
        )
        Text(
          if (taken) "Taken today" else "Tap to mark as taken",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
      Icon(
        if (taken) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
        contentDescription = if (taken) "Taken" else "Not taken",
        tint = if (taken) AccentEmerald else TextTertiary,
      )
    }
  }
}

@Composable
private fun CoachTip(text: String, proteinLeft: Float) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(LocalAppPalette.current.amberTint)
        .padding(14.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AccentOrange)
    Column(modifier = Modifier.padding(start = 12.dp)) {
      Text("Coach tip", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
      Text(
        text =
          text.ifEmpty {
            "${proteinLeft.toInt()} g of protein to go today. Ask your dietitian for ideas that fit the rest of your day."
          },
        color = TextSecondary,
        fontSize = 14.sp,
        modifier = Modifier.padding(top = 2.dp),
      )
    }
  }
}

/** Type or speak what you ate; the AI turns it into a logged meal. */
@Composable
private fun MealComposer(isLoading: Boolean, onSubmit: (String) -> Unit) {
  var text by remember { mutableStateOf("") }
  val focus = LocalFocusManager.current
  val haptics = rememberHaptics()
  val speak =
    rememberVoiceInput(prompt = "Say what you ate") { spoken -> text = appendSpoken(text, spoken) }
  val canSend = text.isNotBlank() && !isLoading

  fun submit() {
    if (!canSend) return
    haptics.impact()
    onSubmit(text)
    text = ""
    focus.clearFocus()
  }

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        .padding(start = 4.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    TextField(
      value = text,
      onValueChange = { text = it },
      modifier = Modifier.weight(1f),
      placeholder = {
        Text("Log a meal, e.g. 2 rotis with dal", color = TextTertiary, fontSize = 15.sp)
      },
      maxLines = 4,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
      keyboardActions = KeyboardActions(onSend = { submit() }),
      colors =
        TextFieldDefaults.colors(
          focusedContainerColor = Color.Transparent,
          unfocusedContainerColor = Color.Transparent,
          disabledContainerColor = Color.Transparent,
          focusedIndicatorColor = Color.Transparent,
          unfocusedIndicatorColor = Color.Transparent,
          disabledIndicatorColor = Color.Transparent,
        ),
    )
    Box(
      modifier =
        Modifier.size(40.dp)
          .clip(CircleShape)
          .background(if (isLoading || canSend) PrimaryBlue else Color.Transparent)
          .clickable(enabled = !isLoading) { if (canSend) submit() else speak() },
      contentAlignment = Alignment.Center,
    ) {
      when {
        isLoading ->
          CircularProgressIndicator(
            color = Color.White,
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
          )
        canSend ->
          Icon(Icons.Default.ArrowUpward, contentDescription = "Log meal", tint = Color.White)
        else -> Icon(Icons.Default.Mic, contentDescription = "Speak your meal", tint = PrimaryBlue)
      }
    }
  }
}
