package com.calorietracker.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.DailyNutritionSummary
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.ui.components.DayDetailsDialog
import com.calorietracker.app.ui.theme.*
import com.calorietracker.app.ui.theme.Ink
import com.calorietracker.app.ui.theme.InkSoft
import com.calorietracker.app.ui.theme.Ok
import com.calorietracker.app.ui.theme.Panel
import com.calorietracker.app.ui.theme.Paper
import com.calorietracker.app.ui.theme.Raised
import com.calorietracker.app.ui.theme.Signal
import com.calorietracker.app.ui.theme.Warn

@Composable
fun AnalyticsScreen(
  weeklySummaries: List<DailyNutritionSummary>,
  allMeals: List<Meal> = emptyList(),
  targetCalories: Int = 2000,
  maintenanceCalories: Int = 2400
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Week, 1 = Month
  var selectedSummaryForDialog by remember { mutableStateOf<DailyNutritionSummary?>(null) }

  // Day Details Dialog popup
  selectedSummaryForDialog?.let { summary ->
    val dayMeals = allMeals.filter { it.dateIso == summary.dateIso }
    DayDetailsDialog(
      summary = summary,
      dayMeals = dayMeals,
      onDismiss = { selectedSummaryForDialog = null }
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(Paper).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Text(text = "Intake Analytics", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
      Text(
        text = "Weekly & Monthly Calorie Trends • Tap any day for details",
        color = InkSoft,
        fontSize = 13.sp
      )
    }

    // Tab Selector (Week vs Month)
    item {
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = Panel,
        contentColor = Signal,
        modifier = Modifier.height(44.dp)
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Weekly View", color = if (selectedTab == 0) Signal else InkSoft) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Monthly View", color = if (selectedTab == 1) Signal else InkSoft) }
        )
      }
    }

    // Bar Chart Card
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = Raised),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text =
              if (selectedTab == 0) "Daily Calories vs Target ($targetCalories kcal)"
              else "Monthly Intake Consistency",
            color = Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Canvas Bar Chart
          Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val width = size.width
              val height = size.height
              val maxCal =
                maxOf(
                  3200f,
                  maintenanceCalories * 1.15f,
                  (weeklySummaries.maxOfOrNull { it.totalCalories } ?: 0) * 1.1f
                )
              val barWidth = width / (weeklySummaries.size * 2f).coerceAtLeast(1f)

              // Draw daily target line
              val targetY = height - (targetCalories / maxCal * height)
              drawLine(
                color = Ok,
                start = Offset(0f, targetY),
                end = Offset(width, targetY),
                strokeWidth = 2.dp.toPx()
              )

              // Draw maintenance line
              val maintY = height - (maintenanceCalories / maxCal * height)
              drawLine(
                color = Warn.copy(alpha = 0.5f),
                start = Offset(0f, maintY),
                end = Offset(width, maintY),
                strokeWidth = 1.dp.toPx()
              )

              // Draw Bars for each day
              weeklySummaries.forEachIndexed { index, summary ->
                val x = (index * 2 + 0.5f) * barWidth
                val barHeight = (summary.totalCalories / maxCal * height).coerceAtMost(height)
                val y = height - barHeight

                val barColor =
                  when {
                    summary.totalCalories == 0 -> Color.Gray.copy(alpha = 0.2f)
                    summary.totalCalories <= targetCalories -> Signal
                    else -> Warn
                  }

                drawRect(
                  color = barColor,
                  topLeft = Offset(x, y),
                  size = Size(barWidth * 0.8f, barHeight)
                )
              }
            }
          }

          // Days Legend (Clickable to view day details)
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
          ) {
            weeklySummaries.forEach { summary ->
              val dayLabel =
                try {
                  summary.dateIso.substring(8)
                } catch (_: Exception) {
                  ""
                }
              Text(
                text = dayLabel,
                color = InkSoft,
                fontSize = 11.sp,
                modifier = Modifier.clickable { selectedSummaryForDialog = summary }
              )
            }
          }

          // Legend Labels
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(modifier = Modifier.size(10.dp).background(Signal))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Logged Cal", color = InkSoft, fontSize = 11.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(modifier = Modifier.size(10.dp).background(Ok))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Target ($targetCalories)", color = InkSoft, fontSize = 11.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(modifier = Modifier.size(10.dp).background(Warn))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Maintenance ($maintenanceCalories)", color = InkSoft, fontSize = 11.sp)
            }
          }
        }
      }
    }

    // Daily Summaries Breakdown List (Clickable cards to open day details)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(text = "History Summary", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Info",
            tint = Signal,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "Tap card for food details", color = InkSoft, fontSize = 11.sp)
        }
      }
    }

    items(weeklySummaries.size) { index ->
      val summary = weeklySummaries[index]
      Card(
        onClick = { selectedSummaryForDialog = summary },
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = summary.dateIso,
              color = Ink,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "${summary.totalProtein.toInt()}g Protein • ${summary.mealsCount} meals",
              color = InkSoft,
              fontSize = 12.sp
            )
          }
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "${summary.totalCalories} / ${summary.targetCalories} kcal",
              color = if (summary.totalCalories <= summary.targetCalories) Ok else Warn,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
            val status =
              if (summary.totalCalories <= summary.targetCalories) "Within target"
              else "Over target"
            Text(text = status, color = InkSoft, fontSize = 11.sp)
          }
        }
      }
    }
  }
}
