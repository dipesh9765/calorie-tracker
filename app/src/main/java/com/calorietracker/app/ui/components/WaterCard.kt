package com.calorietracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.ui.theme.PrimaryBlue
import com.calorietracker.app.ui.theme.TextPrimary
import com.calorietracker.app.ui.theme.TextSecondary

private val QUICK_ADD_ML = listOf(250, 500)

/** Today's water intake with one-tap quick-add buttons. */
@Composable
fun WaterCard(
  liters: Float,
  targetLiters: Float,
  onAdd: (ml: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = rememberHaptics()
  val progress = if (targetLiters > 0f) liters / targetLiters else 0f
  InsetCard(modifier = modifier) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier.size(40.dp).background(PrimaryBlue, RoundedCornerShape(10.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color.White)
        }
        Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
          Text("Water", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
          Text(
            text = "${"%.2f".format(liters)} / ${"%.1f".format(targetLiters)} L",
            color = TextSecondary,
            fontSize = 13.sp,
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          QUICK_ADD_ML.forEach { ml ->
            Text(
              text = "+$ml ml",
              color = PrimaryBlue,
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              modifier =
                Modifier.clip(RoundedCornerShape(50))
                  .background(PrimaryBlue.copy(alpha = 0.12f))
                  .clickable {
                    haptics.tick()
                    onAdd(ml)
                  }
                  .padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }
      }
      ProgressBar(progress = progress, color = PrimaryBlue, modifier = Modifier.fillMaxWidth())
    }
  }
}
