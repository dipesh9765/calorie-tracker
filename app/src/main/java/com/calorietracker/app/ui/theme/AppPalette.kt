package com.calorietracker.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// White cards on a grouped gray page (deep blue-gray in dark), a vivid indigo for actions and the
// hero card, amber for warnings, green for good news, and one saturated colour per meal type and
// macro. The same look as the money tracker: tokens below are read through composable getters so
// every screen follows light and dark automatically.

/** Semantic colours for one appearance. */
@Immutable
data class AppPalette(
  val isDark: Boolean,
  val page: Color,
  val card: Color,
  val fill: Color,
  val fill2: Color,
  val ink: Color,
  val inkSoft: Color,
  val edge: Color,
  val line: Color,
  val indigo: Color,
  val onIndigo: Color,
  val indigoTint: Color,
  val onIndigoTint: Color,
  val hero: Color,
  val amber: Color,
  val amberTint: Color,
  val onAmberTint: Color,
  val gain: Color,
  val violetInk: Color,
  val error: Color,
  val errorTint: Color,
)

val LightPalette =
  AppPalette(
    isDark = false,
    page = Color(0xFFF2F2F7),
    card = Color(0xFFFFFFFF),
    fill = Color(0xFFEDEDF3),
    fill2 = Color(0xFFE5E5EC),
    ink = Color(0xFF0B0B14),
    inkSoft = Color(0xFF5F5F6B),
    edge = Color(0xFF8A8A96),
    line = Color(0xFFE3E3EA),
    indigo = Color(0xFF5B46F6),
    onIndigo = Color.White,
    indigoTint = Color(0xFFE6E2FF),
    onIndigoTint = Color(0xFF1F1478),
    hero = Color(0xFF5B46F6),
    amber = Color(0xFF8F5300),
    amberTint = Color(0xFFFFEDC2),
    onAmberTint = Color(0xFF4D2F00),
    gain = Color(0xFF0A7A39),
    violetInk = Color(0xFF6326D9),
    error = Color(0xFFD70015),
    errorTint = Color(0xFFFFE3E3),
  )

val DarkPalette =
  AppPalette(
    isDark = true,
    page = Color(0xFF0F0F17),
    card = Color(0xFF1C1C28),
    fill = Color(0xFF272736),
    fill2 = Color(0xFF333345),
    ink = Color(0xFFF2F2F7),
    inkSoft = Color(0xFFB0B0BE),
    edge = Color(0xFF747484),
    line = Color(0xFF30303F),
    indigo = Color(0xFF9D92FF),
    onIndigo = Color(0xFF15104A),
    indigoTint = Color(0xFF342A9E),
    onIndigoTint = Color(0xFFE6E2FF),
    hero = Color(0xFF4A37D6),
    amber = Color(0xFFFFC53D),
    amberTint = Color(0xFF433100),
    onAmberTint = Color(0xFFFFE4A6),
    gain = Color(0xFF3DDC84),
    violetInk = Color(0xFFB899FF),
    error = Color(0xFFFF6961),
    errorTint = Color(0xFF5C1512),
  )

val LocalAppPalette = staticCompositionLocalOf { DarkPalette }

val PrimaryBlue: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.indigo

val BackgroundDark: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.page

val SurfaceDark: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.card

val SurfaceCard: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.fill

val AccentEmerald: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.gain

val AccentOrange: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.amber

val AccentPurple: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.violetInk

val DestructiveRed: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.error

val TextPrimary: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.ink

val TextSecondary: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.inkSoft

val TextTertiary: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.edge

val Separator: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.line

/** The filled card behind the day's main figure; white text sits on it in both themes. */
val HeroColor: Color
  @Composable @ReadOnlyComposable get() = LocalAppPalette.current.hero

/** Behind the Delete button revealed by swiping a row; white text sits on it. */
val DeleteRed = Color(0xFFD70015)

/**
 * A colour family: [tint] behind chips, [ink] for text on the page, [solid] for icon tiles (white
 * glyph) and bar segments.
 */
data class ColorStyle(val tint: Color, val ink: Color, val solid: Color)

private fun style(
  dark: Boolean,
  solid: Long,
  tintLight: Long,
  inkLight: Long,
  tintDark: Long,
  inkDark: Long,
) =
  if (dark) ColorStyle(Color(tintDark), Color(inkDark), Color(solid))
  else ColorStyle(Color(tintLight), Color(inkLight), Color(solid))

/** The three things the day is measured in. */
enum class Macro {
  PROTEIN,
  CARBS,
  FAT
}

@Composable
@ReadOnlyComposable
fun macroStyle(macro: Macro): ColorStyle {
  val dark = LocalAppPalette.current.isDark
  return when (macro) {
    Macro.PROTEIN -> style(dark, 0xFF0A7AFF, 0xFFDCEBFF, 0xFF0056BF, 0xFF0E2C55, 0xFF6DB1FF)
    Macro.CARBS -> style(dark, 0xFFFF7A00, 0xFFFFE7D1, 0xFFA64500, 0xFF46260C, 0xFFFFA055)
    Macro.FAT -> style(dark, 0xFF8E52FF, 0xFFEEE5FF, 0xFF6326D9, 0xFF322060, 0xFFB899FF)
  }
}

/** A meal type's colours. Unknown names fall back to gray. */
@Composable
@ReadOnlyComposable
fun mealStyle(category: String): ColorStyle {
  val dark = LocalAppPalette.current.isDark
  return when (category.lowercase()) {
    "breakfast" -> style(dark, 0xFFFF7A00, 0xFFFFE7D1, 0xFFA64500, 0xFF46260C, 0xFFFFA055)
    "lunch" -> style(dark, 0xFF1FA84F, 0xFFDAF5E2, 0xFF0A7A39, 0xFF10401F, 0xFF55DC85)
    "dinner" -> style(dark, 0xFF8E52FF, 0xFFEEE5FF, 0xFF6326D9, 0xFF322060, 0xFFB899FF)
    "snack" -> style(dark, 0xFFF5286E, 0xFFFFE0EC, 0xFFB80F4F, 0xFF4F1430, 0xFFFF7AAB)
    "supplement" -> style(dark, 0xFF00A896, 0xFFD2F5F0, 0xFF006B60, 0xFF0A3D38, 0xFF43D9C8)
    else -> style(dark, 0xFF77778A, 0xFFE5E5EC, 0xFF53535F, 0xFF333345, 0xFFB0B0BE)
  }
}

fun AppPalette.toColorScheme(): ColorScheme =
  if (isDark) {
    darkColorScheme(
      primary = indigo,
      onPrimary = onIndigo,
      primaryContainer = indigoTint,
      onPrimaryContainer = onIndigoTint,
      secondary = inkSoft,
      onSecondary = onIndigo,
      secondaryContainer = indigoTint,
      onSecondaryContainer = onIndigoTint,
      tertiary = amber,
      onTertiary = onAmberTint,
      tertiaryContainer = amberTint,
      onTertiaryContainer = onAmberTint,
      background = page,
      onBackground = ink,
      surface = page,
      onSurface = ink,
      surfaceVariant = fill,
      onSurfaceVariant = inkSoft,
      surfaceContainerLowest = card,
      surfaceContainerLow = card,
      surfaceContainer = fill,
      surfaceContainerHigh = fill,
      surfaceContainerHighest = fill2,
      outline = edge,
      outlineVariant = line,
      error = error,
      onError = onIndigo,
      errorContainer = errorTint,
      onErrorContainer = error,
      inverseSurface = Color(0xFFF2F2F7),
      inverseOnSurface = Color(0xFF1C1C28),
      inversePrimary = Color(0xFF5B46F6),
    )
  } else {
    lightColorScheme(
      primary = indigo,
      onPrimary = onIndigo,
      primaryContainer = indigoTint,
      onPrimaryContainer = onIndigoTint,
      secondary = inkSoft,
      onSecondary = Color.White,
      secondaryContainer = indigoTint,
      onSecondaryContainer = onIndigoTint,
      tertiary = amber,
      onTertiary = Color.White,
      tertiaryContainer = amberTint,
      onTertiaryContainer = onAmberTint,
      background = page,
      onBackground = ink,
      surface = page,
      onSurface = ink,
      surfaceVariant = fill,
      onSurfaceVariant = inkSoft,
      surfaceContainerLowest = card,
      surfaceContainerLow = card,
      surfaceContainer = fill,
      surfaceContainerHigh = card,
      surfaceContainerHighest = fill2,
      outline = edge,
      outlineVariant = line,
      error = error,
      onError = Color.White,
      errorContainer = errorTint,
      onErrorContainer = error,
      inverseSurface = Color(0xFF2C2C3A),
      inverseOnSurface = Color(0xFFF2F2F7),
      inversePrimary = Color(0xFF9D92FF),
    )
  }
