package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.NeonThemePreset

val LocalNeonPalette = staticCompositionLocalOf {
    NeonPalette(
        primary = Color(NeonThemePreset.CYAN_PURPLE.primaryHex),
        secondary = Color(NeonThemePreset.CYAN_PURPLE.secondaryHex),
        surfaceTint = Color(NeonThemePreset.CYAN_PURPLE.surfaceTintHex)
    )
}

val LocalGlassColors = staticCompositionLocalOf { DarkGlassColors }
val LocalAppThemeMode = staticCompositionLocalOf { AppThemeMode.SYSTEM }
val LocalLowDataMode = staticCompositionLocalOf { false }

/**
 * Light-mode-safe darker accent tint so text/icons stay crisp on white backgrounds.
 */
private fun lightSafeAccent(hex: Long): Color = when (hex) {
    0xFF00F5FFL -> Color(0xFF007AFF) // Clean iOS Blue instead of pale cyan on white
    0xFFBF5AF2L -> Color(0xFF7B2CBF)
    0xFFFFD60AL -> Color(0xFFC07F00) // Warm Saffron Gold on white
    0xFFFF9F0AL -> Color(0xFFD96A00)
    0xFFFF2D55L -> Color(0xFFD61A44)
    0xFF0A84FFL -> Color(0xFF0062CC)
    0xFF30D158L -> Color(0xFF1A8F3C)
    0xFF64D2FFL -> Color(0xFF0A7EC2)
    else -> Color(hex)
}

@Composable
fun HelaWaveTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    preset: NeonThemePreset = NeonThemePreset.CYAN_PURPLE,
    language: AppLanguage = AppLanguage.ENGLISH,
    lowDataMode: Boolean = false,
    animationPolicy: AnimationPolicy = AnimationPolicy.Full,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveMode = when (themeMode) {
        AppThemeMode.SYSTEM -> if (systemDark) AppThemeMode.DARK else AppThemeMode.LIGHT
        else -> themeMode
    }

    val glassColors = when (effectiveMode) {
        AppThemeMode.LIGHT -> LightGlassColors
        AppThemeMode.AMOLED -> AmoledOutlineGlassColors
        else -> DarkGlassColors
    }

    // In Full AMOLED mode, keep color minimal (crisp monochrome white/silver) for true night focus.
    // In Light mode, use high-contrast readable tints of the chosen sub-theme.
    val targetPrimary = when (effectiveMode) {
        AppThemeMode.AMOLED -> Color(0xFFFFFFFF)
        AppThemeMode.LIGHT -> lightSafeAccent(preset.primaryHex)
        else -> Color(preset.primaryHex)
    }
    val targetSecondary = when (effectiveMode) {
        AppThemeMode.AMOLED -> Color(0xFFC2C2C8)
        AppThemeMode.LIGHT -> lightSafeAccent(preset.secondaryHex)
        else -> Color(preset.secondaryHex)
    }
    val targetTint = when (effectiveMode) {
        AppThemeMode.AMOLED -> AmoledBlack
        AppThemeMode.LIGHT -> Color(0xFFE8ECF4)
        else -> Color(preset.surfaceTintHex)
    }

    val primary: Color
    val secondary: Color
    val surfaceTint: Color
    if (animationPolicy.useAnimatedTransitions) {
        val animDuration = if (animationPolicy.useSpringPhysics) 220 else 110
        val p by animateColorAsState(targetValue = targetPrimary, animationSpec = tween(animDuration), label = "accentPrimary")
        val s by animateColorAsState(targetValue = targetSecondary, animationSpec = tween(animDuration), label = "accentSecondary")
        val t by animateColorAsState(targetValue = targetTint, animationSpec = tween(animDuration), label = "accentSurfaceTint")
        primary = p
        secondary = s
        surfaceTint = t
    } else {
        primary = targetPrimary
        secondary = targetSecondary
        surfaceTint = targetTint
    }

    val colorScheme = if (effectiveMode == AppThemeMode.LIGHT) {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = glassColors.cardHighlightTop,
            onPrimaryContainer = glassColors.textPrimary,
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = glassColors.cardTop,
            onSecondaryContainer = glassColors.textPrimary,
            tertiary = LiveRed,
            background = glassColors.background,
            onBackground = glassColors.textPrimary,
            surface = glassColors.dialogSurface,
            onSurface = glassColors.textPrimary,
            surfaceVariant = Color(0xFFE9ECF2),
            onSurfaceVariant = glassColors.textSecondary,
            outline = glassColors.rimBright,
            outlineVariant = glassColors.rimSoft,
            error = LiveRed,
            onError = Color.White
        )
    } else {
        darkColorScheme(
            primary = primary,
            onPrimary = AmoledBlack,
            primaryContainer = glassColors.cardHighlightTop,
            onPrimaryContainer = glassColors.textPrimary,
            secondary = secondary,
            onSecondary = AmoledBlack,
            secondaryContainer = glassColors.cardTop,
            onSecondaryContainer = glassColors.textPrimary,
            tertiary = if (effectiveMode == AppThemeMode.AMOLED) Color(0xFFE5E5EA) else LiveRed,
            background = glassColors.background,
            onBackground = glassColors.textPrimary,
            surface = glassColors.dialogSurface,
            onSurface = glassColors.textPrimary,
            surfaceVariant = if (effectiveMode == AppThemeMode.AMOLED) Color(0xFF0A0A0C) else Color(0xFF171922),
            onSurfaceVariant = glassColors.textSecondary,
            outline = glassColors.rimBright,
            outlineVariant = glassColors.rimSoft,
            error = LiveRed,
            onError = Color.White
        )
    }

    val neonPalette = NeonPalette(
        primary = primary,
        secondary = secondary,
        surfaceTint = surfaceTint
    )

    val appStrings = stringsFor(language)

    CompositionLocalProvider(
        LocalNeonPalette provides neonPalette,
        LocalGlassColors provides glassColors,
        LocalAppThemeMode provides effectiveMode,
        LocalAppStrings provides appStrings,
        LocalLowDataMode provides lowDataMode,
        LocalAnimationPolicy provides animationPolicy
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
