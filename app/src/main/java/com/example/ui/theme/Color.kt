package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// True AMOLED Black + Clean Stock Apple-style Liquid Glass surfaces
val AmoledBlack = Color(0xFF000000)
val DeepVoid = Color(0xFF0A0A0C)

// Crisp, lightweight frosted glass fills (no heavy neon tint soup)
val GlassBaseLow = Color(0x14FFFFFF)       // Subtle resting glass surface (~8% white)
val GlassBaseMedium = Color(0x1EFFFFFF)    // Elevated glass card (~12% white)
val GlassBaseHigh = Color(0x28FFFFFF)      // Active / highlighted glass (~16% white)
val DockFrostTop = Color(0xD6121216)       // Sleek floating dock glass top
val DockFrostBottom = Color(0xEB09090B)    // Sleek floating dock glass bottom

// Whisper-thin refractive hairline rims (iOS 26/27 stock specular edge)
val GlassRimBright = Color(0x47FFFFFF)     // Top specular catchlight (~28% white)
val GlassRimSoft = Color(0x1FFFFFFF)       // Subtle edge hairline (~12% white)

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
