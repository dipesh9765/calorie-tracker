package com.calorietracker.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.ui.theme.TextPrimary
import com.calorietracker.app.ui.theme.TextSecondary

/** Thin rounded progress bar that animates to its value. */
@Composable
fun ProgressBar(progress: Float, color: Color, modifier: Modifier = Modifier, height: Int = 6) {
  val animated by
    animateFloatAsState(progress.coerceIn(0f, 1f), animationSpec = tween(700), label = "bar")
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(height.dp)
        .clip(RoundedCornerShape(50))
        .background(color.copy(alpha = 0.16f))
  ) {
    Box(
      modifier =
        Modifier.fillMaxHeight()
          .fillMaxWidth(animated)
          .clip(RoundedCornerShape(50))
          .background(color)
    )
  }
}

/** One macro: name on the left, eaten / target on the right, bar underneath. */
@Composable
fun MacroCard(
  label: String,
  currentGrams: Float,
  targetGrams: Float,
  color: Color,
  modifier: Modifier = Modifier,
) {
  val progress = if (targetGrams > 0f) currentGrams / targetGrams else 0f
  Column(modifier = modifier) {
    Text(label, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    Row(
      verticalAlignment = Alignment.Bottom,
      modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
    ) {
      Text(
        "${currentGrams.toInt()}",
        color = TextPrimary,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
      )
      Text(
        " / ${targetGrams.toInt()} g",
        color = TextSecondary,
        fontSize = 12.sp,
        modifier = Modifier.padding(bottom = 3.dp),
      )
    }
    ProgressBar(progress = progress, color = color)
  }
}
