package com.calorietracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.DailyNutritionSummary
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.ui.theme.AccentEmerald
import com.calorietracker.app.ui.theme.AccentOrange
import com.calorietracker.app.ui.theme.AccentPurple
import com.calorietracker.app.ui.theme.BackgroundDark
import com.calorietracker.app.ui.theme.PrimaryBlue
import com.calorietracker.app.ui.theme.SurfaceDark
import com.calorietracker.app.ui.theme.TextPrimary
import com.calorietracker.app.ui.theme.TextSecondary

/** Everything eaten on one day, shown as a sheet that slides up from the bottom. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailsSheet(
  title: String,
  summary: DailyNutritionSummary,
  dayMeals: List<Meal>,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = BackgroundDark,
  ) {
    Column(
      modifier =
        Modifier.padding(horizontal = 16.dp)
          .navigationBarsPadding()
          .heightIn(max = 640.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(title, color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)

      InsetCard {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          val onTarget = summary.totalCalories <= summary.targetCalories
          Stat(
            "Calories",
            "${summary.totalCalories}",
            if (onTarget) AccentEmerald else AccentOrange,
          )
          Stat("Protein", "${summary.totalProtein.toInt()} g", PrimaryBlue)
          Stat("Carbs", "${summary.totalCarbs.toInt()} g", AccentOrange)
          Stat("Fat", "${summary.totalFat.toInt()} g", AccentPurple)
        }
      }

      SectionLabel("${dayMeals.size} ${if (dayMeals.size == 1) "meal" else "meals"}")
      if (dayMeals.isEmpty()) {
        Text("No meals recorded for this day.", color = TextSecondary, fontSize = 14.sp)
      } else {
        Column(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(SurfaceDark)) {
          dayMeals.forEachIndexed { index, meal ->
            MealRowContent(
              meal = meal,
              showDivider = index < dayMeals.size - 1,
              selecting = false,
              selected = false,
              onClick = {},
              onLongClick = {},
            )
          }
        }
      }
      Spacer(Modifier.height(8.dp))
    }
  }
}

@Composable
private fun Stat(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.Start) {
    Text(label, color = TextSecondary, fontSize = 12.sp)
    Text(value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
  }
}
