@file:Suppress("MatchingDeclarationName")

package com.calorietracker.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.DailyNutritionSummary
import com.calorietracker.app.ui.components.InsetCard
import com.calorietracker.app.ui.components.rememberHaptics
import com.calorietracker.app.ui.theme.AccentEmerald
import com.calorietracker.app.ui.theme.AccentOrange
import com.calorietracker.app.ui.theme.PrimaryBlue
import com.calorietracker.app.ui.theme.Separator
import com.calorietracker.app.ui.theme.SurfaceCard
import com.calorietracker.app.ui.theme.SurfaceDark
import com.calorietracker.app.ui.theme.TextPrimary
import com.calorietracker.app.ui.theme.TextSecondary
import com.calorietracker.app.ui.theme.TextTertiary
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** One slot of the chart: a calendar day and whatever was logged on it. */
data class DayPoint(val date: LocalDate, val summary: DailyNutritionSummary?)

/** The last [days] calendar days, oldest first, with gaps for days nothing was logged. */
fun buildDayPoints(
  summaries: List<DailyNutritionSummary>,
  days: Int,
  today: LocalDate = LocalDate.now(),
): List<DayPoint> {
  val byDate = summaries.associateBy { it.dateIso }
  return (days - 1 downTo 0).map { back ->
    val date = today.minusDays(back.toLong())
    DayPoint(date, byDate[date.toString()])
  }
}

@Composable
fun TrendChartCard(
  points: List<DayPoint>,
  targetCalories: Int,
  maintenanceCalories: Int,
  onOpenDay: (DailyNutritionSummary) -> Unit,
) {
  val haptics = rememberHaptics()
  var selectedIndex by remember(points.size) { mutableIntStateOf(-1) }
  val logged = points.mapNotNull { it.summary }.filter { it.totalCalories > 0 }
  val average = if (logged.isEmpty()) 0 else logged.sumOf { it.totalCalories } / logged.size
  val selected = points.getOrNull(selectedIndex)

  val blue = PrimaryBlue
  val orange = AccentOrange
  val green = AccentEmerald
  val muted = SurfaceCard
  val labelColor = TextSecondary

  InsetCard {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = if (selected != null) selected.date.format(DAY_FORMAT) else "Daily average",
        color = TextSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
      )
      val headline = selected?.summary?.totalCalories ?: if (selected != null) 0 else average
      Row(verticalAlignment = Alignment.Bottom) {
        Text("$headline", color = TextPrimary, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Text(
          " kcal",
          color = TextSecondary,
          fontSize = 15.sp,
          modifier = Modifier.padding(bottom = 6.dp),
        )
        Spacer(Modifier.weight(1f))
        val summary = selected?.summary
        if (summary != null) {
          Text(
            "Details",
            color = PrimaryBlue,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable { onOpenDay(summary) }.padding(8.dp),
          )
        }
      }

      Canvas(
        modifier =
          Modifier.fillMaxWidth().height(180.dp).padding(top = 12.dp).pointerInput(points.size) {
            detectTapGestures { offset ->
              val slot = size.width / points.size.toFloat()
              val index = (offset.x / slot).toInt().coerceIn(0, points.size - 1)
              haptics.tick()
              selectedIndex = if (index == selectedIndex) -1 else index
            }
          }
      ) {
        val maxCal =
          maxOf(
            targetCalories * 1.3f,
            maintenanceCalories * 1.1f,
            (logged.maxOfOrNull { it.totalCalories } ?: 0) * 1.1f,
            1f,
          )
        val slot = size.width / points.size
        val barWidth = slot * 0.62f
        val radius = CornerRadius(barWidth / 3f, barWidth / 3f)

        points.forEachIndexed { index, point ->
          val calories = point.summary?.totalCalories ?: 0
          val barHeight =
            (calories / maxCal * size.height).coerceAtLeast(if (calories > 0) 4f else 0f)
          val x = index * slot + (slot - barWidth) / 2
          val base =
            when {
              calories == 0 -> muted
              calories <= targetCalories -> blue
              else -> orange
            }
          val dim = selectedIndex >= 0 && selectedIndex != index
          if (calories == 0) {
            drawRoundRect(muted, Offset(x, size.height - 4f), Size(barWidth, 4f), radius)
          } else {
            drawRoundRect(
              color = if (dim) base.copy(alpha = 0.35f) else base,
              topLeft = Offset(x, size.height - barHeight),
              size = Size(barWidth, barHeight),
              cornerRadius = radius,
            )
          }
        }

        val targetY = size.height - targetCalories / maxCal * size.height
        drawLine(
          color = green,
          start = Offset(0f, targetY),
          end = Offset(size.width, targetY),
          strokeWidth = 1.5.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
        )
      }

      Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
        points.forEachIndexed { index, point ->
          val show = if (points.size <= 7) true else index % 5 == points.size % 5
          Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            if (show) {
              Text(
                text =
                  if (points.size <= 7) point.date.format(WEEKDAY_FORMAT)
                  else "${point.date.dayOfMonth}",
                color = labelColor,
                fontSize = 11.sp,
                softWrap = false,
                modifier = Modifier.wrapContentWidth(unbounded = true),
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        LegendDot(PrimaryBlue, "Within target")
        LegendDot(AccentOrange, "Over")
        LegendDot(AccentEmerald, "Target $targetCalories")
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Spacer(Modifier.width(6.dp))
    Text(label, color = TextSecondary, fontSize = 12.sp)
  }
}

@Composable
fun StatsRow(points: List<DayPoint>, targetCalories: Int) {
  val logged = points.mapNotNull { it.summary }.filter { it.totalCalories > 0 }
  val onTarget = logged.count { it.totalCalories <= targetCalories }
  val avgProtein =
    if (logged.isEmpty()) 0 else (logged.sumOf { it.totalProtein.toDouble() } / logged.size).toInt()
  Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    StatTile("Days logged", "${logged.size}", Modifier.weight(1f))
    StatTile("On target", "$onTarget", Modifier.weight(1f))
    StatTile("Avg protein", "$avgProtein g", Modifier.weight(1f))
  }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
  Column(
    modifier = modifier.clip(RoundedCornerShape(16.dp)).background(SurfaceDark).padding(14.dp)
  ) {
    Text(label, color = TextSecondary, fontSize = 12.sp)
    Text(value, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
  }
}

/** One logged day in the breakdown list; tap for the full day. */
@Composable
fun DayBreakdownRow(summary: DailyNutritionSummary, showDivider: Boolean, onClick: () -> Unit) {
  val onTarget = summary.totalCalories <= summary.targetCalories
  Column(modifier = Modifier.fillMaxWidth().background(SurfaceDark)) {
    Row(
      modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          formatDay(summary.dateIso),
          color = TextPrimary,
          fontSize = 16.sp,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          "${summary.mealsCount} meals · ${summary.totalProtein.toInt()} g protein",
          color = TextSecondary,
          fontSize = 13.sp,
        )
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          "${summary.totalCalories} kcal",
          color = if (onTarget) AccentEmerald else AccentOrange,
          fontSize = 16.sp,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          if (onTarget) "Within target" else "Over target",
          color = TextTertiary,
          fontSize = 12.sp,
        )
      }
    }
    if (showDivider)
      HorizontalDivider(
        modifier = Modifier.padding(start = 16.dp),
        thickness = 0.5.dp,
        color = Separator,
      )
  }
}

private val DAY_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM")
private val WEEKDAY_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEEE")

/** "Today", "Yesterday", or "Sat, 12 Dec". Falls back to the raw text if it isn't a date. */
fun formatDay(dateIso: String, today: LocalDate = LocalDate.now()): String {
  val date = runCatching { LocalDate.parse(dateIso) }.getOrNull() ?: return dateIso
  return when (date) {
    today -> "Today"
    today.minusDays(1) -> "Yesterday"
    else -> date.format(DAY_FORMAT)
  }
}
