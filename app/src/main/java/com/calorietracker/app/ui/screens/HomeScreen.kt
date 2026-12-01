package com.calorietracker.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.presentation.home.HomeUiEvent
import com.calorietracker.app.presentation.home.HomeUiState
import com.calorietracker.app.ui.components.Rule
import com.calorietracker.app.ui.components.ScreenTitle
import com.calorietracker.app.ui.components.SectionTitle
import com.calorietracker.app.ui.components.SubText
import com.calorietracker.app.ui.components.TiffinButton
import com.calorietracker.app.ui.components.TiffinPanel
import com.calorietracker.app.ui.components.TiffinSwitch
import com.calorietracker.app.ui.components.TiffinTextField
import com.calorietracker.app.ui.components.TouchTarget
import com.calorietracker.app.ui.theme.Tiffin
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sqrt

private const val PLATE_VIEWBOX = 240f
private const val PLATE_INNER = 54f
private const val PLATE_OUTER = 102f
private const val SECTOR_GAP_DEGREES = 2.5f
private const val WATER_PIPS = 12
private const val WATER_PER_PIP_ML = 250
private const val MS_PER_ML_L = 1000f

/** Today: the plate, water and creatine, today's meals, and a composer pinned to the bottom. */
@Composable
fun HomeScreen(
  state: HomeUiState,
  onEvent: (HomeUiEvent) -> Unit,
  onTakePhoto: () -> Unit,
  onPickPhoto: () -> Unit
) {
  var input by remember { mutableStateOf("") }

  Column(modifier = Modifier.fillMaxSize().imePadding()) {
    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 22.dp),
      verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
      item { Header() }
      item { Hero(state) }
      state.coachAdvice
        .takeIf { it.isNotBlank() }
        ?.let { advice ->
          item {
            TiffinPanel {
              SectionTitle("From your dietitian")
              Text(advice, color = Tiffin.colors.ink, fontSize = 15.sp, lineHeight = 21.sp)
            }
          }
        }
      item { Habits(state, onEvent) }
      item { MealsHeader(state.todayMeals.size) }
      if (state.todayMeals.isEmpty()) {
        item { EmptyMeals() }
      } else {
        items(state.todayMeals, key = { it.id }) { meal ->
          MealRow(meal = meal, onRemove = { onEvent(HomeUiEvent.DeleteMeal(meal)) })
        }
        item { Rule() }
      }
    }

    Composer(
      value = input,
      onValueChange = { input = it },
      loading = state.isLoadingAi,
      onSubmit = {
        if (input.isNotBlank() && !state.isLoadingAi) {
          onEvent(HomeUiEvent.SubmitMealInput(input))
          input = ""
        }
      },
      onTakePhoto = onTakePhoto,
      onPickPhoto = onPickPhoto
    )
  }
}

@Composable
private fun Header() {
  val today = remember { LocalDate.now() }
  val hour = remember { java.time.LocalTime.now().hour }
  val greeting =
    when {
      hour < 12 -> "Good morning"
      hour < 17 -> "Good afternoon"
      else -> "Good evening"
    }
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    SubText(
      today.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.getDefault())),
      size = 14
    )
    ScreenTitle(greeting)
  }
}

@Composable
private fun Hero(state: HomeUiState) {
  val c = Tiffin.colors
  val profile = state.profile
  val macros = profile.macroTargets()
  val totals = state.totals
  val kcalLeft = profile.targetDailyCalories - totals.calories

  val protein = MacroProgress("Protein", totals.protein, profile.targetDailyProteinGrams, c.protein)
  val carbs = MacroProgress("Carbs", totals.carbs, macros.carbsGrams, c.carb)
  val fat = MacroProgress("Fat", totals.fat, macros.fatGrams, c.fat)

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Plate(listOf(protein, carbs, fat), kcalLeft)
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      listOf(protein, carbs, fat).forEach { LegendItem(it) }
    }
  }
}

private data class MacroProgress(
  val label: String,
  val current: Float,
  val target: Float,
  val color: Color
) {
  val fraction: Float
    get() = if (target > 0f) current / target else 0f

  val over: Boolean
    get() = target > 0f && current > target
}

@Composable
private fun LegendItem(macro: MacroProgress) {
  val c = Tiffin.colors
  Row(verticalAlignment = Alignment.Top) {
    Box(Modifier.padding(top = 3.dp).size(14.dp).clip(CircleShape).background(macro.color))
    Spacer(Modifier.width(8.dp))
    Column {
      Text(macro.label, color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
      Row {
        Text(
          "${macro.current.roundToInt()} of ${macro.target.roundToInt()} g",
          color = c.ink2,
          fontSize = 13.sp
        )
        if (macro.over) {
          Text(" over", color = c.over, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

/**
 * The plate: three sectors (protein, carbs, fat) that fill outward from the centre as the day's
 * meals add up, with the calories left in the middle.
 */
@Composable
private fun Plate(macros: List<MacroProgress>, kcalLeft: Int) {
  val c = Tiffin.colors
  val fills = macros.map { rememberAnimatedFraction(it.fraction) }
  val startAngles = listOf(-90f, 30f, 150f)
  val numberFormat = remember { NumberFormat.getIntegerInstance() }

  Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val s = size.minDimension / PLATE_VIEWBOX
      val center = Offset(size.width / 2f, size.height / 2f)
      drawCircle(c.surface, radius = 116f * s, center = center)
      drawCircle(c.line, radius = 116f * s, center = center, style = Stroke(1.5f * s))
      drawCircle(c.line, radius = 108f * s, center = center, style = Stroke(1f * s))
      macros.forEachIndexed { i, macro ->
        val start = startAngles[i]
        val track = sectorPath(center, start, start + 120f, PLATE_INNER * s, PLATE_OUTER * s)
        drawPath(track, c.line.copy(alpha = 0.55f))
        if (macro.over) drawPath(track, c.over, style = Stroke(2f * s))
        val p = fills[i].value.coerceIn(0f, 1f)
        if (p > 0.004f) {
          val outer =
            sqrt(
              PLATE_INNER * PLATE_INNER +
                p * (PLATE_OUTER * PLATE_OUTER - PLATE_INNER * PLATE_INNER)
            )
          drawPath(sectorPath(center, start, start + 120f, PLATE_INNER * s, outer * s), macro.color)
        }
      }
      drawCircle(c.bg, radius = (PLATE_INNER - 6f) * s, center = center)
      drawCircle(c.line, radius = (PLATE_INNER - 6f) * s, center = center, style = Stroke(1f * s))
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        numberFormat.format(kotlin.math.abs(kcalLeft)),
        color = if (kcalLeft < 0) c.over else c.ink,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold
      )
      Text(if (kcalLeft < 0) "kcal over" else "kcal left", color = c.ink2, fontSize = 12.sp)
    }
  }
}

private fun sectorPath(center: Offset, startDeg: Float, endDeg: Float, r0: Float, r1: Float): Path {
  val a0 = startDeg + SECTOR_GAP_DEGREES
  val sweep = (endDeg - startDeg) - 2f * SECTOR_GAP_DEGREES
  val outer = Rect(center.x - r1, center.y - r1, center.x + r1, center.y + r1)
  val inner = Rect(center.x - r0, center.y - r0, center.x + r0, center.y + r0)
  return Path().apply {
    arcTo(outer, a0, sweep, true)
    arcTo(inner, a0 + sweep, -sweep, false)
    close()
  }
}

@Composable
private fun rememberAnimatedFraction(target: Float): androidx.compose.runtime.State<Float> {
  val anim = remember { Animatable(0f) }
  val first = remember { booleanArrayOf(true) }
  LaunchedEffect(target) {
    val duration = if (first[0]) PLATE_FIRST_MS else PLATE_UPDATE_MS
    first[0] = false
    anim.animateTo(target, tween(duration))
  }
  return anim.asState()
}

private const val PLATE_FIRST_MS = 900
private const val PLATE_UPDATE_MS = 450

@Composable
private fun Habits(state: HomeUiState, onEvent: (HomeUiEvent) -> Unit) {
  val c = Tiffin.colors
  val water = state.dailyLog.waterMl
  val lit = (water / WATER_PER_PIP_ML).coerceAtMost(WATER_PIPS)
  TiffinPanel {
    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Water", color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        SubText(
          "${formatLiters(water)} of ${formatTargetLiters(state.profile.targetWaterLiters)} L"
        )
      }
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
        repeat(WATER_PIPS) { i ->
          Box(
            Modifier.weight(1f)
              .height(10.dp)
              .clip(RoundedCornerShape(3.dp))
              .background(if (i < lit) c.fat else c.line)
          )
        }
      }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      TiffinButton("Add 250 ml", { onEvent(HomeUiEvent.AddWater(250)) })
      TiffinButton("Add 500 ml", { onEvent(HomeUiEvent.AddWater(500)) })
    }
    Rule()
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text("Creatine", color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        SubText("${state.profile.targetDailyCreatineGrams.roundToInt()} g, once a day")
      }
      TiffinSwitch(
        checked = state.dailyLog.creatineTaken,
        onCheckedChange = { onEvent(HomeUiEvent.ToggleCreatine) }
      )
    }
  }
}

private fun formatLiters(ml: Int): String = trimDecimals(ml / MS_PER_ML_L)

private fun formatTargetLiters(liters: Float): String = trimDecimals(liters)

private fun trimDecimals(value: Float): String =
  "%.2f".format(Locale.US, value).trimEnd('0').trimEnd('.').ifEmpty { "0" }

@Composable
private fun MealsHeader(count: Int) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    SectionTitle("Today's meals")
    if (count > 0) SubText("$count logged")
  }
}

@Composable
private fun EmptyMeals() {
  Column {
    Rule()
    SubText(
      "Nothing logged yet. Type what you ate below, or add a photo of the plate.",
      modifier = Modifier.padding(vertical = 18.dp),
      size = 15
    )
    Rule()
  }
}

@Composable
private fun MealRow(meal: Meal, onRemove: () -> Unit) {
  val c = Tiffin.colors
  val time = remember(meal.timestamp) { formatTime(meal.timestamp) }
  Column {
    Rule()
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(time, color = c.ink2, fontSize = 12.5.sp, modifier = Modifier.width(58.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(meal.foodName, color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text(
          "Protein ${meal.proteinGrams.roundToInt()} g   Carbs ${meal.carbsGrams.roundToInt()} g   " +
            "Fat ${meal.fatGrams.roundToInt()} g",
          color = c.ink2,
          fontSize = 12.5.sp
        )
      }
      Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(horizontal = 8.dp)) {
        Text(
          meal.calories.toString(),
          color = c.ink,
          fontSize = 15.sp,
          fontWeight = FontWeight.SemiBold
        )
        Text("kcal", color = c.ink2, fontSize = 11.5.sp)
      }
      Box(
        modifier = Modifier.size(TouchTarget).clip(CircleShape).clickable(onClick = onRemove),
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
}

private fun formatTime(timestamp: Long): String =
  Instant.ofEpochMilli(timestamp)
    .atZone(ZoneId.systemDefault())
    .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
    .lowercase(Locale.getDefault())

/** The meal input pinned to the bottom of Today: photo, text, send. */
@Composable
private fun Composer(
  value: String,
  onValueChange: (String) -> Unit,
  loading: Boolean,
  onSubmit: () -> Unit,
  onTakePhoto: () -> Unit,
  onPickPhoto: () -> Unit
) {
  val c = Tiffin.colors
  Column(modifier = Modifier.fillMaxWidth().background(c.bg)) {
    Rule()
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      PhotoButton(onTakePhoto = onTakePhoto, onPickPhoto = onPickPhoto)
      TiffinTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = "2 rotis with dal and a scoop of whey",
        modifier = Modifier.weight(1f),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { onSubmit() })
      )
      SendButton(
        enabled = value.isNotBlank() && !loading,
        loading = loading,
        onClick = onSubmit,
        description = "Log meal"
      )
    }
  }
}

@Composable
internal fun PhotoButton(
  onTakePhoto: () -> Unit,
  onPickPhoto: () -> Unit,
  enabled: Boolean = true
) {
  val c = Tiffin.colors
  var open by remember { mutableStateOf(false) }
  Box {
    Box(
      modifier =
        Modifier.size(TouchTarget)
          .clip(CircleShape)
          .background(c.surface)
          .border(1.dp, c.line, CircleShape)
          .clickable(enabled = enabled) { open = true },
      contentAlignment = Alignment.Center
    ) {
      Icon(
        Icons.Default.PhotoCamera,
        contentDescription = "Log a meal from a photo",
        tint = if (enabled) c.ink else c.ink2
      )
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
      DropdownMenuItem(
        text = { Text("Take a photo") },
        leadingIcon = { Icon(Icons.Default.PhotoCamera, contentDescription = null) },
        onClick = {
          open = false
          onTakePhoto()
        }
      )
      DropdownMenuItem(
        text = { Text("Choose from gallery") },
        leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null) },
        onClick = {
          open = false
          onPickPhoto()
        }
      )
    }
  }
}

@Composable
internal fun SendButton(
  enabled: Boolean,
  loading: Boolean,
  onClick: () -> Unit,
  description: String = "Send"
) {
  val c = Tiffin.colors
  Box(
    modifier =
      Modifier.size(TouchTarget)
        .clip(CircleShape)
        .background(if (enabled || loading) c.accent else c.line)
        .clickable(enabled = enabled, onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    if (loading) {
      CircularProgressIndicator(
        modifier = Modifier.size(22.dp),
        strokeWidth = 2.dp,
        color = c.onAccent
      )
    } else {
      Icon(
        Icons.Default.ArrowUpward,
        contentDescription = description,
        tint = if (enabled) c.onAccent else c.ink2
      )
    }
  }
}
