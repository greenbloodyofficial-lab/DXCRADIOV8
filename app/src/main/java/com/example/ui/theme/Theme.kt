package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.AppLanguage
import com.example.data.model.NeonThemePreset

val LocalNeonPalette = staticCompositionLocalOf {
    NeonPalette(
        primary = Color(NeonThemePreset.CYAN_PURPLE.primaryHex),
        secondary = Color(NeonThemePreset.CYAN_PURPLE.secondaryHex),
        surfaceTint = Color(NeonThemePreset.CYAN_PURPLE.surfaceTintHex)
    )
}

@Composable
fun HelaWaveTheme(
    preset: NeonThemePreset = NeonThemePreset.CYAN_PURPLE,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val primary by animateColorAsState(
        targetValue = Color(preset.primaryHex),
        animationSpec = tween(260),
        label = "accentPrimary"
    )
    val secondary by animateColorAsState(
        targetValue = Color(preset.secondaryHex),
        animationSpec = tween(260),
        label = "accentSecondary"
    )
    val surfaceTint by animateColorAsState(
        targetValue = Color(preset.surfaceTintHex),
        animationSpec = tween(260),
        label = "accentSurfaceTint"
    )

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = AmoledBlack,
        primaryContainer = GlassBaseHigh,
        onPrimaryContainer = TextPrimary,
        secondary = secondary,
        onSecondary = AmoledBlack,
        secondaryContainer = GlassBaseMedium,
        onSecondaryContainer = TextPrimary,
        tertiary = LiveRed,
        background = AmoledBlack,
        onBackground = TextPrimary,
        surface = DeepVoid,
        onSurface = TextPrimary,
        surfaceVariant = Color(0xFF141418),
        onSurfaceVariant = TextSecondary,
        outline = GlassRimBright,
        outlineVariant = GlassRimSoft,
        error = LiveRed,
        onError = TextPrimary
    )

    val neonPalette = NeonPalette(
        primary = primary,
        secondary = secondary,
        surfaceTint = surfaceTint
    )

    val appStrings = stringsFor(language)

    CompositionLocalProvider(
        LocalNeonPalette provides neonPalette,
        LocalAppStrings provides appStrings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
