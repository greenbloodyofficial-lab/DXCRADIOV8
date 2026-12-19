package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.StationCategory
import com.example.data.model.StationEntity
import com.example.data.model.StationLayoutMode
import com.example.ui.theme.BufferingAmber
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveRed
import com.example.ui.theme.LocalAnimationPolicy
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.SuccessGreen

val orderedStationLayoutModes: List<StationLayoutMode> = listOf(
    StationLayoutMode.LIST_1,
    StationLayoutMode.DETAILED_2,
    StationLayoutMode.BALANCED_3,
    StationLayoutMode.COMPACT_4,
    StationLayoutMode.LOGO_MINI_5
)

fun layoutModeShortLabel(mode: StationLayoutMode): String = when (mode) {
    StationLayoutMode.LIST_1 -> "1x"
    StationLayoutMode.DETAILED_2 -> "2x"
    StationLayoutMode.BALANCED_3 -> "3x"
    StationLayoutMode.COMPACT_4 -> "4x"
    StationLayoutMode.LOGO_MINI_5 -> "5x"
}

fun layoutModeIcon(mode: StationLayoutMode): ImageVector = when (mode) {
    StationLayoutMode.COMPACT_4 -> Icons.Default.GridView
    StationLayoutMode.BALANCED_3 -> Icons.Default.ViewModule
    StationLayoutMode.DETAILED_2 -> Icons.Default.ViewAgenda
    StationLayoutMode.LIST_1 -> Icons.AutoMirrored.Filled.ViewList
    StationLayoutMode.LOGO_MINI_5 -> Icons.Default.Apps
}

/**
 * Sliding iOS 26 Liquid Glass segmented control showing ALL 5 column modes (1x..5x)
 * visibly at once with spring-physics glass pill morphing.
 */
@Composable
fun StationLayoutSegmentedBar(
    currentMode: StationLayoutMode,
    onSelectMode: (StationLayoutMode) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "layout_seg"
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val strings = LocalAppStrings.current
    val modes = orderedStationLayoutModes
    val selectedIndex = modes.indexOf(currentMode).coerceAtLeast(0)

    LiquidGlassSurface(
        isFrostedDock = true,
        shape = CircleShape,
        modifier = modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            val slotWidth = maxWidth / modes.size
            val policy = LocalAnimationPolicy.current
            val posState = if (policy.useAnimatedTransitions) {
                animateFloatAsState(
                    targetValue = selectedIndex.toFloat(),
                    animationSpec = if (policy.useSpringPhysics) {
                        spring(
                            dampingRatio = 0.78f,
                            stiffness = Spring.StiffnessMedium
                        )
                    } else {
                        androidx.compose.animation.core.tween(durationMillis = 110)
                    },
                    label = "layoutModeSlidingPill"
                )
            } else null
            val pillFill = remember(glass, neon.primary) {
                when {
                    glass.isAmoled -> Color.Transparent
                    glass.isLight -> neon.primary.copy(alpha = 0.14f)
                    else -> Color.White.copy(alpha = 0.14f)
                }
            }
            val pillBorder = remember(glass, neon.primary) {
                Brush.verticalGradient(
                    colors = when {
                        glass.isAmoled -> listOf(Color.White.copy(alpha = 0.90f), Color.White.copy(alpha = 0.45f))
                        glass.isLight -> listOf(neon.primary.copy(alpha = 0.50f), neon.primary.copy(alpha = 0.20f))
                        else -> listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.08f))
                    }
                )
            }
            val pillBorderWidth = if (glass.isAmoled) 1.0.dp else 0.75.dp

            Box(
                modifier = Modifier
                    .width(slotWidth)
                    .height(48.dp)
                    .graphicsLayer {
                        val pos = posState?.value ?: selectedIndex.toFloat()
                        val delta = kotlin.math.abs(selectedIndex.toFloat() - pos).coerceIn(0f, 1f)
                        translationX = pos * size.width
                        if (policy.pillStretchEnabled) {
                            scaleX = 1f + delta * 0.20f
                            scaleY = 1f - delta * 0.06f
                        } else {
                            scaleX = 1f
                            scaleY = 1f
                        }
                    }
                    .clip(CircleShape)
                    .background(pillFill)
                    .border(
                        width = pillBorderWidth,
                        brush = pillBorder,
                        shape = CircleShape
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                modes.forEach { mode ->
                    val selected = mode == currentMode
                    val interaction = remember { MutableInteractionSource() }
                    val scaleState = if (policy.useSpringPhysics) {
                        animateFloatAsState(
                            targetValue = if (selected) 1.08f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "segScale_${mode.name}"
                        )
                    } else null
                    Surface(
                        onClick = { onSelectMode(mode) },
                        interactionSource = interaction,
                        shape = CircleShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .bouncePressScale(interaction, 0.90f)
                            .testTag("${testTagPrefix}_${mode.name.lowercase()}")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = scaleState?.value ?: 1f
                                    scaleX = s
                                    scaleY = s
                                }
                        ) {
                            Icon(
                                imageVector = layoutModeIcon(mode),
                                contentDescription = strings.layoutLabel(mode),
                                tint = if (selected) neon.primary else glass.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = layoutModeShortLabel(mode),
                                color = if (selected) glass.textPrimary else glass.textSecondary,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun categoryAccentColor(station: StationEntity): Color {
    val neon = LocalNeonPalette.current
    return when (station.category) {
        StationCategory.BUDDHIST -> Color(0xFFFFD60A)
        StationCategory.NEWS_TALK -> neon.secondary
        else -> neon.primary
    }
}

@Composable
fun StreamStatusMiniPill(
    station: StationEntity,
    isPlaying: Boolean,
    isBuffering: Boolean,
    hasError: Boolean,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val missingLink = station.streamUrl.isBlank()

    val (label, color) = when {
        missingLink -> strings.statusNoLink to BufferingAmber
        hasError -> strings.statusOffline to LiveRed
        isBuffering -> strings.statusConnecting to neon.secondary
        isPlaying -> strings.statusOnAir to SuccessGreen
        else -> "${station.bitrateKbps}k ${station.codec.uppercase().take(3)}" to glass.textMuted
    }

    Surface(
        shape = CircleShape,
        color = if (glass.isAmoled) Color.Transparent else color.copy(alpha = if (isPlaying || hasError || missingLink) 0.20f else 0.12f),
        border = BorderStroke(
            width = 0.7.dp,
            color = color.copy(alpha = if (isPlaying || hasError || missingLink) 0.75f else 0.35f)
        ),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = if (isPlaying || hasError || missingLink) color else glass.textSecondary,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
        )
    }
}

/**
 * Horizontal Recent & Favorites quick-access row shown near the top of the Home screen.
 * Every capsule shares an identical fixed size so the strip feels clean and balanced.
 */
@Composable
fun RecentFavoritesStrip(
    recentStations: List<StationEntity>,
    favoriteStations: List<StationEntity>,
    activeStationId: String?,
    isPlaying: Boolean,
    onPlayStation: (StationEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current

    val combined = remember(recentStations, favoriteStations) {
        val seen = mutableSetOf<String>()
        val result = mutableListOf<Pair<StationEntity, Boolean>>() // pair(station, isFavoriteTag)
        for (st in favoriteStations) {
            if (seen.add(st.id)) result.add(st to true)
        }
        for (st in recentStations) {
            if (seen.add(st.id)) result.add(st to false)
        }
        result.take(12)
    }

    if (combined.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = neon.primary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = strings.recentFavoritesTitle,
                color = glass.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            combined.forEach { (station, isFavChip) ->
                val isCurrent = activeStationId == station.id
                LiquidGlassSurface(
                    isHighlighted = isCurrent,
                    shape = RoundedCornerShape(16.dp),
                    onClick = { onPlayStation(station) },
                    modifier = Modifier
                        .width(136.dp)
                        .height(54.dp)
                        .testTag("quick_station_${station.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StationArtwork(
                            station = station,
                            size = 36.dp,
                            isPlaying = isCurrent && isPlaying
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = station.nameSinhala,
                                color = glass.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFavChip) Icons.Default.Favorite else Icons.Default.History,
                                    contentDescription = null,
                                    tint = if (isFavChip) LiveRed else neon.primary,
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = if (isFavChip) strings.favoriteLabel else strings.recentLabel,
                                    color = glass.textSecondary,
                                    fontSize = 9.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Mode 1: 4-Column Compact Tile (STRICT uniform height = 116.dp)
 */
@Composable
fun Compact4StationTile(
    station: StationEntity,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    hasError: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val catColor = categoryAccentColor(station)
    val missingLink = station.streamUrl.isBlank()

    LiquidGlassSurface(
        isHighlighted = isCurrent,
        shape = RoundedCornerShape(16.dp),
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(116.dp)
            .testTag("station_card_${station.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                StationArtwork(
                    station = station,
                    size = 42.dp,
                    isPlaying = isPlaying,
                    modifier = Modifier.align(Alignment.Center)
                )
                if (station.isFavorite) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Favorite",
                        tint = LiveRed,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(12.dp)
                    )
                } else if (missingLink) {
                    Icon(
                        imageVector = Icons.Default.LinkOff,
                        contentDescription = "No link",
                        tint = BufferingAmber,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(12.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = station.nameSinhala,
                    color = glass.textPrimary,
                    fontSize = 10.5.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when {
                    isPlaying -> Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = "Playing",
                        tint = neon.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    isBuffering -> Text(
                        text = "...",
                        color = neon.secondary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    hasError || missingLink -> Text(
                        text = if (missingLink) "NO LINK" else "OFFLINE",
                        color = if (missingLink) BufferingAmber else LiveRed,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    else -> Text(
                        text = station.frequency,
                        color = catColor,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 8.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Mode 2: 3-Column Balanced Tile (STRICT uniform height = 138.dp)
 */
@Composable
fun Balanced3StationTile(
    station: StationEntity,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    hasError: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val catColor = categoryAccentColor(station)

    LiquidGlassSurface(
        isHighlighted = isCurrent,
        shape = RoundedCornerShape(18.dp),
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(138.dp)
            .testTag("station_card_${station.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 7.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                StationArtwork(
                    station = station,
                    size = 48.dp,
                    isPlaying = isPlaying,
                    modifier = Modifier.align(Alignment.Center)
                )
                if (station.isFavorite) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Favorite",
                        tint = LiveRed,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(13.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = station.nameSinhala,
                    color = glass.textPrimary,
                    fontSize = 11.5.sp,
                    lineHeight = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = station.frequency,
                    color = catColor,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 8.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            StreamStatusMiniPill(
                station = station,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                hasError = hasError
            )
        }
    }
}

/**
 * Mode 3: 2-Column Detailed Card (STRICT uniform height = 186.dp)
 */
@Composable
fun Detailed2StationCard(
    station: StationEntity,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    hasError: Boolean,
    programText: String?,
    reorderMode: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onPickLogo: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onDeleteCustom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val categoryColor = categoryAccentColor(station)

    LiquidGlassSurface(
        isHighlighted = isCurrent,
        shape = RoundedCornerShape(22.dp),
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(186.dp)
            .testTag("station_card_${station.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                StationArtwork(
                    station = station,
                    size = 50.dp,
                    isPlaying = isPlaying
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (reorderMode) {
                        IconButton(onClick = onPickLogo) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Pick Custom Logo",
                                tint = neon.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        if (canMoveUp) {
                            IconButton(onClick = onMoveUp) {
                                Icon(
                                    imageVector = Icons.Default.ArrowUpward,
                                    contentDescription = "Move Up",
                                    tint = neon.secondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        if (canMoveDown) {
                            IconButton(onClick = onMoveDown) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDownward,
                                    contentDescription = "Move Down",
                                    tint = neon.secondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    } else {
                        if (station.isCustom) {
                            IconButton(onClick = onDeleteCustom) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete Custom Channel",
                                    tint = glass.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            IconButton(onClick = onShare) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share Channel",
                                    tint = glass.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("favorite_btn_${station.id}")
                        ) {
                            Icon(
                                imageVector = if (station.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (station.isFavorite) LiveRed else glass.textSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = station.nameSinhala,
                    color = glass.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isCurrent && !programText.isNullOrBlank()) programText else station.frequency,
                    color = if (isCurrent && !programText.isNullOrBlank()) neon.primary else glass.textSecondary,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = categoryColor.copy(alpha = 0.16f),
                    border = BorderStroke(0.9.dp, categoryColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = station.category.displayLabel,
                        color = categoryColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                StreamStatusMiniPill(
                    station = station,
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    hasError = hasError
                )
            }
        }
    }
}

/**
 * Mode 4: 1-Column Full List Row (STRICT uniform height = 84.dp)
 */
@Composable
fun List1StationRow(
    station: StationEntity,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    hasError: Boolean,
    programText: String?,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val catColor = categoryAccentColor(station)

    LiquidGlassSurface(
        isHighlighted = isCurrent,
        shape = RoundedCornerShape(18.dp),
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp)
            .testTag("station_card_${station.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StationArtwork(
                station = station,
                size = 54.dp,
                isPlaying = isPlaying
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = station.nameSinhala,
                    color = glass.textPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isCurrent && !programText.isNullOrBlank()) programText else station.frequency,
                        color = if (isCurrent && !programText.isNullOrBlank()) neon.primary else glass.textSecondary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StreamStatusMiniPill(
                        station = station,
                        isPlaying = isPlaying,
                        isBuffering = isBuffering,
                        hasError = hasError
                    )
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("favorite_btn_${station.id}")
            ) {
                Icon(
                    imageVector = if (station.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (station.isFavorite) LiveRed else glass.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Surface(
                onClick = onClick,
                shape = CircleShape,
                color = if (isPlaying) neon.primary else glass.chipContainer,
                border = BorderStroke(1.dp, if (isPlaying) neon.primary else glass.rimSoft),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = if (isPlaying) glass.onAccent else neon.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

/**
 * Mode 5: Logo-Only Mini Grid (5 columns, STRICT uniform square tiles)
 */
@Composable
fun LogoMini5Tile(
    station: StationEntity,
    isCurrent: Boolean,
    isPlaying: Boolean,
    hasError: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val missingLink = station.streamUrl.isBlank()

    LiquidGlassSurface(
        isHighlighted = isCurrent,
        shape = RoundedCornerShape(14.dp),
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("station_card_${station.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            StationArtwork(
                station = station,
                size = 52.dp,
                isPlaying = isPlaying,
                modifier = Modifier.fillMaxSize(0.88f)
            )

            // Tiny corner indicator dot
            val dotColor = when {
                isPlaying -> SuccessGreen
                missingLink -> BufferingAmber
                hasError -> LiveRed
                station.isFavorite -> LiveRed
                else -> null
            }
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .border(1.dp, Color.Black, CircleShape)
                )
            }

            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = "Playing",
                        tint = neon.primary,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

/**
 * Liquid Glass Modal Picker allowing 1-tap switching across all 5 uniform layout modes.
 */
@Composable
fun LayoutModePickerDialog(
    currentMode: StationLayoutMode,
    onSelectMode: (StationLayoutMode) -> Unit,
    onDismiss: () -> Unit
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val strings = LocalAppStrings.current

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            isHighlighted = true,
            isFrostedDock = true,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.layoutPickerTitle,
                    color = glass.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                if (strings.layoutPickerSubtitle.isNotBlank()) {
                    Text(
                        text = strings.layoutPickerSubtitle,
                        color = glass.textSecondary,
                        fontSize = 11.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                orderedStationLayoutModes.forEach { mode ->
                    val selected = mode == currentMode
                    val interactionSource = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            onSelectMode(mode)
                            onDismiss()
                        },
                        interactionSource = interactionSource,
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) neon.primary.copy(alpha = if (glass.isAmoled) 0.14f else 0.18f) else glass.chipContainer,
                        border = BorderStroke(
                            width = if (selected) 1.4.dp else 0.9.dp,
                            brush = if (selected) {
                                Brush.linearGradient(listOf(neon.primary, neon.secondary))
                            } else {
                                Brush.linearGradient(listOf(glass.rimSoft, glass.rimSoft))
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .bouncePressScale(interactionSource, 0.95f)
                            .testTag("layout_mode_${mode.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = layoutModeIcon(mode),
                                contentDescription = strings.layoutLabel(mode),
                                tint = if (selected) neon.primary else glass.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = strings.layoutLabel(mode),
                                color = glass.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = neon.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
