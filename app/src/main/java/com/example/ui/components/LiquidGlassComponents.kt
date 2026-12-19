package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.StationCategory
import com.example.data.model.StationEntity
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.DockFrostBottom
import com.example.ui.theme.DockFrostTop
import com.example.ui.theme.GlassBaseHigh
import com.example.ui.theme.GlassBaseLow
import com.example.ui.theme.GlassBaseMedium
import com.example.ui.theme.GlassRimBright
import com.example.ui.theme.GlassRimSoft
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveRed
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalLowDataMode
import com.example.ui.theme.LocalNeonPalette
import kotlin.math.abs

/**
 * Tactile iOS glass press feedback: crisp spring scale + brief specular flash ONLY on touch.
 * Zero idle CPU/GPU cost — silky smooth even on entry-level devices.
 */
fun Modifier.bouncePressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.93f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassTapScale"
    )
    val pressAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.16f else 0f,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "glassTapSheen"
    )
    val glass = LocalGlassColors.current
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            if (pressAlpha > 0.005f) {
                drawRect(color = glass.pressFlashColor.copy(alpha = pressAlpha))
            }
        }
}

/**
 * Smooth, ultra-lightweight subtle "Zipper" scroll animation for LazyColumn rows.
 * Even/odd items gently interlock horizontally from left/right as they enter/exit viewport edges.
 */
fun Modifier.scrollItemFluidMotion(
    listState: LazyListState,
    itemIndex: Int
): Modifier = composed {
    val motion by remember(listState, itemIndex) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == itemIndex }
                ?: return@derivedStateOf Triple(1f, 1f, 0f)
            val vpStart = layoutInfo.viewportStartOffset.toFloat()
            val vpEnd = layoutInfo.viewportEndOffset.toFloat()
            val vpHeight = (vpEnd - vpStart).coerceAtLeast(1f)
            val itemTop = itemInfo.offset.toFloat()
            val itemBottom = itemTop + itemInfo.size.toFloat()

            val bottomEnter = ((vpEnd - itemTop) / (vpHeight * 0.22f)).coerceIn(0f, 1f)
            val topExit = ((itemBottom - vpStart) / (vpHeight * 0.14f)).coerceIn(0f, 1f)
            val visibility = minOf(bottomEnter, topExit)
            val eased = 1f - (1f - visibility) * (1f - visibility)
            val scale = 0.96f + 0.04f * eased
            val alpha = 0.72f + 0.28f * eased
            val dir = if (itemIndex % 2 == 0) -1f else 1f
            val tx = dir * (1f - eased) * 18f
            Triple(scale, alpha, tx)
        }
    }
    this.graphicsLayer {
        scaleX = motion.first
        scaleY = motion.first
        alpha = motion.second
        translationX = motion.third
    }
}

/**
 * Smooth, ultra-lightweight subtle "Zipper" scroll animation for LazyVerticalGrid items.
 * Interlocks gently horizontally as cards glide in and out of the viewport.
 */
fun Modifier.gridItemFluidMotion(
    gridState: LazyGridState,
    itemIndex: Int
): Modifier = composed {
    val motion by remember(gridState, itemIndex) {
        derivedStateOf {
            val layoutInfo = gridState.layoutInfo
            val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == itemIndex }
                ?: return@derivedStateOf Triple(1f, 1f, 0f)
            val vpStart = layoutInfo.viewportStartOffset.toFloat()
            val vpEnd = layoutInfo.viewportEndOffset.toFloat()
            val vpHeight = (vpEnd - vpStart).coerceAtLeast(1f)
            val itemTop = itemInfo.offset.y.toFloat()
            val itemBottom = itemTop + itemInfo.size.height.toFloat()

            val bottomEnter = ((vpEnd - itemTop) / (vpHeight * 0.20f)).coerceIn(0f, 1f)
            val topExit = ((itemBottom - vpStart) / (vpHeight * 0.12f)).coerceIn(0f, 1f)
            val visibility = minOf(bottomEnter, topExit)
            val eased = 1f - (1f - visibility) * (1f - visibility)
            val scale = 0.95f + 0.05f * eased
            val alpha = 0.74f + 0.26f * eased
            val dir = if (itemIndex % 2 == 0) -1f else 1f
            val tx = dir * (1f - eased) * 14f
            Triple(scale, alpha, tx)
        }
    }
    this.graphicsLayer {
        scaleX = motion.first
        scaleY = motion.first
        alpha = motion.second
        translationX = motion.third
    }
}

/**
 * Clean Stock Apple-style Liquid Glass Container (lightweight, zero idle animations).
 * - Crisp neutral frosted translucent fill over pure AMOLED black
 * - Hairline top-to-bottom specular border rim
 * - Tactile spring press scale + subtle highlight flash on touch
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
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassPressScale"
    )

    val pressFlash by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.12f else 0f,
        animationSpec = tween(110, easing = FastOutSlowInEasing),
        label = "glassPressFlash"
    )

    val borderTop by animateColorAsState(
        targetValue = when {
            glass.isAmoled && isPressed && onClick != null -> Color.White
            glass.isAmoled && isHighlighted -> Color.White
            glass.isAmoled -> glass.rimBright
            isPressed && onClick != null -> glass.pressFlashColor.copy(alpha = 0.55f)
            isHighlighted -> neon.primary.copy(alpha = glass.accentBorderAlpha)
            isFrostedDock -> glass.rimBright
            else -> glass.rimBright
        },
        animationSpec = tween(180),
        label = "glassBorderColor"
    )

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

    val borderBottom = when {
        glass.isAmoled && isHighlighted -> Color.White.copy(alpha = 0.85f)
        glass.isAmoled -> glass.rimSoft
        isHighlighted -> neon.primary.copy(alpha = 0.22f)
        else -> glass.rimSoft
    }

    val borderBrush = Brush.verticalGradient(colors = listOf(borderTop, borderBottom))
    val borderWidth = if (glass.isAmoled) {
        if (isHighlighted || isFrostedDock) 1.15.dp else 0.9.dp
    } else {
        if (isHighlighted || isFrostedDock) 0.9.dp else glass.strokeWidthDp.dp
    }

    val baseModifier = modifier
        .graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        }
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        .drawWithContent {
            drawContent()
            if (pressFlash > 0.005f) {
                drawRect(color = glass.pressFlashColor.copy(alpha = pressFlash))
            }
        }
        .border(
            border = BorderStroke(width = borderWidth, brush = borderBrush),
            shape = shape
        )
        .let { m ->
            if (onClick != null) {
                m.clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(
                        color = glass.pressFlashColor.copy(alpha = 0.26f)
                    ),
                    onClick = onClick
                )
            } else m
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
                .crossfade(160)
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
                val initials = station.nameSinhala
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "FM" }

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
 * Clean minimal audio spectrum bar graph — only reacts to real PCM audio when playing.
 * Zero idle infinite animation overhead when paused!
 */
@Composable
fun NeonAudioVisualizer(
    bars: List<Float>,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current

    Canvas(modifier = modifier) {
        val count = bars.size.coerceAtLeast(12)
        val spacing = size.width * 0.018f
        val barWidth = ((size.width - spacing * (count - 1)) / count).coerceAtLeast(3f)
        val centerY = size.height / 2f

        for (i in 0 until count) {
            val rawLevel = if (isPlaying) {
                bars.getOrElse(i) { 0.12f }.coerceIn(0.10f, 1.0f)
            } else {
                0.14f
            }

            val barHeight = (size.height * rawLevel).coerceAtLeast(5f)
            val x = i * (barWidth + spacing)
            val y = centerY - barHeight / 2f
            val color = if (isPlaying) {
                neon.primary.copy(alpha = 0.90f)
            } else {
                glass.textMuted.copy(alpha = 0.35f)
            }

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth, barWidth)
            )
        }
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
