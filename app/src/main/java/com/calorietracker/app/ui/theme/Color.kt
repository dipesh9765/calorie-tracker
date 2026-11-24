package com.calorietracker.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

// The dark half of the shared design tokens (see docs/DESIGN.md): a green-black paper, warm
// off-white ink, and one accent. Up/good, caution and bad keep their meaning; the second data hue
// is only for series that must be told apart (macros).
val Signal = Color(0xFFFF7F5F)
val OnSignal = Color(0xFF1A0E09)
val Paper = Color(0xFF121815)
val Panel = Color(0xFF161D19)
val Raised = Color(0xFF1F2923)
val Ink = Color(0xFFE6EBE4)
val InkSoft = Color(0xFFB4BEB6)
val Edge = Color(0xFF6A786F)
val Line = Color(0xFF2B362F)
val Ok = Color(0xFF6FCF97)
val Warn = Color(0xFFE2B552)
val Bad = Color(0xFFFF9186)
val BadContainer = Color(0xFF3A1B18)
val DataBlue = Color(0xFF8FB4D9)

val DarkColorScheme =
  darkColorScheme(
    primary = Signal,
    onPrimary = OnSignal,
    primaryContainer = Raised,
    onPrimaryContainer = Ink,
    background = Paper,
    surface = Panel,
    surfaceVariant = Raised,
    onBackground = Ink,
    onSurface = Ink,
    onSurfaceVariant = InkSoft,
    outline = Edge,
    outlineVariant = Line,
    error = Bad,
    onError = OnSignal,
    errorContainer = BadContainer,
    onErrorContainer = Ink
  )
