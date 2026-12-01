package com.calorietracker.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.data.local.WeightEntity
import com.calorietracker.app.domain.model.DailyNutritionSummary
import com.calorietracker.app.ui.components.ScreenPadding
import com.calorietracker.app.ui.components.ScreenTitle
import com.calorietracker.app.ui.components.SectionTitle
import com.calorietracker.app.ui.components.SubText
import com.calorietracker.app.ui.theme.Tiffin
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private const val DAYS = 7
private const val CHART_W = 360f
private const val CHART_H = 190f
private const val WEIGHT_POINTS = 6

private data class DayPoint(
  val label: String,
  val calories: Int,
  val protein: Float,
  val creatine: Boolean,
  val waterLiters: Float,
  val isToday: Boolean
)

/** The last seven days as three plain questions: protein, calories against plan, and weight. */
@Composable
fun AnalyticsScreen(
  summaries: List<DailyNutritionSummary>,
  weights: List<WeightEntity>,
  targetCalories: Int,
  targetProtein: Float
) {
  val days = remember(summaries) { lastSevenDays(summaries) }
  val fullDays = days.dropLast(1)
  val today = days.last()

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ScreenPadding,
    verticalArrangement = Arrangement.spacedBy(26.dp)
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        ScreenTitle("This week")
        SubText("The last seven days, ending today.", size = 14)
      }
    }
    item {
      val hits = fullDays.count { it.protein >= targetProtein }
      Question(
        title = "Did I reach my protein target?",
        answer =
          "You reached your ${targetProtein.roundToInt()} g target on $hits of ${fullDays.size} " +
            "full days. Today so far: ${today.protein.roundToInt()} g.",
        hint =
          "The dashed line is your daily target. Today's bar is outlined because the day is " +
            "not over."
      ) {
        ProteinChart(days, targetProtein)
      }
    }
    item {
      val logged = fullDays.filter { it.calories > 0 }
      val answer =
        if (logged.isEmpty()) {
          "Log a few full days to see how you are tracking against your plan."
        } else {
          val avg = logged.map { it.calories }.average().roundToInt()
          val diff = avg - targetCalories
          "You averaged ${"%,d".format(avg)} kcal on full days, ${abs(diff)} " +
            "${if (diff < 0) "under" else "over"} your ${"%,d".format(targetCalories)} kcal plan."
        }
      Question(title = "Am I eating to plan?", answer = answer) {
        CaloriesChart(days, targetCalories)
      }
    }
    item { WeightQuestion(weights) }
    item { HabitStats(days) }
  }
}

private fun lastSevenDays(summaries: List<DailyNutritionSummary>): List<DayPoint> {
  val byDate = summaries.associateBy { it.dateIso }
  val today = LocalDate.now()
  val weekday = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
  return (DAYS - 1 downTo 0).map { ago ->
    val date = today.minusDays(ago.toLong())
    val s = byDate[date.toString()]
    DayPoint(
      label = if (ago == 0) "Today" else date.format(weekday),
      calories = s?.totalCalories ?: 0,
      protein = s?.totalProtein ?: 0f,
      creatine = s?.creatineTaken ?: false,
      waterLiters = s?.waterLiters ?: 0f,
      isToday = ago == 0
    )
  }
}

@Composable
private fun Question(
  title: String,
  answer: String,
  hint: String? = null,
  chart: @Composable () -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    SectionTitle(title)
    SubText(answer, size = 14)
    chart()
    if (hint != null) SubText(hint)
  }
}

@Composable
private fun WeightQuestion(weights: List<WeightEntity>) {
  // Newest first from the database; the chart reads left to right.
  val readings = remember(weights) { weights.take(WEIGHT_POINTS).reversed() }
  val answer =
    if (readings.size < 2) {
      "Add your weight in Profile, or tell your dietitian, to see the trend."
    } else {
      val delta = readings.last().weightKg - readings.first().weightKg
      val direction = if (delta <= 0) "Down" else "Up"
      "$direction ${"%.1f".format(abs(delta))} kg since ${readings.first().dateIso}."
    }
  Question(title = "Is the weight moving?", answer = answer) {
    if (readings.size >= 2) WeightChart(readings)
  }
}

@Composable
private fun HabitStats(days: List<DayPoint>) {
  val creatineDays = days.count { it.creatine }
  val water = days.map { it.waterLiters }.average().toFloat()
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    Stat("$creatineDays of ${days.size}", "days with creatine", Modifier.weight(1f))
    Stat("${"%.1f".format(water)} L", "average water a day", Modifier.weight(1f))
  }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
  val c = Tiffin.colors
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    com.calorietracker.app.ui.components.Rule()
    Text(
      value,
      color = c.ink,
      fontSize = 24.sp,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(top = 8.dp)
    )
    SubText(label)
  }
}

// ---------------------------------------------------------------------------------------------
// Charts. They draw in a 360 x 190 design space and scale to the available width.
// ---------------------------------------------------------------------------------------------

private class ChartPalette(
  val grid: Color,
  val label: Color,
  val value: Color,
  val bg: Color,
  val ink: Color
)

@Composable
private fun chartPalette(): ChartPalette {
  val c = Tiffin.colors
  return ChartPalette(c.line, c.ink2, c.ink, c.bg, c.ink)
}

private fun DrawScope.label(
  measurer: TextMeasurer,
  text: String,
  centerX: Float,
  centerY: Float,
  color: Color,
  sizeSp: Float,
  bold: Boolean = false,
  alignEnd: Boolean = false
) {
  val layout =
    measurer.measure(
      text,
      TextStyle(
        color = color,
        fontSize = sizeSp.sp,
        fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal
      )
    )
  val x = if (alignEnd) centerX - layout.size.width else centerX - layout.size.width / 2f
  drawText(layout, topLeft = Offset(x, centerY - layout.size.height / 2f))
}

@Composable
private fun ProteinChart(days: List<DayPoint>, target: Float) {
  val c = Tiffin.colors
  val palette = chartPalette()
  val measurer = rememberTextMeasurer()
  val max = maxOf(160f, (days.maxOf { it.protein } * 1.15f), target * 1.2f)
  val ticks = listOf(0f, max / 2f, max)
  Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(CHART_W / CHART_H)) {
    val s = size.width / CHART_W
    val left = 30f * s
    val right = 8f * s
    val top = 22f * s
    val bottom = 26f * s
    val plotW = size.width - left - right
    val plotH = size.height - top - bottom
    val slot = plotW / days.size
    val barW = 26f * s
    fun y(v: Float) = top + plotH - (v / max) * plotH

    ticks.forEach { v ->
      drawLine(palette.grid, Offset(left, y(v)), Offset(size.width - right, y(v)), 1f)
      label(
        measurer,
        v.roundToInt().toString(),
        left - 6f * s,
        y(v),
        palette.label,
        11f * s / density,
        alignEnd = true
      )
    }
    drawLine(
      palette.ink,
      Offset(left, y(target)),
      Offset(size.width - right, y(target)),
      strokeWidth = 1.2f * s,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 4f * s))
    )
    days.forEachIndexed { i, d ->
      val x = left + slot * i + (slot - barW) / 2f
      val h = (d.protein / max) * plotH
      val hit = d.protein >= target
      if (d.isToday) {
        drawRoundRect(
          c.protein,
          Offset(x, y(d.protein)),
          Size(barW, h),
          CornerRadius(4f * s),
          style = Stroke(2f * s)
        )
      } else {
        drawRoundRect(
          c.protein.copy(alpha = if (hit) 1f else 0.45f),
          Offset(x, y(d.protein)),
          Size(barW, h),
          CornerRadius(4f * s)
        )
      }
      label(
        measurer,
        d.protein.roundToInt().toString(),
        x + barW / 2f,
        y(d.protein) - 9f * s,
        palette.value,
        11f * s / density,
        bold = true
      )
      label(
        measurer,
        d.label,
        x + barW / 2f,
        size.height - 8f * s,
        palette.label,
        11f * s / density
      )
    }
  }
}

private class LineSpec(
  val values: List<Float>,
  val labels: List<String>,
  val min: Float,
  val max: Float,
  val ticks: List<Float>,
  val target: Float?,
  val color: Color,
  val valueText: (Float) -> String,
  val tickText: (Float) -> String
)

private fun DrawScope.lineSeries(measurer: TextMeasurer, palette: ChartPalette, spec: LineSpec) {
  val values = spec.values
  val labels = spec.labels
  val min = spec.min
  val max = spec.max
  val ticks = spec.ticks
  val target = spec.target
  val color = spec.color
  val valueText = spec.valueText
  val tickText = spec.tickText
  val s = size.width / CHART_W
  val left = 36f * s
  val right = 14f * s
  val top = 22f * s
  val bottom = 26f * s
  val plotW = size.width - left - right
  val plotH = size.height - top - bottom
  fun x(i: Int) = left + if (values.size == 1) 0f else i * plotW / (values.size - 1)
  fun y(v: Float) = top + plotH - ((v - min) / (max - min)) * plotH
  val fontSp = 11f * s / density

  ticks.forEach { v ->
    drawLine(palette.grid, Offset(left, y(v)), Offset(size.width - right, y(v)), 1f)
    label(measurer, tickText(v), left - 6f * s, y(v), palette.label, fontSp, alignEnd = true)
  }
  if (target != null) {
    drawLine(
      palette.ink,
      Offset(left, y(target)),
      Offset(size.width - right, y(target)),
      strokeWidth = 1.2f * s,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 4f * s))
    )
  }
  val area =
    Path().apply {
      moveTo(x(0), top + plotH)
      values.indices.forEach { lineTo(x(it), y(values[it].coerceIn(min, max))) }
      lineTo(x(values.size - 1), top + plotH)
      close()
    }
  drawPath(area, color.copy(alpha = 0.14f))
  val line =
    Path().apply {
      values.indices.forEach {
        val px = x(it)
        val py = y(values[it].coerceIn(min, max))
        if (it == 0) moveTo(px, py) else lineTo(px, py)
      }
    }
  drawPath(line, color, style = Stroke(2.5f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
  values.forEachIndexed { i, v ->
    val last = i == values.lastIndex
    val center = Offset(x(i), y(v.coerceIn(min, max)))
    drawCircle(if (last) color else palette.bg, if (last) 5f * s else 3.5f * s, center)
    drawCircle(color, if (last) 5f * s else 3.5f * s, center, style = Stroke(2f * s))
    if (i == 0 || last) {
      label(
        measurer,
        valueText(v),
        center.x,
        center.y - 10f * s,
        palette.value,
        fontSp,
        bold = true
      )
    }
    label(measurer, labels[i], x(i), size.height - 8f * s, palette.label, fontSp)
  }
}

@Composable
private fun CaloriesChart(days: List<DayPoint>, target: Int) {
  val palette = chartPalette()
  val color = Tiffin.colors.carb
  val measurer = rememberTextMeasurer()
  val max = maxOf(2600f, target * 1.2f, days.maxOf { it.calories } * 1.1f)
  Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(CHART_W / 170f)) {
    lineSeries(
      measurer,
      palette,
      LineSpec(
        values = days.map { it.calories.toFloat() },
        labels = days.map { it.label },
        min = 0f,
        max = max,
        ticks = listOf(0f, max / 2f, max),
        target = target.toFloat(),
        color = color,
        valueText = { "%,d".format(it.roundToInt()) },
        tickText = { it.roundToInt().toString() }
      )
    )
  }
}

@Composable
private fun WeightChart(readings: List<WeightEntity>) {
  val palette = chartPalette()
  val color = Tiffin.colors.fat
  val measurer = rememberTextMeasurer()
  val values = readings.map { it.weightKg }
  val lo = (values.min() - 1f).toInt().toFloat()
  val hi = (values.max() + 1f).toInt().toFloat() + 1f
  val labels = readings.map { it.dateIso.takeLast(5) }
  Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(CHART_W / 160f)) {
    lineSeries(
      measurer,
      palette,
      LineSpec(
        values = values,
        labels = labels,
        min = lo,
        max = hi,
        ticks = listOf(lo, (lo + hi) / 2f, hi),
        target = null,
        color = color,
        valueText = { "%.1f".format(it) },
        tickText = { it.roundToInt().toString() }
      )
    )
  }
}
