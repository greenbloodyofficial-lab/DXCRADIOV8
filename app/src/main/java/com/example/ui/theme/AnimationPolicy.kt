package com.example.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AnimationLimitMode

/**
 * Centralized, immutable motion policy derived from the user's Settings selection
 * and Android's global ANIMATOR_DURATION_SCALE accessibility setting.
 */
@Immutable
data class AnimationPolicy(
    val userMode: AnimationLimitMode,
    val effectiveMode: AnimationLimitMode,
    val systemReducedMotion: Boolean
) {
    val zipperEnabled: Boolean
        get() = effectiveMode != AnimationLimitMode.OFF

    val zipperUseTilt: Boolean
        get() = effectiveMode == AnimationLimitMode.FULL

    val zipperUseScale: Boolean
        get() = effectiveMode == AnimationLimitMode.FULL

    val zipperListSlideDp: Float
        get() = when (effectiveMode) {
            AnimationLimitMode.FULL -> 34f
            AnimationLimitMode.LITE -> 18f
            AnimationLimitMode.OFF -> 0f
        }

    val zipperGridSlideDp: Float
        get() = when (effectiveMode) {
            AnimationLimitMode.FULL -> 26f
            AnimationLimitMode.LITE -> 14f
            AnimationLimitMode.OFF -> 0f
        }

    val zipperStartAlpha: Float
        get() = when (effectiveMode) {
            AnimationLimitMode.FULL -> 0.50f
            AnimationLimitMode.LITE -> 0.72f
            AnimationLimitMode.OFF -> 1f
        }

    val pressScaleEnabled: Boolean
        get() = effectiveMode != AnimationLimitMode.OFF

    val useSpringPhysics: Boolean
        get() = effectiveMode == AnimationLimitMode.FULL

    val decorativeLoopsEnabled: Boolean
        get() = effectiveMode != AnimationLimitMode.OFF

    val pillStretchEnabled: Boolean
        get() = effectiveMode == AnimationLimitMode.FULL

    val beyondViewportPages: Int
        get() = if (effectiveMode == AnimationLimitMode.FULL) 1 else 0

    val useAnimatedTransitions: Boolean
        get() = effectiveMode != AnimationLimitMode.OFF

    companion object {
        val Full = AnimationPolicy(
            userMode = AnimationLimitMode.FULL,
            effectiveMode = AnimationLimitMode.FULL,
            systemReducedMotion = false
        )

        fun resolve(
            userMode: AnimationLimitMode,
            systemReducedMotion: Boolean
        ): AnimationPolicy {
            val effective = when {
                systemReducedMotion -> AnimationLimitMode.OFF
                else -> userMode
            }
            return AnimationPolicy(
                userMode = userMode,
                effectiveMode = effective,
                systemReducedMotion = systemReducedMotion
            )
        }
    }
}

val LocalAnimationPolicy = staticCompositionLocalOf { AnimationPolicy.Full }

/**
 * Unobstructed bottom clearance (in pixels) occupied by the floating mini-player
 * and bottom capsule navigation bar. Zipper scroll animations measure entry against
 * `(viewportEndOffset - dockClearancePx)` so motion occurs visibly above the dock.
 */
val LocalBottomDockClearancePx = staticCompositionLocalOf { 0f }

fun isSystemReducedMotion(context: Context): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale <= 0.01f
    } catch (_: Throwable) {
        false
    }
}
