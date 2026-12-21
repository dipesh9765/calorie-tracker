package com.calorietracker.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Radii grow with the size of the surface: fields and rows, then buttons and dialogs, then sheets.
private val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

// The system sans, with tabular digits on figures so amounts line up down a list.
private val Base = Typography()

private val AppTypography =
  Typography(
    displayLarge =
      Base.displayLarge.copy(fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
    displayMedium =
      Base.displayMedium.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
    displaySmall =
      Base.displaySmall.copy(fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium =
      Base.titleMedium.copy(fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
  )

/** Follows the system light/dark setting. */
@Composable
fun CalorieTrackerTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val palette = if (darkTheme) DarkPalette else LightPalette
  CompositionLocalProvider(LocalAppPalette provides palette) {
    MaterialTheme(
      colorScheme = palette.toColorScheme(),
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
