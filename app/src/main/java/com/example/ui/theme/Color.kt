package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Base Brand & Semantic Tokens
val AmoledBlack = Color(0xFF000000)
val DeepVoid = Color(0xFF0C0D11)
val LightCanvas = Color(0xFFF4F5F9)

// Default Dark Frosted Glass Tokens (kept as named constants for backward compatibility)
val GlassBaseLow = Color(0x14FFFFFF)
val GlassBaseMedium = Color(0x1EFFFFFF)
val GlassBaseHigh = Color(0x28FFFFFF)
val DockFrostTop = Color(0xD814151B)
val DockFrostBottom = Color(0xF00B0C10)

val GlassRimBright = Color(0x47FFFFFF)
val GlassRimSoft = Color(0x1FFFFFFF)

val TextPrimary = Color(0xFFF5F5F7)
val TextSecondary = Color(0xFFB8B8BE)
val TextMuted = Color(0xFF7D7D85)

val LiveRed = Color(0xFFFF453A)
val BufferingAmber = Color(0xFFFF9F0A)
val SuccessGreen = Color(0xFF32D74B)

data class NeonPalette(
    val primary: Color,
    val secondary: Color,
    val surfaceTint: Color
)

/**
 * Dynamic theme tokens powering Light, Dark, and Full AMOLED (white-stroke-only) modes.
 */
data class GlassThemeColors(
    val isLight: Boolean,
    val isAmoled: Boolean,
    val background: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val cardHighlightTop: Color,
    val cardHighlightBottom: Color,
    val dockTop: Color,
    val dockBottom: Color,
    val rimBright: Color,
    val rimSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val onAccent: Color,
    val sliderTrackInactive: Color,
    val pressFlashColor: Color,
    val strokeWidthDp: Float,
    val accentBorderAlpha: Float,
    val chipContainer: Color,
    val bottomDockFadeMid: Color,
    val dialogSurface: Color
)

val LightGlassColors = GlassThemeColors(
    isLight = true,
    isAmoled = false,
    background = LightCanvas,
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFF1F3F8),
    cardHighlightTop = Color(0xFFFFFFFF),
    cardHighlightBottom = Color(0xFFE7ECF6),
    dockTop = Color(0xE6FFFFFF),
    dockBottom = Color(0xF5F2F4F9),
    rimBright = Color(0x28000000),
    rimSoft = Color(0x14000000),
    textPrimary = Color(0xFF101216),
    textSecondary = Color(0xFF4F5460),
    textMuted = Color(0xFF818794),
    onAccent = Color(0xFFFFFFFF),
    sliderTrackInactive = Color(0x1F000000),
    pressFlashColor = Color(0xFF000000),
    strokeWidthDp = 0.8f,
    accentBorderAlpha = 0.65f,
    chipContainer = Color(0x0D000000),
    bottomDockFadeMid = Color(0xCCF4F5F9),
    dialogSurface = Color(0xFFFFFFFF)
)

val DarkGlassColors = GlassThemeColors(
    isLight = false,
    isAmoled = false,
    background = DeepVoid,
    cardTop = Color(0x22FFFFFF),
    cardBottom = Color(0x12FFFFFF),
    cardHighlightTop = Color(0x30FFFFFF),
    cardHighlightBottom = Color(0x1CFFFFFF),
    dockTop = DockFrostTop,
    dockBottom = DockFrostBottom,
    rimBright = GlassRimBright,
    rimSoft = GlassRimSoft,
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFFB8B8BE),
    textMuted = Color(0xFF7D7D85),
    onAccent = Color(0xFF000000),
    sliderTrackInactive = Color(0x26FFFFFF),
    pressFlashColor = Color(0xFFFFFFFF),
    strokeWidthDp = 0.7f,
    accentBorderAlpha = 0.62f,
    chipContainer = Color(0x16FFFFFF),
    bottomDockFadeMid = Color(0xCC0C0D11),
    dialogSurface = Color(0xFF14151C)
)

/**
 * Full AMOLED Night Mode: Pure #000000 black, zero filled cards,
 * minimal color, crisp white stroke outlines only — keeps ALL animations!
 */
val AmoledOutlineGlassColors = GlassThemeColors(
    isLight = false,
    isAmoled = true,
    background = AmoledBlack,
    cardTop = Color(0xFF000000),
    cardBottom = Color(0xFF000000),
    cardHighlightTop = Color(0xFF000000),
    cardHighlightBottom = Color(0xFF000000),
    dockTop = Color(0xF5000000),
    dockBottom = Color(0xFF000000),
    rimBright = Color(0xC2FFFFFF),
    rimSoft = Color(0x5EFFFFFF),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFB5B5BC),
    textMuted = Color(0xFF74747C),
    onAccent = Color(0xFF000000),
    sliderTrackInactive = Color(0x40FFFFFF),
    pressFlashColor = Color(0xFFFFFFFF),
    strokeWidthDp = 1.0f,
    accentBorderAlpha = 0.92f,
    chipContainer = Color(0xFF000000),
    bottomDockFadeMid = Color(0xE0000000),
    dialogSurface = Color(0xFF050505)
)
