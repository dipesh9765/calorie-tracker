package com.calorietracker.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.MacroTargets
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.presentation.home.HomeUiEvent
import com.calorietracker.app.presentation.home.HomeUiState
import com.calorietracker.app.ui.components.DeleteConfirmationDialog
import com.calorietracker.app.ui.components.LiquidBubbleProgress
import com.calorietracker.app.ui.components.MacroCard
import com.calorietracker.app.ui.components.WaterCard
import com.calorietracker.app.ui.theme.*
import com.calorietracker.app.ui.theme.DataBlue
import com.calorietracker.app.ui.theme.Ink
import com.calorietracker.app.ui.theme.InkSoft
import com.calorietracker.app.ui.theme.Ok
import com.calorietracker.app.ui.theme.OnSignal
import com.calorietracker.app.ui.theme.Panel
import com.calorietracker.app.ui.theme.Paper
import com.calorietracker.app.ui.theme.Raised
import com.calorietracker.app.ui.theme.Signal
import com.calorietracker.app.ui.theme.Warn

@Composable
fun HomeScreen(state: HomeUiState, onEvent: (HomeUiEvent) -> Unit) {
  val userProfile = state.profile
  val todayMeals = state.todayMeals
  val todayTotalCalories = state.totals.calories
  val todayTotalProtein = state.totals.protein
  val todayTotalCarbs = state.totals.carbs
  val todayTotalFat = state.totals.fat
  val creatineTaken = state.dailyLog.creatineTaken
  val coachAdvice = state.coachAdvice
  val isLoadingAi = state.isLoadingAi
  val macroTargets =
    remember(userProfile.targetDailyCalories, userProfile.targetDailyProteinGrams) {
      MacroTargets.from(userProfile.targetDailyCalories, userProfile.targetDailyProteinGrams)
    }
  var mealInputText by remember { mutableStateOf("") }
  var mealPendingDelete by remember { mutableStateOf<Meal?>(null) }

  // Deletion confirmation dialog
  mealPendingDelete?.let { meal ->
    DeleteConfirmationDialog(
      foodName = meal.foodName,
      dateIso = meal.dateIso,
      onConfirm = {
        onEvent(HomeUiEvent.DeleteMeal(meal))
        mealPendingDelete = null
      },
      onDismiss = { mealPendingDelete = null }
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(Paper).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Top Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Hello, ${userProfile.displayName}",
            color = Ink,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text =
              "Goal: ${userProfile.weightKg.toInt()}kg → ${userProfile.targetWeightKg.toInt()}kg (${userProfile.targetDailyCalories} kcal)",
            color = InkSoft,
            fontSize = 13.sp
          )
        }

        // Creatine Pill Toggle
        Button(
          onClick = { onEvent(HomeUiEvent.ToggleCreatine) },
          colors = ButtonDefaults.buttonColors(containerColor = if (creatineTaken) Ok else Raised),
          shape = RoundedCornerShape(6.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Icon(
            imageVector = if (creatineTaken) Icons.Default.Check else Icons.Default.FitnessCenter,
            contentDescription = "Creatine",
            tint = if (creatineTaken) Color.Black else Ink,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (creatineTaken) "Creatine 5g Done" else "+ 5g Creatine",
            color = if (creatineTaken) Color.Black else Ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
      }
    }

    // Circular Liquid Progress View (Reference Design)
    item {
      Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
      ) {
        LiquidBubbleProgress(
          currentCalories = todayTotalCalories,
          targetCalories = userProfile.targetDailyCalories
        )
      }
    }

    // Macro Cards Row (Protein, Carbs, Fat)
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MacroCard(
          label = "Protein",
          currentGrams = todayTotalProtein,
          targetGrams = userProfile.targetDailyProteinGrams,
          color = Signal,
          modifier = Modifier.weight(1f)
        )
        MacroCard(
          label = "Carbs",
          currentGrams = todayTotalCarbs,
          targetGrams = macroTargets.carbsGrams,
          color = Warn,
          modifier = Modifier.weight(1f)
        )
        MacroCard(
          label = "Fat",
          currentGrams = todayTotalFat,
          targetGrams = macroTargets.fatGrams,
          color = DataBlue,
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Water intake
    item {
      WaterCard(
        liters = state.dailyLog.waterLiters,
        targetLiters = userProfile.targetWaterLiters,
        onAdd = { ml -> onEvent(HomeUiEvent.AddWater(ml)) }
      )
    }

    // AI Nutritionist Advice Callout Card
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = Raised),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
          Icon(
            imageVector = Icons.Default.Lightbulb,
            contentDescription = "Coach Advice",
            tint = Warn,
            modifier = Modifier.size(24.dp)
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "AI Coach Recommendation",
              color = Ink,
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text =
                coachAdvice.ifEmpty {
                  val remainingP =
                    (userProfile.targetDailyProteinGrams - todayTotalProtein).coerceAtLeast(0f)
                  "You need ${remainingP.toInt()}g more protein to hit your ${userProfile.targetDailyProteinGrams.toInt()}g target today. Ask your dietitian for ideas that fit the rest of your day."
                },
              color = InkSoft,
              fontSize = 13.sp,
              modifier = Modifier.padding(top = 4.dp)
            )
          }
        }
      }
    }

    // Meal Input Field (Natural Language Logging)
    item {
      Column {
        Text(
          text = "Log What You Ate",
          color = Ink,
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(
            value = mealInputText,
            onValueChange = { mealInputText = it },
            placeholder = {
              Text("e.g. 2 rotis with dal and sabzi", color = InkSoft, fontSize = 13.sp)
            },
            modifier = Modifier.weight(1f),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Signal,
                unfocusedBorderColor = Raised,
                focusedContainerColor = Panel,
                unfocusedContainerColor = Panel,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink
              ),
            shape = RoundedCornerShape(6.dp)
          )

          Spacer(modifier = Modifier.width(8.dp))

          IconButton(
            onClick = {
              if (mealInputText.isNotBlank() && !isLoadingAi) {
                onEvent(HomeUiEvent.SubmitMealInput(mealInputText))
                mealInputText = ""
              }
            },
            modifier = Modifier.size(52.dp).clip(CircleShape).background(Signal)
          ) {
            if (isLoadingAi) {
              CircularProgressIndicator(
                color = OnSignal,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
              )
            } else {
              Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Log Meal",
                tint = OnSignal
              )
            }
          }
        }
      }
    }

    // Today's Meals Section Header
    item {
      Text(
        text = "Today's Logged Meals (${todayMeals.size})",
        color = Ink,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp)
      )
    }

    if (todayMeals.isEmpty()) {
      item {
        Text(
          text = "No meals logged yet today. Type what you ate above!",
          color = InkSoft,
          fontSize = 13.sp,
          modifier = Modifier.padding(vertical = 12.dp)
        )
      }
    } else {
      items(todayMeals) { meal ->
        Card(
          colors = CardDefaults.cardColors(containerColor = Panel),
          shape = RoundedCornerShape(6.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = meal.foodName,
                color = Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
              )
              Text(
                text = "${meal.portionDescription} • ${meal.proteinGrams}g Protein",
                color = InkSoft,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 2.dp)
              )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "${meal.calories} kcal",
                color = Signal,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.width(8.dp))
              IconButton(onClick = { mealPendingDelete = meal }, modifier = Modifier.size(32.dp)) {
                Icon(
                  imageVector = Icons.Default.DeleteOutline,
                  contentDescription = "Delete Log",
                  tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}
