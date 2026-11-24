package com.calorietracker.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.DailyNutritionSummary
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.ui.theme.*
import com.calorietracker.app.ui.theme.DataBlue
import com.calorietracker.app.ui.theme.Ink
import com.calorietracker.app.ui.theme.InkSoft
import com.calorietracker.app.ui.theme.Ok
import com.calorietracker.app.ui.theme.Panel
import com.calorietracker.app.ui.theme.Paper
import com.calorietracker.app.ui.theme.Raised
import com.calorietracker.app.ui.theme.Signal
import com.calorietracker.app.ui.theme.Warn

/**
 * Enterprise Modal Dialog displaying complete breakdown of meals eaten on a specific day, along
 * with combined total calories and macronutrient statistics.
 */
@Composable
fun DayDetailsDialog(summary: DailyNutritionSummary, dayMeals: List<Meal>, onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Panel,
    shape = RoundedCornerShape(6.dp),
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Close", color = Signal, fontWeight = FontWeight.Bold)
      }
    },
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(text = "Day Details", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
          Text(
            text = summary.dateIso,
            color = Signal,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = InkSoft)
        }
      }
    },
    text = {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Header Card - Combined Daily Totals
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = Raised),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = "Combined Daily Summary",
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column {
                  Text("Calories", color = InkSoft, fontSize = 11.sp)
                  Text(
                    text = "${summary.totalCalories} kcal",
                    color = if (summary.totalCalories <= summary.targetCalories) Ok else Warn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                  )
                }
                Column {
                  Text("Protein", color = InkSoft, fontSize = 11.sp)
                  Text(
                    text = "${summary.totalProtein.toInt()}g / ${summary.targetProtein.toInt()}g",
                    color = Signal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                  )
                }
                Column {
                  Text("Carbs", color = InkSoft, fontSize = 11.sp)
                  Text(
                    text = "${summary.totalCarbs.toInt()}g",
                    color = Warn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                  )
                }
                Column {
                  Text("Fat", color = InkSoft, fontSize = 11.sp)
                  Text(
                    text = "${summary.totalFat.toInt()}g",
                    color = DataBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                  )
                }
              }
            }
          }
        }

        // Food Items Header
        item {
          Text(
            text = "Food Logs (${dayMeals.size} items)",
            color = Ink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
          )
        }

        if (dayMeals.isEmpty()) {
          item {
            Text(
              text = "No detailed meal items recorded for this date.",
              color = InkSoft,
              fontSize = 13.sp,
              modifier = Modifier.padding(vertical = 8.dp)
            )
          }
        } else {
          items(dayMeals) { meal ->
            Card(
              colors = CardDefaults.cardColors(containerColor = Paper),
              shape = RoundedCornerShape(6.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                  ) {
                    Icon(
                      imageVector = Icons.Default.Restaurant,
                      contentDescription = "Meal",
                      tint = Signal,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = meal.foodName,
                      color = Ink,
                      fontSize = 14.sp,
                      fontWeight = FontWeight.SemiBold
                    )
                  }
                  Text(
                    text = "${meal.calories} kcal",
                    color = Ok,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
                Text(
                  text = meal.portionDescription,
                  color = InkSoft,
                  fontSize = 12.sp,
                  modifier = Modifier.padding(top = 2.dp)
                )
                Row(
                  modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  Text(
                    "P: ${meal.proteinGrams}g",
                    color = Signal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                  Text(
                    "C: ${meal.carbsGrams}g",
                    color = Warn,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                  Text(
                    "F: ${meal.fatGrams}g",
                    color = DataBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }
          }
        }
      }
    }
  )
}
