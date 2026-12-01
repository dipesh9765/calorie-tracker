package com.calorietracker.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The Tiffin palette: deep green surfaces, a warm turmeric accent, and one colour per macro. Both
 * variants come straight from the approved design prototype.
 */
@Immutable
data class TiffinColors(
  val isDark: Boolean,
  /** Screen background. */
  val bg: Color,
  /** Panels, inputs and the tab bar. */
  val surface: Color,
  /** Primary text. */
  val ink: Color,
  /** Secondary text. */
  val ink2: Color,
  /** Hairlines and empty tracks. */
  val line: Color,
  val accent: Color,
  val onAccent: Color,
  /** Used when a target is exceeded. */
  val over: Color,
  val protein: Color,
  val carb: Color,
  val fat: Color
)

val LightTiffin =
  TiffinColors(
    isDark = false,
    bg = Color(0xFFE6ECEA),
    surface = Color(0xFFF4F7F6),
    ink = Color(0xFF10302B),
    ink2 = Color(0xFF46605A),
    line = Color(0xFFC3CFCB),
    accent = Color(0xFFE5A00D),
    onAccent = Color(0xFF10302B),
    over = Color(0xFFB5342A),
    protein = Color(0xFF3F8F5C),
    carb = Color(0xFFE5A00D),
    fat = Color(0xFF4F86A0)
  )

val DarkTiffin =
  TiffinColors(
    isDark = true,
    bg = Color(0xFF0D2420),
    surface = Color(0xFF143029),
    ink = Color(0xFFE6ECEA),
    ink2 = Color(0xFF9FB5AF),
    line = Color(0xFF25473F),
    accent = Color(0xFFF0B429),
    onAccent = Color(0xFF10302B),
    over = Color(0xFFFF9084),
    protein = Color(0xFF5DB27E),
    carb = Color(0xFFF0B429),
    fat = Color(0xFF7FB4CC)
  )
