package com.calorietracker.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.DailyNutritionSummary
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.ui.components.Rule
import com.calorietracker.app.ui.components.ScreenPadding
import com.calorietracker.app.ui.components.ScreenTitle
import com.calorietracker.app.ui.components.SubText
import com.calorietracker.app.ui.components.TouchTarget
import com.calorietracker.app.ui.theme.Tiffin
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private const val OVER_TOLERANCE = 1.05f

/** Every day with meals, newest first; tap a day to see what was eaten. */
@Composable
fun LogHistoryScreen(
  allMeals: List<Meal>,
  summaries: List<DailyNutritionSummary>,
  onDeleteMeal: (String) -> Unit
) {
  val days = remember(summaries) { summaries.sortedByDescending { it.dateIso } }
  var openDate by rememberSaveable { mutableStateOf<String?>(null) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ScreenPadding,
    verticalArrangement = Arrangement.spacedBy(0.dp)
  ) {
    item {
      Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.padding(bottom = 22.dp)
      ) {
        ScreenTitle("Logs")
        SubText("Tap a day to see what you ate.", size = 14)
      }
    }
    if (days.isEmpty()) {
      item {
        Column {
          Rule()
          SubText(
            "Nothing logged yet. Meals you log on Today will appear here.",
            modifier = Modifier.padding(vertical = 18.dp),
            size = 15
          )
          Rule()
        }
      }
    } else {
      items(days, key = { it.dateIso }) { day ->
        val open = openDate == day.dateIso
        DayRow(
          summary = day,
          meals = if (open) allMeals.filter { it.dateIso == day.dateIso } else emptyList(),
          open = open,
          onToggle = { openDate = if (open) null else day.dateIso },
          onDeleteMeal = onDeleteMeal
        )
      }
      item { Rule() }
    }
  }
}

@Composable
private fun DayRow(
  summary: DailyNutritionSummary,
  meals: List<Meal>,
  open: Boolean,
  onToggle: () -> Unit,
  onDeleteMeal: (String) -> Unit
) {
  val c = Tiffin.colors
  val over = summary.totalCalories > summary.targetCalories * OVER_TOLERANCE
  Column {
    Rule()
    Row(
      modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          dayLabel(summary.dateIso),
          color = c.ink,
          fontSize = 15.sp,
          fontWeight = FontWeight.SemiBold
        )
        SubText(
          (if (summary.creatineTaken) "Creatine taken" else "No creatine") +
            ", ${trim(summary.waterLiters)} L water"
        )
      }
      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        Text(
          "${"%,d".format(summary.totalCalories)} kcal",
          color = if (over) c.over else c.ink,
          fontSize = 15.sp,
          fontWeight = FontWeight.SemiBold
        )
        SubText("${summary.totalProtein.roundToInt()} g protein")
      }
    }
    if (open) {
      Column(modifier = Modifier.padding(bottom = 12.dp)) {
        if (meals.isEmpty()) SubText("Nothing logged.", size = 14)
        meals.forEach { MealLine(it, onDelete = { onDeleteMeal(it.id) }) }
      }
    }
  }
}

@Composable
private fun MealLine(meal: Meal, onDelete: () -> Unit) {
  val c = Tiffin.colors
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Text(meal.foodName, color = c.ink, fontSize = 15.sp, modifier = Modifier.weight(1f))
    Text(
      "${meal.calories} kcal",
      color = c.ink,
      fontSize = 15.sp,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 8.dp)
    )
    Box(
      modifier = Modifier.size(TouchTarget).clip(CircleShape).clickable(onClick = onDelete),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        Icons.Default.Close,
        contentDescription = "Remove ${meal.foodName}",
        tint = c.ink2,
        modifier = Modifier.size(20.dp)
      )
    }
  }
}

private fun dayLabel(dateIso: String): String {
  val date = runCatching { LocalDate.parse(dateIso) }.getOrNull() ?: return dateIso
  if (date == LocalDate.now()) return "Today"
  return date.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault()))
}

private fun trim(value: Float): String =
  "%.2f".format(Locale.US, value).trimEnd('0').trimEnd('.').ifEmpty { "0" }
