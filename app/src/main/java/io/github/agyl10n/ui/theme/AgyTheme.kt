package io.github.agyl10n.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AgyPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val recessed: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val divider: Color,
    val accent: Color,
    val accentSoft: Color,
    val positive: Color,
    val positiveSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val menuScrim: Color,
    val shadowAmbient: Color,
    val shadowSpot: Color,
    val pillBackground: Color,
    val pillText: Color
)

val LightAgyPalette = AgyPalette(
    isDark = false,
    canvas = Color(0xFFF2F2F7),
    surface = Color(0xFFFFFFFF),
    recessed = Color(0xFFE9E9EF),
    textPrimary = Color(0xFF111114),
    textSecondary = Color(0xFF6E6E73),
    textMuted = Color(0xFF9898A0),
    divider = Color(0xFFEAEAF0),
    accent = Color(0xFF007AFF),
    accentSoft = Color(0x16007AFF),
    positive = Color(0xFF34C759),
    positiveSoft = Color(0x1A34C759),
    warning = Color(0xFFFF9500),
    warningSoft = Color(0x1AFF9500),
    menuScrim = Color(0x16000000),      // ~8.5% black
    shadowAmbient = Color(0x12000000),
    shadowSpot = Color(0x18000000),
    pillBackground = Color(0xFF1C1C1E),
    pillText = Color(0xFFF5F5F7)
)

val DarkAgyPalette = AgyPalette(
    isDark = true,
    canvas = Color(0xFF000000),
    surface = Color(0xFF1C1C1E),
    recessed = Color(0xFF2C2C2E),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFF8E8E93),
    textMuted = Color(0xFF636366),
    divider = Color(0xFF2C2C2E),
    accent = Color(0xFF0A84FF),
    accentSoft = Color(0x240A84FF),
    positive = Color(0xFF30D158),
    positiveSoft = Color(0x2230D158),
    warning = Color(0xFFFF9F0A),
    warningSoft = Color(0x22FF9F0A),
    menuScrim = Color(0x47000000),      // ~28% black
    shadowAmbient = Color(0x40000000),
    shadowSpot = Color(0x55000000),
    pillBackground = Color(0xFF2C2C2E),
    pillText = Color(0xFFF5F5F7)
)

val LocalAgyPalette = staticCompositionLocalOf { LightAgyPalette }

@Composable
fun AgyTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkAgyPalette else LightAgyPalette
    CompositionLocalProvider(LocalAgyPalette provides palette, content = content)
}
