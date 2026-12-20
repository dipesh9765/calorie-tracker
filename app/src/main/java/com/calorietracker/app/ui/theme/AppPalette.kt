package com.calorietracker.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

/** Semantic colours for one appearance. Screens read them through the tokens below. */
@Immutable
data class AppPalette(
  val isDark: Boolean,
  val background: Color,
  val card: Color,
  val fill: Color,
  val label: Color,
  val secondaryLabel: Color,
  val tertiaryLabel: Color,
  val separator: Color,
  val blue: Color,
  val green: Color,
  val orange: Color,
  val purple: Color,
  val red: Color,
)

val LightPalette =
  AppPalette(
    isDark = false,
    background = Color(0xFFF2F2F7),
    card = Color(0xFFFFFFFF),
    fill = Color(0xFFEFEFF4),
    label = Color(0xFF1C1C1E),
    secondaryLabel = Color(0xFF6E6E73),
    tertiaryLabel = Color(0xFFAEAEB2),
    separator = Color(0xFFE3E3E8),
    blue = Color(0xFF007AFF),
    green = Color(0xFF1E9E48),
    orange = Color(0xFFE07400),
    purple = Color(0xFFAF52DE),
    red = Color(0xFFFF3B30),
  )

val DarkPalette =
  AppPalette(
    isDark = true,
    background = Color(0xFF000000),
    card = Color(0xFF1C1C1E),
    fill = Color(0xFF2C2C2E),
    label = Color(0xFFF5F5F7),
    secondaryLabel = Color(0xFF9A9AA1),
    tertiaryLabel = Color(0xFF636366),
    separator = Color(0xFF38383A),
    blue = Color(0xFF0A84FF),
    green = Color(0xFF30D158),
    orange = Color(0xFFFF9F0A),
    purple = Color(0xFFBF5AF2),
    red = Color(0xFFFF453A),
  )

val LocalAppPalette = staticCompositionLocalOf { DarkPalette }

// Tokens: the same names the screens always used, now following light/dark automatically.
val PrimaryBlue: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.blue

val BackgroundDark: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.background

val SurfaceDark: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.card

val SurfaceCard: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.fill

val AccentEmerald: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.green

val AccentOrange: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.orange

val AccentPurple: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.purple

val DestructiveRed: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.red

val TextPrimary: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.label

val TextSecondary: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.secondaryLabel

val TextTertiary: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.tertiaryLabel

val Separator: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.separator

fun AppPalette.toColorScheme(): ColorScheme {
  val tintedBlue = blue.copy(alpha = 0.16f).compositeOver(card)
  return if (isDark) {
    darkColorScheme(
      primary = blue,
      onPrimary = Color.White,
      primaryContainer = tintedBlue,
      onPrimaryContainer = blue,
      secondaryContainer = tintedBlue,
      onSecondaryContainer = blue,
      background = background,
      onBackground = label,
      surface = card,
      onSurface = label,
      surfaceVariant = fill,
      onSurfaceVariant = secondaryLabel,
      surfaceContainerLowest = background,
      surfaceContainerLow = card,
      surfaceContainer = card,
      surfaceContainerHigh = card,
      surfaceContainerHighest = fill,
      outline = tertiaryLabel,
      outlineVariant = separator,
      error = red,
      inverseSurface = Color(0xFFF2F2F7),
      inverseOnSurface = Color(0xFF1C1C1E),
      inversePrimary = Color(0xFF0A6CFF),
    )
  } else {
    lightColorScheme(
      primary = blue,
      onPrimary = Color.White,
      primaryContainer = tintedBlue,
      onPrimaryContainer = blue,
      secondaryContainer = tintedBlue,
      onSecondaryContainer = blue,
      background = background,
      onBackground = label,
      surface = card,
      onSurface = label,
      surfaceVariant = fill,
      onSurfaceVariant = secondaryLabel,
      surfaceContainerLowest = background,
      surfaceContainerLow = card,
      surfaceContainer = card,
      surfaceContainerHigh = card,
      surfaceContainerHighest = fill,
      outline = tertiaryLabel,
      outlineVariant = separator,
      error = red,
      inverseSurface = Color(0xFF2C2C2E),
      inverseOnSurface = Color(0xFFF5F5F7),
      inversePrimary = Color(0xFF64A8FF),
    )
  }
}
