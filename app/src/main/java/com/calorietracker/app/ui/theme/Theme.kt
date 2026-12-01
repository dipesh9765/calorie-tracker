package com.calorietracker.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalTiffinColors = staticCompositionLocalOf { DarkTiffin }

/** Shortcut to the active palette: `Tiffin.colors.ink`. */
object Tiffin {
  val colors: TiffinColors
    @Composable @ReadOnlyComposable get() = LocalTiffinColors.current
}

/** How the user wants the app themed, stored on the profile as its [name]. */
enum class ThemeMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark");

  companion object {
    fun fromName(name: String): ThemeMode = entries.find { it.name == name } ?: SYSTEM
  }
}

@Composable
fun CalorieTrackerTheme(themeMode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
  val dark =
    when (themeMode) {
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
  val c = if (dark) DarkTiffin else LightTiffin
  val scheme =
    if (dark) {
      darkColorScheme(
        primary = c.accent,
        onPrimary = c.onAccent,
        primaryContainer = c.accent,
        onPrimaryContainer = c.onAccent,
        secondary = c.protein,
        secondaryContainer = c.accent,
        onSecondaryContainer = c.onAccent,
        tertiary = c.fat,
        background = c.bg,
        onBackground = c.ink,
        surface = c.surface,
        onSurface = c.ink,
        surfaceVariant = c.surface,
        onSurfaceVariant = c.ink2,
        surfaceContainerLowest = c.bg,
        surfaceContainerLow = c.bg,
        surfaceContainer = c.surface,
        surfaceContainerHigh = c.surface,
        surfaceContainerHighest = c.surface,
        outline = c.ink2,
        outlineVariant = c.line,
        error = c.over,
        inverseSurface = c.ink,
        inverseOnSurface = c.bg,
        inversePrimary = c.accent
      )
    } else {
      lightColorScheme(
        primary = c.accent,
        onPrimary = c.onAccent,
        primaryContainer = c.accent,
        onPrimaryContainer = c.onAccent,
        secondary = c.protein,
        secondaryContainer = c.accent,
        onSecondaryContainer = c.onAccent,
        tertiary = c.fat,
        background = c.bg,
        onBackground = c.ink,
        surface = c.surface,
        onSurface = c.ink,
        surfaceVariant = c.surface,
        onSurfaceVariant = c.ink2,
        surfaceContainerLowest = c.bg,
        surfaceContainerLow = c.bg,
        surfaceContainer = c.surface,
        surfaceContainerHigh = c.surface,
        surfaceContainerHighest = c.surface,
        outline = c.ink2,
        outlineVariant = c.line,
        error = c.over,
        inverseSurface = c.ink,
        inverseOnSurface = c.bg,
        inversePrimary = c.accent
      )
    }
  CompositionLocalProvider(LocalTiffinColors provides c) {
    MaterialTheme(colorScheme = scheme, content = content)
  }
}
