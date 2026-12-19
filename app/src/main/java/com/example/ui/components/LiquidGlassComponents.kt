package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.StationCategory
import com.example.data.model.StationEntity
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveRed
import com.example.ui.theme.LocalAnimationPolicy
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalBottomDockClearancePx
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalLowDataMode
import com.example.ui.theme.LocalNeonPalette
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.abs

private val ButtonPressSpring = spring<Float>(
    dampingRatio = 0.72f,
    stiffness = Spring.StiffnessMediumLow
)

private val CardPressSpring = spring<Float>(
    dampingRatio = 0.78f,
    stiffness = Spring.StiffnessMedium
)

private val LitePressTween = tween<Float>(durationMillis = 80)

/**
 * Policy-aware, pure GPU press-scale feedback for buttons, chips, and icon controls.
 * - FULL: snappy spring scale-down and bounce back.
 * - LITE: crisp 80ms lightweight scale.
 * - OFF: zero animation overhead (ripple only).
 * Zero unclipped drawRect overlays (prevents square flash artifacts).
 */
fun Modifier.bouncePressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.93f
): Modifier = composed {
    val policy = LocalAnimationPolicy.current
    if (!policy.pressScaleEnabled) {
        this
    } else {
        val isPressed by interactionSource.collectIsPressedAsState()
        val target = if (isPressed) {
            if (policy.useSpringPhysics) pressedScale else maxOf(pressedScale, 0.96f)
        } else {
            1f
        }
        val spec = if (policy.useSpringPhysics) ButtonPressSpring else LitePressTween
        val scaleState = animateFloatAsState(
            targetValue = target,
            animationSpec = spec,
            label = "glassTapScale"
        )
        this.graphicsLayer {
            val s = scaleState.value
            scaleX = s
            scaleY = s
        }
    }
}

/**
 * Zero-allocation, dock-aware GPU-only Modifier.Node "Zipper" scroll animation for LazyColumn.
 * Measures item entry against `(viewportEndOffset - LocalBottomDockClearancePx)` so the
 * alternating left/right zipper reveal happens CLEARLY ABOVE the floating bottom dock
 * during BOTH upward and downward scrolling!
 */
fun Modifier.scrollItemFluidMotion(
    listState: LazyListState,
    itemIndex: Int,
    forceDirection: Int = 0
): Modifier = this then ZipperListMotionElement(listState, itemIndex, forceDirection)

private data class ZipperListMotionElement(
    val listState: LazyListState,
    val itemIndex: Int,
    val forceDirection: Int
) : ModifierNodeElement<ZipperListMotionNode>() {
    override fun create(): ZipperListMotionNode =
        ZipperListMotionNode(listState, itemIndex, forceDirection)

    override fun update(node: ZipperListMotionNode) {
        node.listState = listState
        node.itemIndex = itemIndex
        node.forceDirection = forceDirection
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "scrollItemFluidMotion"
        properties["itemIndex"] = itemIndex
        properties["forceDirection"] = forceDirection
    }
}

private class ZipperListMotionNode(
    var listState: LazyListState,
    var itemIndex: Int,
    var forceDirection: Int
) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val policy = currentValueOf(LocalAnimationPolicy)
        val dockInsetPx = currentValueOf(LocalBottomDockClearancePx)
        val placeable = measurable.measure(constraints)

        if (!policy.zipperEnabled) {
            return layout(placeable.width, placeable.height) {
                placeable.place(0, 0)
            }
        }

        val maxSlidePx = policy.zipperListSlideDp * density
        val useTilt = policy.zipperUseTilt
        val useScale = policy.zipperUseScale
        val startAlpha = policy.zipperStartAlpha
        val alphaSpan = 1f - startAlpha
        val state = listState
        val idx = itemIndex
        val forcedDir = forceDirection

        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val layoutInfo = state.layoutInfo
                val visible = layoutInfo.visibleItemsInfo
                var matchedOffset = 0
                var matchedSize = 0
                var found = false
                for (i in 0 until visible.size) {
                    val info = visible[i]
                    if (info.index == idx) {
                        matchedOffset = info.offset
                        matchedSize = info.size
                        found = true
                        break
                    }
                }
                if (!found) {
                    translationX = 0f
                    rotationZ = 0f
                    scaleX = 1f
                    scaleY = 1f
                    alpha = 1f
                    return@placeWithLayer
                }

                val vpStart = layoutInfo.viewportStartOffset.toFloat()
                val rawVpEnd = layoutInfo.viewportEndOffset.toFloat()
                // CRITICAL: exclude floating mini-player + capsule nav dock height!
                val visibleEnd = (rawVpEnd - dockInsetPx).coerceAtLeast(vpStart + 120f * density)
                val visibleHeight = (visibleEnd - vpStart).coerceAtLeast(1f)
                val itemTop = matchedOffset.toFloat()
                val itemBottom = itemTop + matchedSize.toFloat()

                val enterRange = (visibleHeight * 0.34f).coerceIn(130f * density, 250f * density)
                val exitRange = (visibleHeight * 0.18f).coerceIn(70f * density, 150f * density)
                val bottomEnter = ((visibleEnd - itemTop) / enterRange).coerceIn(0f, 1f)
                val topExit = ((itemBottom - vpStart) / exitRange).coerceIn(0f, 1f)
                val visibility = minOf(bottomEnter, topExit)
                if (visibility >= 0.999f) {
                    translationX = 0f
                    rotationZ = 0f
                    scaleX = 1f
                    scaleY = 1f
                    alpha = 1f
                    return@placeWithLayer
                }

                val inv = 1f - visibility
                val eased = 1f - inv * inv * inv // smooth cubic ease-out
                val progress = 1f - eased

                val dir = when {
                    forcedDir != 0 -> if (forcedDir < 0) -1f else 1f
                    else -> if (idx and 1 == 0) -1f else 1f
                }

                translationX = dir * progress * maxSlidePx
                rotationZ = if (useTilt) dir * progress * 1.25f else 0f
                val sc = if (useScale) 0.93f + 0.07f * eased else 1f
                scaleX = sc
                scaleY = sc
                alpha = startAlpha + alphaSpan * eased
            }
        }
    }
}

/**
 * Zero-allocation, dock-aware GPU-only Modifier.Node symmetric "Zipper" scroll animation
 * for LazyVerticalGrid radio cards (1x..5x) AND full-width sub-sections.
 * - Excludes floating bottom dock height so cards interlock visibly above the mini-player!
 * - Outer columns slide inward symmetrically from left/right; full-width items alternate.
 */
fun Modifier.gridItemFluidMotion(
    gridState: LazyGridState,
    itemIndex: Int,
    forceDirection: Int = 0
): Modifier = this then ZipperGridMotionElement(gridState, itemIndex, forceDirection)

private data class ZipperGridMotionElement(
    val gridState: LazyGridState,
    val itemIndex: Int,
    val forceDirection: Int
) : ModifierNodeElement<ZipperGridMotionNode>() {
    override fun create(): ZipperGridMotionNode =
        ZipperGridMotionNode(gridState, itemIndex, forceDirection)

    override fun update(node: ZipperGridMotionNode) {
        node.gridState = gridState
        node.itemIndex = itemIndex
        node.forceDirection = forceDirection
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "gridItemFluidMotion"
        properties["itemIndex"] = itemIndex
        properties["forceDirection"] = forceDirection
    }
}

private class ZipperGridMotionNode(
    var gridState: LazyGridState,
    var itemIndex: Int,
    var forceDirection: Int
) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val policy = currentValueOf(LocalAnimationPolicy)
        val dockInsetPx = currentValueOf(LocalBottomDockClearancePx)
        val placeable = measurable.measure(constraints)

        if (!policy.zipperEnabled) {
            return layout(placeable.width, placeable.height) {
                placeable.place(0, 0)
            }
        }

        val fullSlidePx = policy.zipperListSlideDp * density
        val tileSlidePx = policy.zipperGridSlideDp * density
        val useTilt = policy.zipperUseTilt
        val useScale = policy.zipperUseScale
        val startAlpha = policy.zipperStartAlpha
        val alphaSpan = 1f - startAlpha
        val state = gridState
        val idx = itemIndex
        val forcedDir = forceDirection

        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val layoutInfo = state.layoutInfo
                val visible = layoutInfo.visibleItemsInfo
                var itemTop = 0f
                var itemHeight = 0f
                var itemLeft = 0f
                var itemWidth = 0f
                var found = false
                for (i in 0 until visible.size) {
                    val info = visible[i]
                    if (info.index == idx) {
                        itemTop = info.offset.y.toFloat()
                        itemHeight = info.size.height.toFloat()
                        itemLeft = info.offset.x.toFloat()
                        itemWidth = info.size.width.toFloat()
                        found = true
                        break
                    }
                }
                if (!found) {
                    translationX = 0f
                    rotationZ = 0f
                    scaleX = 1f
                    scaleY = 1f
                    alpha = 1f
                    return@placeWithLayer
                }

                val vpStart = layoutInfo.viewportStartOffset.toFloat()
                val rawVpEnd = layoutInfo.viewportEndOffset.toFloat()
                // CRITICAL: measure strictly above the floating bottom dock!
                val visibleEnd = (rawVpEnd - dockInsetPx).coerceAtLeast(vpStart + 120f * density)
                val visibleHeight = (visibleEnd - vpStart).coerceAtLeast(1f)
                val vpWidth = layoutInfo.viewportSize.width.toFloat()
                    .coerceAtLeast(size.width)
                    .coerceAtLeast(1f)
                val itemBottom = itemTop + itemHeight

                val enterRange = (visibleHeight * 0.34f).coerceIn(130f * density, 250f * density)
                val exitRange = (visibleHeight * 0.18f).coerceIn(70f * density, 150f * density)
                val bottomEnter = ((visibleEnd - itemTop) / enterRange).coerceIn(0f, 1f)
                val topExit = ((itemBottom - vpStart) / exitRange).coerceIn(0f, 1f)
                val visibility = minOf(bottomEnter, topExit)
                if (visibility >= 0.999f) {
                    translationX = 0f
                    rotationZ = 0f
                    scaleX = 1f
                    scaleY = 1f
                    alpha = 1f
                    return@placeWithLayer
                }

                val inv = 1f - visibility
                val eased = 1f - inv * inv * inv
                val progress = 1f - eased
                val isFullWidth = itemWidth > vpWidth * 0.72f

                val dir = when {
                    forcedDir != 0 -> if (forcedDir < 0) -1f else 1f
                    isFullWidth -> if (idx and 1 == 0) -1f else 1f
                    else -> {
                        val centerNorm = (itemLeft + itemWidth * 0.5f) / vpWidth
                        when {
                            centerNorm < 0.45f -> -1f
                            centerNorm > 0.55f -> 1f
                            else -> if (idx and 1 == 0) -1f else 1f
                        }
                    }
                }

                val maxSlidePx = if (isFullWidth) fullSlidePx else tileSlidePx
                translationX = dir * progress * maxSlidePx
                rotationZ = if (useTilt) {
                    dir * progress * (if (isFullWidth) 1.1f else 1.8f)
                } else {
                    0f
                }
                val sc = if (useScale) 0.92f + 0.08f * eased else 1f
                scaleX = sc
                scaleY = sc
                alpha = startAlpha + alphaSpan * eased
            }
        }
    }
}

/**
 * Lightweight Apple-style Liquid Glass container optimized for stable 60 FPS on entry-level phones.
 * - Non-clickable cards allocate ZERO interaction/animation/layer objects.
 * - Clickable cards clip ripples cleanly to `shape` (no square corner flashes) and avoid forcing
 *   expensive offscreen rounded-rect saveLayer masks.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    isHighlighted: Boolean = false,
    isFrostedDock: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val policy = LocalAnimationPolicy.current

    val fillBrush = remember(glass, isFrostedDock, isHighlighted) {
        when {
            glass.isAmoled && isFrostedDock -> Brush.verticalGradient(
                colors = listOf(glass.dockTop, glass.dockBottom)
            )
            glass.isAmoled -> Brush.verticalGradient(
                colors = listOf(Color.Black, Color.Black)
            )
            isFrostedDock -> Brush.verticalGradient(
                colors = listOf(glass.dockTop, glass.dockBottom)
            )
            isHighlighted -> Brush.verticalGradient(
                colors = listOf(glass.cardHighlightTop, glass.cardHighlightBottom)
            )
            else -> Brush.verticalGradient(
                colors = listOf(glass.cardTop, glass.cardBottom)
            )
        }
    }

    val borderBrush = remember(glass, neon.primary, isHighlighted) {
        val top = when {
            glass.isAmoled && isHighlighted -> Color.White
            glass.isAmoled -> glass.rimBright
            isHighlighted -> neon.primary.copy(alpha = glass.accentBorderAlpha)
            else -> glass.rimBright
        }
        val bottom = when {
            glass.isAmoled && isHighlighted -> Color.White.copy(alpha = 0.85f)
            glass.isAmoled -> glass.rimSoft
            isHighlighted -> neon.primary.copy(alpha = 0.22f)
            else -> glass.rimSoft
        }
        Brush.verticalGradient(colors = listOf(top, bottom))
    }

    val borderWidth = if (glass.isAmoled) {
        if (isHighlighted || isFrostedDock) 1.15.dp else 0.9.dp
    } else {
        if (isHighlighted || isFrostedDock) 0.9.dp else glass.strokeWidthDp.dp
    }

    val baseModifier = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        val rippleColor = remember(glass.pressFlashColor) {
            glass.pressFlashColor.copy(alpha = 0.20f)
        }
        val rippleIndication = remember(rippleColor) {
            ripple(bounded = true, color = rippleColor)
        }
        val scaleMod = if (policy.pressScaleEnabled) {
            val isPressed by interactionSource.collectIsPressedAsState()
            val targetScale = if (isPressed) {
                if (policy.useSpringPhysics) 0.965f else 0.98f
            } else {
                1f
            }
            val pressScaleState = animateFloatAsState(
                targetValue = targetScale,
                animationSpec = if (policy.useSpringPhysics) CardPressSpring else LitePressTween,
                label = "glassPressScale"
            )
            Modifier.graphicsLayer {
                val s = pressScaleState.value
                scaleX = s
                scaleY = s
            }
        } else {
            Modifier
        }

        modifier
            .then(scaleMod)
            .clip(shape)
            .background(brush = fillBrush, shape = shape)
            .border(
                border = BorderStroke(width = borderWidth, brush = borderBrush),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = rippleIndication,
                onClick = onClick
            )
    } else {
        modifier
            .clip(shape)
            .background(brush = fillBrush, shape = shape)
            .border(
                border = BorderStroke(width = borderWidth, brush = borderBrush),
                shape = shape
            )
    }

    Box(modifier = baseModifier, content = content)
}

/**
 * Ultra-lightweight static background canvas matched to Light, Dark, or pure AMOLED Black.
 * Zero idle GPU animation or gradient overdraw for entry-level smoothness.
 */
@Composable
fun AmoledLiquidBackground(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glass.background),
        content = content
    )
}

private val stationAccentPalette = listOf(
    Color(0xFF64D2FF),
    Color(0xFFFFD60A),
    Color(0xFFBF5AF2),
    Color(0xFFFF453A),
    Color(0xFF32D74B),
    Color(0xFF0A84FF),
    Color(0xFFFF9F0A),
    Color(0xFF5AC8FA)
)

@Composable
fun StationArtwork(
    station: StationEntity?,
    size: Dp,
    isPlaying: Boolean = false,
    rotateWhenPlaying: Boolean = false,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val lowDataMode = LocalLowDataMode.current
    val fallbackRes = when (station?.category) {
        StationCategory.BUDDHIST -> R.drawable.img_buddhist_cover
        else -> R.drawable.img_sinhala_fm_cover
    }

    val shape = if (rotateWhenPlaying) CircleShape else RoundedCornerShape(12.dp)
    val tintColor = if (glass.isAmoled) {
        Color.White
    } else if (station != null) {
        stationAccentPalette[abs(station.id.hashCode()) % stationAccentPalette.size]
    } else {
        neon.primary
    }

    val context = LocalContext.current
    val rawArtUrl = station?.artworkUrl
    // When Data Saver is ON, block remote HTTP/HTTPS artwork fetches to save every byte!
    val allowedArtUrl = rawArtUrl?.takeIf { url ->
        !lowDataMode || (!url.startsWith("http://", true) && !url.startsWith("https://", true))
    }
    val painter = if (!allowedArtUrl.isNullOrBlank()) {
        rememberAsyncImagePainter(
            model = ImageRequest.Builder(context)
                .data(allowedArtUrl)
                .crossfade(140)
                .build()
        )
    } else {
        null
    }
    val hasLoadedRemoteImage = painter?.state is AsyncImagePainter.State.Success

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(if (glass.isAmoled) Color.Black else glass.cardTop)
            .border(
                width = if (isPlaying) 1.3.dp else 0.75.dp,
                color = if (isPlaying) neon.primary.copy(alpha = 0.90f) else glass.rimBright,
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = station?.nameSinhala ?: "DXCRADIO",
            contentScale = ContentScale.Crop,
            alpha = if (glass.isAmoled) 0.55f else 1f,
            modifier = Modifier.fillMaxSize()
        )

        if (!hasLoadedRemoteImage && station != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (glass.isAmoled) 0.56f else 0.36f)),
                contentAlignment = Alignment.Center
            ) {
                val initials = remember(station.nameSinhala) {
                    station.nameSinhala
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifBlank { "FM" }
                }

                if (size >= 38.dp) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.68f),
                        border = BorderStroke(0.8.dp, tintColor.copy(alpha = 0.80f))
                    ) {
                        Text(
                            text = initials,
                            color = Color.White,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = when {
                                size >= 70.dp -> 15.sp
                                size >= 46.dp -> 11.sp
                                else -> 9.5.sp
                            },
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        if (painter != null) {
            Image(
                painter = painter,
                contentDescription = station?.nameSinhala,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Isolated leaf visualizer that collects the spectrum StateFlow ONLY inside this Canvas scope.
 * Prevents 22Hz recomposition storms across parent screens/pagers/grids!
 */
@Composable
fun LiveNeonAudioVisualizer(
    barsFlow: StateFlow<List<Float>>,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val policy = LocalAnimationPolicy.current
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val activeColor = remember(neon.primary) { neon.primary.copy(alpha = 0.90f) }
    val idleColor = remember(glass.textMuted) { glass.textMuted.copy(alpha = 0.35f) }

    if (!policy.decorativeLoopsEnabled || !isPlaying) {
        Canvas(modifier = modifier) {
            val count = 16
            val spacing = size.width * 0.018f
            val barWidth = ((size.width - spacing * (count - 1)) / count).coerceAtLeast(3f)
            val centerY = size.height / 2f
            val color = if (isPlaying) activeColor else idleColor
            val radius = CornerRadius(barWidth, barWidth)
            val barHeight = (size.height * 0.16f).coerceAtLeast(5f)
            val y = centerY - barHeight / 2f
            for (i in 0 until count) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(i * (barWidth + spacing), y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = radius
                )
            }
        }
        return
    }

    val barsState = barsFlow.collectAsStateWithLifecycle()
    Canvas(modifier = modifier) {
        val bars = barsState.value
        val count = bars.size.coerceAtLeast(12)
        val spacing = size.width * 0.018f
        val barWidth = ((size.width - spacing * (count - 1)) / count).coerceAtLeast(3f)
        val centerY = size.height / 2f
        val radius = CornerRadius(barWidth, barWidth)

        for (i in 0 until count) {
            val rawLevel = bars.getOrElse(i) { 0.12f }.coerceIn(0.10f, 1.0f)
            val barHeight = (size.height * rawLevel).coerceAtLeast(5f)
            val x = i * (barWidth + spacing)
            val y = centerY - barHeight / 2f

            drawRoundRect(
                color = activeColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = radius
            )
        }
    }
}

@Composable
fun NeonAudioVisualizer(
    bars: List<Float>,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val activeColor = remember(neon.primary) { neon.primary.copy(alpha = 0.90f) }
    val idleColor = remember(glass.textMuted) { glass.textMuted.copy(alpha = 0.35f) }

    Canvas(modifier = modifier) {
        val count = bars.size.coerceAtLeast(12)
        val spacing = size.width * 0.018f
        val barWidth = ((size.width - spacing * (count - 1)) / count).coerceAtLeast(3f)
        val centerY = size.height / 2f
        val color = if (isPlaying) activeColor else idleColor
        val radius = CornerRadius(barWidth, barWidth)

        for (i in 0 until count) {
            val rawLevel = if (isPlaying) {
                bars.getOrElse(i) { 0.12f }.coerceIn(0.10f, 1.0f)
            } else {
                0.14f
            }

            val barHeight = (size.height * rawLevel).coerceAtLeast(5f)
            val x = i * (barWidth + spacing)
            val y = centerY - barHeight / 2f

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = radius
            )
        }
    }
}

/**
 * Isolated leaf pulsing halo reading spectrum flow directly inside Canvas draw scope.
 * Stops collecting spectrum flow when AnimationLimitMode is OFF.
 */
@Composable
fun LivePulsingHaloRing(
    barsFlow: StateFlow<List<Float>>,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val policy = LocalAnimationPolicy.current
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current

    if (!policy.decorativeLoopsEnabled || !isPlaying) {
        Canvas(modifier = modifier) {
            val radius = size.minDimension / 2f
            drawCircle(
                color = if (isPlaying) neon.primary.copy(alpha = 0.35f) else glass.rimSoft,
                radius = radius * 0.80f,
                style = Stroke(width = if (isPlaying) 1.4.dp.toPx() else 0.85.dp.toPx())
            )
        }
        return
    }

    val barsState = barsFlow.collectAsStateWithLifecycle()
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val b = barsState.value
        var sum = 0f
        val n = minOf(8, b.size)
        for (i in 0 until n) sum += b[i]
        val energy = (if (n > 0) sum / n else 0.1f).coerceIn(0.08f, 1f)
        drawCircle(
            color = neon.primary.copy(alpha = 0.28f + 0.35f * energy),
            radius = radius * (0.80f + 0.06f * energy),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }
}

@Composable
fun LiveBadgePill(
    isLive: Boolean,
    isBuffering: Boolean,
    isRecording: Boolean,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val strings = LocalAppStrings.current

    val label = when {
        isRecording -> strings.statusRecLive
        isBuffering -> strings.statusConnecting
        isLive -> strings.statusOnAir
        else -> strings.statusReady
    }

    val dotColor = when {
        glass.isAmoled && (isRecording || isLive) -> Color.White
        isRecording || isLive -> LiveRed
        isBuffering -> neon.secondary
        else -> glass.textSecondary
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = glass.chipContainer,
        border = BorderStroke(if (glass.isAmoled) 0.9.dp else 0.65.dp, glass.rimSoft)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = glass.textPrimary,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun LiquidGlassSectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = glass.textPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    color = glass.textSecondary,
                    fontSize = 11.5.sp
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun PulsingHaloRing(
    audioEnergy: Float,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val energy = if (isPlaying) audioEnergy.coerceIn(0.08f, 1f) else 0f
        drawCircle(
            color = if (isPlaying) neon.primary.copy(alpha = 0.28f + 0.35f * energy) else glass.rimSoft,
            radius = radius * (0.80f + 0.06f * energy),
            style = Stroke(width = if (isPlaying) 1.6.dp.toPx() else 0.85.dp.toPx())
        )
    }
}
