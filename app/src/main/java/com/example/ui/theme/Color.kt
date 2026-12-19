package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// AMOLED True Black & True Translucent iOS 26 Liquid Glass Surfaces
val AmoledBlack = Color(0xFF000000)
val DeepVoid = Color(0xFF05070E)

// Translucent smoked glass layers so moving neon aurora glows clearly through every card
val GlassBaseLow = Color(0x660B1120)      // Ultra-clear dark translucent pane
val GlassBaseMedium = Color(0x82131C32)   // Frosted elevated glass card
val GlassBaseHigh = Color(0x9C1A2644)     // Highlighted active luminous glass
val DockFrostTop = Color(0xA8121B30)      // Translucent frosted floating dock top
val DockFrostBottom = Color(0xC2070B16)   // Rich frosted floating dock bottom

val GlassRimBright = Color(0x99F4FFFF)    // Crisp refractive top-left specular bevel
val GlassRimSoft = Color(0x40FFFFFF)      // Clean glass edge highlight

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFE0E5F5)
val TextMuted = Color(0xFFA0A9C2)

val LiveRed = Color(0xFFFF3B30)
val BufferingAmber = Color(0xFFFF9F0A)
val SuccessGreen = Color(0xFF30D158)

data class NeonPalette(
    val primary: Color,
    val secondary: Color,
    val surfaceTint: Color
)
