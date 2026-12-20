package com.calorietracker.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.ui.theme.AccentOrange
import com.calorietracker.app.ui.theme.PrimaryBlue
import com.calorietracker.app.ui.theme.TextPrimary
import com.calorietracker.app.ui.theme.TextSecondary

/** Activity-style ring: fills as calories are eaten, turns orange once over the target. */
@Composable
fun CalorieRing(
  currentCalories: Int,
  targetCalories: Int,
  modifier: Modifier = Modifier,
  size: Dp = 150.dp,
) {
  val progress = if (targetCalories > 0) currentCalories.toFloat() / targetCalories else 0f
  val animated by
    animateFloatAsState(progress.coerceIn(0f, 1f), animationSpec = tween(900), label = "ring")
  val over = currentCalories > targetCalories && targetCalories > 0
  val ringColor = if (over) AccentOrange else PrimaryBlue

  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
      val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
      val inset = stroke.width / 2
      val arcSize = Size(this.size.width - stroke.width, this.size.height - stroke.width)
      drawArc(
        color = ringColor.copy(alpha = 0.16f),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = arcSize,
        style = stroke,
      )
      if (animated > 0f) {
        drawArc(
          color = ringColor,
          startAngle = -90f,
          sweepAngle = 360f * animated,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = arcSize,
          style = stroke,
        )
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      val remaining = targetCalories - currentCalories
      Text(
        text = "${kotlin.math.abs(remaining)}",
        color = TextPrimary,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = if (remaining >= 0) "kcal left" else "kcal over",
        color = if (over) AccentOrange else TextSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}
