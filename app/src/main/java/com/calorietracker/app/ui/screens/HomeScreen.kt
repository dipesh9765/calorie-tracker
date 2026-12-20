package com.calorietracker.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.presentation.home.HomeUiEvent
import com.calorietracker.app.presentation.home.HomeUiState
import com.calorietracker.app.ui.components.CalorieRing
import com.calorietracker.app.ui.components.ConfirmDeleteSheet
import com.calorietracker.app.ui.components.EmptyState
import com.calorietracker.app.ui.components.HeaderAction
import com.calorietracker.app.ui.components.InsetCard
import com.calorietracker.app.ui.components.LargeTitle
import com.calorietracker.app.ui.components.MacroCard
import com.calorietracker.app.ui.components.SectionLabel
import com.calorietracker.app.ui.components.SelectionToolbar
import com.calorietracker.app.ui.components.WaterCard
import com.calorietracker.app.ui.components.appendSpoken
import com.calorietracker.app.ui.components.mealItems
import com.calorietracker.app.ui.components.rememberHaptics
import com.calorietracker.app.ui.components.rememberSelectionState
import com.calorietracker.app.ui.components.rememberVoiceInput
import com.calorietracker.app.ui.theme.AccentEmerald
import com.calorietracker.app.ui.theme.AccentOrange
import com.calorietracker.app.ui.theme.AccentPurple
import com.calorietracker.app.ui.theme.PrimaryBlue
import com.calorietracker.app.ui.theme.SurfaceCard
import com.calorietracker.app.ui.theme.SurfaceDark
import com.calorietracker.app.ui.theme.TextPrimary
import com.calorietracker.app.ui.theme.TextSecondary
import com.calorietracker.app.ui.theme.TextTertiary
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(state: HomeUiState, onEvent: (HomeUiEvent) -> Unit) {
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

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = 8.dp,
          bottom = if (selection.active) 110.dp else 24.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      item {
        LargeTitle(title = "Today", eyebrow = today) {
          CreatineChip(taken = state.dailyLog.creatineTaken) { onEvent(HomeUiEvent.ToggleCreatine) }
        }
      }

      item {
        InsetCard {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              CalorieRing(
                currentCalories = state.totals.calories,
                targetCalories = profile.targetDailyCalories,
              )
              Column(
                modifier = Modifier.weight(1f).padding(start = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                BigStat("Eaten", "${state.totals.calories}", PrimaryBlue)
                BigStat("Target", "${profile.targetDailyCalories}", TextPrimary)
                Text(
                  "${profile.weightKg.toInt()} → ${profile.targetWeightKg.toInt()} kg goal",
                  color = TextSecondary,
                  fontSize = 12.sp,
                )
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
              MacroCard(
                "Protein",
                state.totals.protein,
                profile.targetDailyProteinGrams,
                PrimaryBlue,
                Modifier.weight(1f),
              )
              MacroCard(
                "Carbs",
                state.totals.carbs,
                macroTargets.carbsGrams,
                AccentOrange,
                Modifier.weight(1f),
              )
              MacroCard(
                "Fat",
                state.totals.fat,
                macroTargets.fatGrams,
                AccentPurple,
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
        SectionLabel("Meals · ${meals.size}") {
          if (meals.isNotEmpty()) {
            HeaderAction(
              text = if (selection.active) "Done" else "Select",
              onClick = {
                haptics.tick()
                if (selection.active) selection.exit() else selection.enter()
              },
            )
          }
        }
      }

      if (meals.isEmpty()) {
        item {
          InsetCard {
            EmptyState(
              emoji = "🍽️",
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

    SelectionToolbar(
      visible = selection.active,
      selectedCount = selection.selected.size,
      totalCount = meals.size,
      onSelectAll = {
        haptics.tick()
        selection.selectAll(meals.map { it.id })
      },
      onDeselectAll = {
        haptics.tick()
        selection.clearSelection()
      },
      onDelete = { pendingDelete = meals.filter { it.id in selection.selected } },
      modifier = Modifier.align(Alignment.BottomCenter),
    )
  }
}

@Composable
private fun BigStat(label: String, value: String, color: Color) {
  Column {
    Text(label, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    Text(value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold)
  }
}

@Composable
private fun CreatineChip(taken: Boolean, onClick: () -> Unit) {
  val haptics = rememberHaptics()
  val tint = if (taken) AccentEmerald else TextSecondary
  Row(
    modifier =
      Modifier.clip(RoundedCornerShape(50))
        .background(if (taken) AccentEmerald.copy(alpha = 0.15f) else SurfaceDark)
        .clickable {
          haptics.tick()
          onClick()
        }
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (taken) {
      Icon(
        Icons.Default.Check,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(14.dp),
      )
      Spacer(Modifier.width(4.dp))
    }
    Text(
      if (taken) "Creatine done" else "+ Creatine 5 g",
      color = tint,
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun CoachTip(text: String, proteinLeft: Float) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(AccentOrange.copy(alpha = 0.12f))
        .padding(14.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Text("💡", fontSize = 20.sp)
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
        .clip(RoundedCornerShape(26.dp))
        .background(SurfaceDark)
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
          .background(if (isLoading || canSend) PrimaryBlue else SurfaceCard)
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
