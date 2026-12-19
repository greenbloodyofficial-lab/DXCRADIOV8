package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.draw.drawBehind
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
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ultra-fluid iOS 26 spring physics press-bounce + glossy sheen flare on interactive controls.
 */
fun Modifier.bouncePressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.90f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "liquidBtnBounceScale"
    )
    val flareAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.28f else 0f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "liquidBtnFlare"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            if (flareAlpha > 0.005f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = flareAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.35f),
                        radius = size.maxDimension * 0.85f
                    )
                )
            }
        }
}

/**
 * GPU-accelerated liquid depth & scale animation as LazyColumn items scroll through the viewport.
 */
fun Modifier.scrollItemFluidMotion(
    listState: LazyListState,
    itemIndex: Int
): Modifier = composed {
    val transformState by remember(listState, itemIndex) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == itemIndex }
                ?: return@derivedStateOf 1f to 1f
            val vpStart = layoutInfo.viewportStartOffset.toFloat()
            val vpEnd = layoutInfo.viewportEndOffset.toFloat()
            val vpHeight = (vpEnd - vpStart).coerceAtLeast(1f)
            val itemTop = itemInfo.offset.toFloat()
            val itemBottom = itemTop + itemInfo.size.toFloat()

            val bottomReveal = ((vpEnd - itemTop) / (vpHeight * 0.24f)).coerceIn(0f, 1f)
            val topReveal = ((itemBottom - vpStart) / (vpHeight * 0.16f)).coerceIn(0f, 1f)
            val visibility = minOf(bottomReveal, topReveal)
            val scale = 0.92f + 0.08f * visibility
            val alpha = 0.62f + 0.38f * visibility
            scale to alpha
        }
    }
    this.graphicsLayer {
        scaleX = transformState.first
        scaleY = transformState.first
        alpha = transformState.second
    }
}

/**
 * GPU-accelerated liquid depth & scale animation as LazyVerticalGrid items scroll through the viewport.
 */
fun Modifier.gridItemFluidMotion(
    gridState: LazyGridState,
    itemIndex: Int
): Modifier = composed {
    val transformState by remember(gridState, itemIndex) {
        derivedStateOf {
            val layoutInfo = gridState.layoutInfo
            val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == itemIndex }
                ?: return@derivedStateOf 1f to 1f
            val vpStart = layoutInfo.viewportStartOffset.toFloat()
            val vpEnd = layoutInfo.viewportEndOffset.toFloat()
            val vpHeight = (vpEnd - vpStart).coerceAtLeast(1f)
            val itemTop = itemInfo.offset.y.toFloat()
            val itemBottom = itemTop + itemInfo.size.height.toFloat()

            val bottomReveal = ((vpEnd - itemTop) / (vpHeight * 0.22f)).coerceIn(0f, 1f)
            val topReveal = ((itemBottom - vpStart) / (vpHeight * 0.14f)).coerceIn(0f, 1f)
            val visibility = minOf(bottomReveal, topReveal)
            val scale = 0.90f + 0.10f * visibility
            val alpha = 0.58f + 0.42f * visibility
            scale to alpha
        }
    }
    this.graphicsLayer {
        scaleX = transformState.first
        scaleY = transformState.first
        alpha = transformState.second
    }
}

/**
 * True iOS 26 Translucent Liquid Glass Container:
 * - Translucent frosted tint letting the moving neon aurora visibly glow through
 * - Crisp top specular light band + diagonal refractive bevel rim
 * - Travelling subtle glass shimmer sweep on highlighted & dock elements
 * - Elastic spring press-scale + glossy radial flare flash on tap
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    isHighlighted: Boolean = false,
    isFrostedDock: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val neon = LocalNeonPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.945f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glassPressScale"
    )

    val pressSheenBoost by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.24f else 0f,
        animationSpec = tween(140, easing = FastOutSlowInEasing),
        label = "glassPressSheen"
    )

    val borderAlpha by animateColorAsState(
        targetValue = if (isHighlighted || (isPressed && onClick != null)) {
            neon.primary.copy(alpha = 0.96f)
        } else {
            GlassRimBright
        },
        animationSpec = tween(240),
        label = "glassBorderAnim"
    )

    // Subtle travelling shimmer only on highlighted/dock glass panes to keep 60/120fps silky smooth
    val shimmerProgress = if (isHighlighted || isFrostedDock) {
        val shimmerTransition = rememberInfiniteTransition(label = "glassShimmer")
        val value by shimmerTransition.animateFloat(
            initialValue = -0.6f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "glassShimmerOffset"
        )
        value
    } else {
        -1f
    }

    val fillBrush = when {
        isFrostedDock -> Brush.verticalGradient(
            colors = listOf(
                DockFrostTop,
                DockFrostBottom
            )
        )
        isHighlighted -> Brush.linearGradient(
            colors = listOf(
                neon.primary.copy(alpha = 0.28f),
                GlassBaseHigh,
                neon.secondary.copy(alpha = 0.24f)
            ),
            start = Offset.Zero,
            end = Offset(620f, 620f)
        )
        else -> Brush.linearGradient(
            colors = listOf(
                GlassBaseMedium,
                GlassBaseLow,
                neon.surfaceTint.copy(alpha = 0.42f)
            ),
            start = Offset.Zero,
            end = Offset(520f, 520f)
        )
    }

    val borderBrush = if (isHighlighted || isFrostedDock) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.85f),
                borderAlpha,
                neon.secondary.copy(alpha = 0.72f),
                Color.White.copy(alpha = 0.35f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.62f),
                GlassRimBright,
                GlassRimSoft,
                neon.primary.copy(alpha = 0.40f)
            )
        )
    }

    val baseModifier = modifier
        .graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        }
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        // Top-left crisp specular glass shine + soft bottom neon bounce
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = (if (isFrostedDock) 0.22f else 0.17f) + pressSheenBoost),
                    Color.White.copy(alpha = 0.04f),
                    Color.Transparent,
                    neon.primary.copy(alpha = if (isHighlighted) 0.14f else 0.06f)
                )
            ),
            shape = shape
        )
        .drawWithContent {
            drawContent()
            // Animated diagonal glossy shimmer ribbon on highlighted / dock glass
            if (shimmerProgress > -0.55f && shimmerProgress < 1.55f) {
                val bandX = size.width * shimmerProgress
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isHighlighted) 0.14f else 0.09f),
                            Color.Transparent
                        ),
                        start = Offset(bandX - size.width * 0.28f, 0f),
                        end = Offset(bandX + size.width * 0.28f, size.height)
                    )
                )
            }
            // Touch-triggered radial glossy light flare
            if (pressSheenBoost > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = pressSheenBoost),
                            neon.primary.copy(alpha = pressSheenBoost * 0.35f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.25f),
                        radius = size.maxDimension * 0.72f
                    )
                )
            }
        }
        .border(
            border = BorderStroke(
                width = if (isHighlighted || isFrostedDock) 1.4.dp else 1.05.dp,
                brush = borderBrush
            ),
            shape = shape
        )
        .let { m ->
            if (onClick != null) {
                m.clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(
                        color = Color.White.copy(alpha = 0.45f)
                    ),
                    onClick = onClick
                )
            } else m
        }

    Box(modifier = baseModifier, content = content)
}

/**
 * Rich Moving Neon Aurora Backdrop:
 * Three large luminous drifting orbs + subtle caustic light ribbon so translucent
 * Liquid Glass cards clearly refract shifting color right behind the interface.
 */
@Composable
fun AmoledLiquidBackground(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val neon = LocalNeonPalette.current
    val infinite = rememberInfiniteTransition(label = "liquidAurora")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auroraDrift"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraPulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .drawBehind {
                val boost = if (isPlaying) 1.25f else 1.0f

                // Orb 1: Primary neon aura drifting top-left -> center-top
                val orb1Center = Offset(
                    x = size.width * (0.24f + 0.22f * sin(drift)),
                    y = size.height * (0.14f + 0.10f * cos(drift * 0.9f))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            neon.primary.copy(alpha = (0.42f * boost).coerceAtMost(0.56f)),
                            neon.primary.copy(alpha = 0.14f * boost),
                            Color.Transparent
                        ),
                        center = orb1Center,
                        radius = size.width * 0.78f * pulse
                    ),
                    radius = size.width * 0.78f * pulse,
                    center = orb1Center
                )

                // Orb 2: Secondary electric aurora drifting right-mid
                val orb2Center = Offset(
                    x = size.width * (0.78f + 0.18f * cos(drift * 0.85f)),
                    y = size.height * (0.42f + 0.16f * sin(drift * 1.1f))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            neon.secondary.copy(alpha = (0.36f * boost).coerceAtMost(0.50f)),
                            neon.secondary.copy(alpha = 0.12f * boost),
                            Color.Transparent
                        ),
                        center = orb2Center,
                        radius = size.width * 0.76f * pulse
                    ),
                    radius = size.width * 0.76f * pulse,
                    center = orb2Center
                )

                // Orb 3: Blended lower-left luminous caustic behind mini-player & bottom glass dock
                val orb3Center = Offset(
                    x = size.width * (0.30f + 0.28f * cos(drift + 1.8f)),
                    y = size.height * (0.86f + 0.06f * sin(drift * 1.2f))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            neon.primary.copy(alpha = (0.30f * boost).coerceAtMost(0.42f)),
                            neon.secondary.copy(alpha = 0.18f * boost),
                            Color.Transparent
                        ),
                        center = orb3Center,
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = orb3Center
                )

                // Subtle diagonal caustic light ribbon across the glass field
                val ribbonStart = Offset(
                    x = size.width * (-0.1f + 0.35f * sin(drift * 0.6f)),
                    y = size.height * 0.25f
                )
                val ribbonEnd = Offset(
                    x = size.width * (1.1f - 0.35f * cos(drift * 0.6f)),
                    y = size.height * 0.75f
                )
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.045f * boost),
                            neon.primary.copy(alpha = 0.065f * boost),
                            Color.Transparent
                        ),
                        start = ribbonStart,
                        end = ribbonEnd
                    )
                )
            },
        content = content
    )
}

private val stationAccentPalette = listOf(
    Color(0xFF00F5FF),
    Color(0xFFFFD60A),
    Color(0xFFBF5AF2),
    Color(0xFFFF2D55),
    Color(0xFF30D158),
    Color(0xFF0A84FF),
    Color(0xFFFF9F0A),
    Color(0xFF64D2FF)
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
    val fallbackRes = when (station?.category) {
        StationCategory.BUDDHIST -> R.drawable.img_buddhist_cover
        else -> R.drawable.img_sinhala_fm_cover
    }

    val infinite = rememberInfiniteTransition(label = "discSpin")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "discAngle"
    )

    val shape = if (rotateWhenPlaying) CircleShape else RoundedCornerShape(14.dp)
    val tintColor = if (station != null) {
        stationAccentPalette[abs(station.id.hashCode()) % stationAccentPalette.size]
    } else {
        neon.primary
    }

    val context = LocalContext.current
    val artUrl = station?.artworkUrl
    val painter = if (!artUrl.isNullOrBlank()) {
        rememberAsyncImagePainter(
            model = ImageRequest.Builder(context)
                .data(artUrl)
                .crossfade(true)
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
            .background(AmoledBlack)
            .border(
                width = if (isPlaying) 1.9.dp else 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(
                        if (isPlaying) neon.primary else tintColor.copy(alpha = 0.85f),
                        if (isPlaying) neon.secondary else Color.White.copy(alpha = 0.40f)
                    )
                ),
                shape = shape
            )
            .graphicsLayer {
                if (rotateWhenPlaying && isPlaying) {
                    rotationZ = angle
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = station?.nameSinhala ?: "DXCRADIO Artwork",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (!hasLoadedRemoteImage && station != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                tintColor.copy(alpha = 0.34f),
                                Color.Black.copy(alpha = 0.44f)
                            )
                        )
                    ),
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
                        color = Color.Black.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, tintColor.copy(alpha = 0.85f))
                    ) {
                        Text(
                            text = initials,
                            color = TextPrimary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = when {
                                size >= 70.dp -> 16.sp
                                size >= 46.dp -> 12.sp
                                else -> 10.sp
                            },
                            fontWeight = FontWeight.Bold,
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

@Composable
fun NeonAudioVisualizer(
    bars: List<Float>,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val infinite = rememberInfiniteTransition(label = "idleWave")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "idlePhase"
    )

    Canvas(modifier = modifier) {
        val count = bars.size.coerceAtLeast(12)
        val spacing = size.width * 0.016f
        val barWidth = ((size.width - spacing * (count - 1)) / count).coerceAtLeast(3f)
        val centerY = size.height / 2f

        for (i in 0 until count) {
            val rawLevel = if (isPlaying) {
                bars.getOrElse(i) { 0.1f }.coerceIn(0.08f, 1.0f)
            } else {
                0.15f + 0.07f * sin(phase + i * 0.45f)
            }

            val barHeight = (size.height * rawLevel).coerceAtLeast(6f)
            val x = i * (barWidth + spacing)
            val y = centerY - barHeight / 2f
            val fraction = i.toFloat() / (count - 1).coerceAtLeast(1)

            val barColor = Color(
                red = neon.primary.red * (1f - fraction) + neon.secondary.red * fraction,
                green = neon.primary.green * (1f - fraction) + neon.secondary.green * fraction,
                blue = neon.primary.blue * (1f - fraction) + neon.secondary.blue * fraction,
                alpha = 1f
            )

            drawRoundRect(
                color = barColor.copy(alpha = if (isPlaying) 0.34f else 0.14f),
                topLeft = Offset(x - 2f, y - 3f),
                size = Size(barWidth + 4f, barHeight + 6f),
                cornerRadius = CornerRadius(barWidth, barWidth)
            )

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(barColor, barColor.copy(alpha = 0.65f))
                ),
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
    val strings = LocalAppStrings.current
    val infinite = rememberInfiniteTransition(label = "liveDot")
    val alpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "dotAlpha"
    )

    val label = when {
        isRecording -> strings.statusRecLive
        isBuffering -> strings.statusConnecting
        isLive -> strings.statusOnAir
        else -> strings.statusReady
    }

    val dotColor = when {
        isRecording || isLive -> LiveRed
        isBuffering -> neon.secondary
        else -> neon.primary
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.78f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor.copy(alpha = if (isLive || isRecording) alpha else 1f))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = TextPrimary,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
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
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    color = TextPrimary.copy(alpha = 0.78f),
                    fontSize = 12.sp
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
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val energy = if (isPlaying) audioEnergy.coerceIn(0.1f, 1f) else 0.15f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    neon.primary.copy(alpha = 0.30f * energy),
                    neon.secondary.copy(alpha = 0.16f * energy),
                    Color.Transparent
                )
            ),
            radius = radius * (0.85f + 0.15f * energy)
        )
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    neon.primary.copy(alpha = 0.85f),
                    neon.secondary.copy(alpha = 0.65f),
                    neon.primary.copy(alpha = 0.85f)
                )
            ),
            radius = radius * 0.76f,
            style = Stroke(width = (2.dp.toPx()) + 3.dp.toPx() * energy)
        )
    }
}
