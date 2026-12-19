package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.PlaybackStatus
import com.example.data.model.StationEntity
import com.example.data.model.StationLayoutMode
import com.example.ui.RadioMainUiState
import com.example.ui.StationFilter
import com.example.ui.components.Balanced3StationTile
import com.example.ui.components.Compact4StationTile
import com.example.ui.components.Detailed2StationCard
import com.example.ui.components.LayoutModePickerDialog
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.List1StationRow
import com.example.ui.components.LiveBadgePill
import com.example.ui.components.LiveNeonAudioVisualizer
import com.example.ui.components.LogoMini5Tile
import com.example.ui.components.RecentFavoritesStrip
import com.example.ui.components.StationArtwork
import com.example.ui.components.bouncePressScale
import com.example.ui.components.gridItemFluidMotion
import com.example.ui.components.layoutModeIcon
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveRed
import com.example.ui.theme.LocalAnimationPolicy
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Composable
fun StationsScreen(
    uiState: RadioMainUiState,
    spectrumBarsFlow: StateFlow<List<Float>>,
    onSelectFilter: (StationFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onPlayStation: (StationEntity) -> Unit,
    onTogglePlayPause: () -> Unit,
    onReconnectStream: () -> Unit,
    onRandomStation: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMoveStation: (String, Boolean) -> Unit,
    onPickStationArtwork: (String, Uri) -> Unit,
    onDeleteCustomStation: (String) -> Unit,
    onShareStation: (StationEntity) -> Unit,
    onOpenFullPlayer: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenAlarmsSleep: () -> Unit,
    onOpenDhammaSchedule: () -> Unit,
    onOpenAddCustomDialog: () -> Unit,
    onSyncDirectory: () -> Unit,
    onToggleRecording: () -> Unit,
    onSelectLayoutMode: (StationLayoutMode) -> Unit,
    onToggleLockscreenControls: (Boolean) -> Unit,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val strings = LocalAppStrings.current
    val policy = LocalAnimationPolicy.current
    val context = LocalContext.current
    val activeStation = uiState.playback.activeStation
    val isPlaying = uiState.playback.status == PlaybackStatus.PLAYING
    val isBuffering = uiState.playback.status == PlaybackStatus.BUFFERING
    val hasPlaybackError = uiState.playback.status == PlaybackStatus.ERROR
    val prefs = uiState.preferences

    var showSearchBar by remember { mutableStateOf(false) }
    var reorderMode by remember { mutableStateOf(false) }
    var showLayoutPicker by remember { mutableStateOf(false) }
    var artworkTargetStationId by remember { mutableStateOf<String?>(null) }

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val stationId = artworkTargetStationId
        if (uri != null && stationId != null) {
            onPickStationArtwork(stationId, uri)
        }
        artworkTargetStationId = null
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleLockscreenControls(true)
        }
    }

    val handleLockscreenQuickToggle: () -> Unit = {
        val turningOn = !prefs.lockscreenControlsEnabled
        if (turningOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onToggleLockscreenControls(true)
            }
        } else {
            onToggleLockscreenControls(turningOn)
        }
    }

    val effectiveMode = if (reorderMode) StationLayoutMode.DETAILED_2 else prefs.stationLayoutMode
    var showScrollTop by remember { mutableStateOf(false) }
    var scrollToTopTrigger by remember { mutableIntStateOf(0) }
    val selectModeNow: (StationLayoutMode) -> Unit = { mode ->
        if (reorderMode) reorderMode = false
        onSelectLayoutMode(mode)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availableWidth = maxWidth
        val showRecentRow = (uiState.recentStations.isNotEmpty() || uiState.favoriteStations.isNotEmpty()) &&
            uiState.searchQuery.isEmpty() && !reorderMode

        val showSearchItem = showSearchBar || uiState.searchQuery.isNotEmpty()
        val headerIdx = 0
        val reorderIdx = if (reorderMode) 1 else -1
        val searchIdx = if (showSearchItem) (if (reorderMode) 2 else 1) else -1
        val heroIdx = if (activeStation != null) 1 + (if (reorderMode) 1 else 0) + (if (showSearchItem) 1 else 0) else -1
        val quickActionsIdx = 1 + (if (reorderMode) 1 else 0) + (if (showSearchItem) 1 else 0) + (if (activeStation != null) 1 else 0)
        val recentIdx = if (showRecentRow) quickActionsIdx + 1 else -1
        val filterChipsIdx = quickActionsIdx + 1 + (if (showRecentRow) 1 else 0)
        val gridHeaderCount = filterChipsIdx + 1

        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = effectiveMode,
                transitionSpec = {
                    if (policy.useSpringPhysics) {
                        (fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.96f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )) togetherWith (
                            fadeOut(animationSpec = tween(130, easing = FastOutSlowInEasing)) +
                                scaleOut(targetScale = 1.02f, animationSpec = tween(130))
                            )
                    } else {
                        fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
                    }
                },
                label = "stationLayoutModeWave",
                modifier = Modifier.fillMaxSize()
            ) { animatedMode ->
                val columns = when (animatedMode) {
                    StationLayoutMode.LIST_1 -> if (availableWidth >= 880.dp) 2 else 1
                    StationLayoutMode.DETAILED_2 -> if (availableWidth >= 880.dp) 3 else 2
                    StationLayoutMode.BALANCED_3 -> if (availableWidth >= 880.dp) 4 else 3
                    StationLayoutMode.COMPACT_4 -> when {
                        availableWidth >= 880.dp -> 6
                        availableWidth >= 600.dp -> 5
                        else -> 4
                    }
                    StationLayoutMode.LOGO_MINI_5 -> when {
                        availableWidth >= 880.dp -> 8
                        availableWidth >= 600.dp -> 6
                        else -> 5
                    }
                }
                val modeGridState = rememberLazyGridState()

                LaunchedEffect(modeGridState) {
                    snapshotFlow { modeGridState.firstVisibleItemIndex >= 4 }
                        .distinctUntilChanged()
                        .collect { showScrollTop = it }
                }

                LaunchedEffect(scrollToTopTrigger) {
                    if (scrollToTopTrigger > 0) {
                        modeGridState.animateScrollToItem(0)
                    }
                }

                LazyVerticalGrid(
                    state = modeGridState,
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(
                        start = if (animatedMode == StationLayoutMode.LOGO_MINI_5 || animatedMode == StationLayoutMode.COMPACT_4) 9.dp else 12.dp,
                        end = if (animatedMode == StationLayoutMode.LOGO_MINI_5 || animatedMode == StationLayoutMode.COMPACT_4) 9.dp else 12.dp,
                        top = 6.dp,
                        bottom = bottomContentPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(
                        when (animatedMode) {
                            StationLayoutMode.LOGO_MINI_5 -> 6.dp
                            StationLayoutMode.COMPACT_4 -> 7.dp
                            else -> 9.dp
                        }
                    ),
                    horizontalArrangement = Arrangement.spacedBy(
                        when (animatedMode) {
                            StationLayoutMode.LOGO_MINI_5 -> 6.dp
                            StationLayoutMode.COMPACT_4 -> 6.dp
                            else -> 9.dp
                        }
                    ),
                    modifier = Modifier.fillMaxSize()
                ) {
                // Top Brand Header with DXCRADIO Logo + Quick Action Buttons
                item(span = { GridItemSpan(columns) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .gridItemFluidMotion(modeGridState, headerIdx, forceDirection = -1),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_dxcradio_logo),
                                contentDescription = "DXCRADIO Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "DXCRADIO",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${uiState.filteredStations.size} ${strings.subtitleHeader}",
                                    color = glass.textMuted,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val searchBtnIx = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = { showSearchBar = !showSearchBar },
                                interactionSource = searchBtnIx,
                                modifier = Modifier
                                    .bouncePressScale(searchBtnIx, pressedScale = 0.86f)
                                    .testTag("toggle_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Channels",
                                    tint = if (showSearchBar || uiState.searchQuery.isNotEmpty()) neon.primary else glass.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            val reorderBtnIx = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = { reorderMode = !reorderMode },
                                interactionSource = reorderBtnIx,
                                modifier = Modifier
                                    .bouncePressScale(reorderBtnIx, pressedScale = 0.86f)
                                    .testTag("toggle_reorder_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapVert,
                                    contentDescription = "Reorder & Edit Artwork",
                                    tint = if (reorderMode) neon.secondary else glass.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            val densityBtnIx = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = { showLayoutPicker = true },
                                interactionSource = densityBtnIx,
                                modifier = Modifier
                                    .bouncePressScale(densityBtnIx, pressedScale = 0.86f)
                                    .testTag("toggle_grid_density_button")
                            ) {
                                Icon(
                                    imageVector = layoutModeIcon(animatedMode),
                                    contentDescription = strings.layoutPickerTitle,
                                    tint = neon.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            val syncBtnIx = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = onSyncDirectory,
                                interactionSource = syncBtnIx,
                                modifier = Modifier
                                    .bouncePressScale(syncBtnIx, pressedScale = 0.86f)
                                    .testTag("sync_directory_button")
                            ) {
                                if (uiState.isSyncingDirectory) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = neon.primary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh Channels",
                                        tint = neon.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            val addBtnIx = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = onOpenAddCustomDialog,
                                interactionSource = addBtnIx,
                                modifier = Modifier
                                    .bouncePressScale(addBtnIx, pressedScale = 0.86f)
                                    .testTag("add_custom_station_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Custom URL",
                                    tint = glass.textPrimary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }

                // Reorder Mode Banner
                if (reorderMode) {
                    item(span = { GridItemSpan(columns) }) {
                        LiquidGlassSurface(
                            isHighlighted = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.gridItemFluidMotion(modeGridState, reorderIdx, forceDirection = 1)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.customizeBanner,
                                    color = neon.secondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                val doneBtnIx = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { reorderMode = false },
                                    interactionSource = doneBtnIx,
                                    shape = CircleShape,
                                    color = neon.primary,
                                    modifier = Modifier.bouncePressScale(doneBtnIx, pressedScale = 0.90f)
                                ) {
                                    Text(
                                        text = strings.done,
                                        color = glass.onAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Collapsible Search Bar
                if (showSearchBar || uiState.searchQuery.isNotEmpty()) {
                    item(span = { GridItemSpan(columns) }) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = {
                                Text(strings.searchPlaceholder, color = glass.textMuted, fontSize = 13.sp)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = neon.primary)
                            },
                            trailingIcon = {
                                IconButton(onClick = {
                                    onSearchChange("")
                                    showSearchBar = false
                                }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear Search", tint = glass.textSecondary)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = glass.chipContainer,
                                unfocusedContainerColor = glass.chipContainer,
                                focusedBorderColor = neon.primary,
                                unfocusedBorderColor = glass.rimSoft,
                                focusedTextColor = glass.textPrimary,
                                unfocusedTextColor = glass.textPrimary,
                                cursorColor = neon.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .gridItemFluidMotion(modeGridState, searchIdx, forceDirection = -1)
                                .testTag("station_search_input")
                        )
                    }
                }

                // Compact Hero Player Strip
                if (activeStation != null) {
                    item(span = { GridItemSpan(columns) }) {
                        LiquidGlassSurface(
                            isHighlighted = true,
                            shape = RoundedCornerShape(22.dp),
                            onClick = onOpenFullPlayer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .gridItemFluidMotion(modeGridState, heroIdx, forceDirection = 1)
                                .testTag("hero_now_playing_card")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StationArtwork(
                                        station = activeStation,
                                        size = 50.dp,
                                        isPlaying = isPlaying
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            LiveBadgePill(
                                                isLive = isPlaying,
                                                isBuffering = isBuffering,
                                                isRecording = uiState.playback.isRecording
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = activeStation.frequency,
                                                color = glass.textSecondary,
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = activeStation.nameSinhala,
                                            color = glass.textPrimary,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!uiState.playback.icyMetadata.isNullOrBlank()) {
                                            Text(
                                                text = uiState.playback.icyMetadata,
                                                color = neon.primary,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    val heroRecIx = remember { MutableInteractionSource() }
                                    IconButton(
                                        onClick = onToggleRecording,
                                        interactionSource = heroRecIx,
                                        modifier = Modifier
                                            .bouncePressScale(heroRecIx, pressedScale = 0.86f)
                                            .testTag("hero_record_button")
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.playback.isRecording) Icons.Default.Stop else Icons.Default.RadioButtonChecked,
                                            contentDescription = "Record Stream",
                                            tint = if (uiState.playback.isRecording) LiveRed else glass.textPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    val heroPlayIx = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = onTogglePlayPause,
                                        interactionSource = heroPlayIx,
                                        shape = CircleShape,
                                        color = neon.primary,
                                        modifier = Modifier
                                            .bouncePressScale(heroPlayIx, pressedScale = 0.89f)
                                            .size(48.dp)
                                            .testTag("hero_play_pause_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isBuffering) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    color = glass.onAccent,
                                                    strokeWidth = 2.5.dp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                                    tint = glass.onAccent,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (uiState.preferences.visualizerEnabled) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LiveNeonAudioVisualizer(
                                        barsFlow = spectrumBarsFlow,
                                        isPlaying = isPlaying,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(22.dp)
                                    )
                                }

                                AnimatedVisibility(visible = uiState.playback.errorMessage != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = uiState.playback.errorMessage.orEmpty(),
                                            color = LiveRed,
                                            fontSize = 11.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        val retryIx = remember { MutableInteractionSource() }
                                        Surface(
                                            onClick = onReconnectStream,
                                            interactionSource = retryIx,
                                            shape = CircleShape,
                                            color = neon.primary.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, neon.primary),
                                            modifier = Modifier.bouncePressScale(retryIx, pressedScale = 0.90f)
                                        ) {
                                            Text(
                                                text = strings.retry,
                                                color = neon.primary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Action Pill Buttons Strip (including Enable to Lockscreen & Language switch!)
                item(span = { GridItemSpan(columns) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .gridItemFluidMotion(modeGridState, quickActionsIdx, forceDirection = -1)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionPill(
                            icon = if (prefs.lockscreenControlsEnabled) Icons.Default.LockOpen else Icons.Default.Lock,
                            label = if (prefs.lockscreenControlsEnabled) strings.quickLockscreenOn else strings.quickLockscreenOff,
                            accent = if (prefs.lockscreenControlsEnabled) SuccessGreen else neon.primary,
                            onClick = handleLockscreenQuickToggle,
                            tag = "home_lockscreen_quick_button"
                        )
                        QuickActionPill(
                            icon = Icons.Default.Translate,
                            label = strings.quickLanguageToggle,
                            accent = neon.secondary,
                            onClick = onToggleLanguage,
                            tag = "home_language_quick_button"
                        )
                        QuickActionPill(
                            icon = Icons.Default.Brightness3,
                            label = strings.quickPoyaDhamma,
                            accent = Color(0xFFFFD60A),
                            onClick = onOpenDhammaSchedule
                        )
                        QuickActionPill(
                            icon = Icons.Default.Shuffle,
                            label = strings.quickRandom,
                            accent = neon.primary,
                            onClick = onRandomStation
                        )
                        QuickActionPill(
                            icon = Icons.Default.Equalizer,
                            label = strings.quickEqualizer,
                            accent = neon.secondary,
                            onClick = onOpenEqualizer
                        )
                        QuickActionPill(
                            icon = Icons.Default.Bedtime,
                            label = if (uiState.playback.sleepTimerRemainingSec != null) {
                                "Sleep ${formatSeconds(uiState.playback.sleepTimerRemainingSec)}"
                            } else {
                                strings.quickSleepLocal
                            },
                            accent = neon.primary,
                            onClick = onOpenAlarmsSleep
                        )
                        QuickActionPill(
                            icon = Icons.Default.SwapVert,
                            label = if (reorderMode) strings.quickFinishEdit else strings.quickReorder,
                            accent = neon.secondary,
                            onClick = { reorderMode = !reorderMode }
                        )
                        QuickActionPill(
                            icon = Icons.Default.Palette,
                            label = strings.quickTheme,
                            accent = neon.primary,
                            onClick = onCycleTheme
                        )
                        QuickActionPill(
                            icon = Icons.Default.Refresh,
                            label = strings.quickReconnect,
                            accent = neon.secondary,
                            onClick = onReconnectStream
                        )
                    }
                }

                // Recent & Favorites horizontal quick-access strip
                if (showRecentRow) {
                    item(span = { GridItemSpan(columns) }) {
                        RecentFavoritesStrip(
                            recentStations = uiState.recentStations,
                            favoriteStations = uiState.favoriteStations,
                            activeStationId = activeStation?.id,
                            isPlaying = isPlaying,
                            onPlayStation = onPlayStation,
                            modifier = Modifier.gridItemFluidMotion(modeGridState, recentIdx, forceDirection = 1)
                        )
                    }
                }

                // Category Filter Chips
                item(span = { GridItemSpan(columns) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .gridItemFluidMotion(modeGridState, filterChipsIdx, forceDirection = -1)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StationFilter.entries.forEach { filter ->
                            val selected = uiState.selectedFilter == filter
                            val chipLabel = when (filter) {
                                StationFilter.ALL -> strings.filterAll
                                StationFilter.BUDDHIST -> strings.filterBuddhist
                                StationFilter.SINHALA_MUSIC -> strings.filterSinhalaMusic
                                StationFilter.NEWS_TALK -> strings.filterNewsTalk
                                StationFilter.FAVORITES -> strings.filterFavorites
                                StationFilter.CUSTOM -> strings.filterCustom
                            }
                            val chipIx = remember { MutableInteractionSource() }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectFilter(filter) },
                                interactionSource = chipIx,
                                label = {
                                    Text(
                                        text = chipLabel,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = glass.chipContainer,
                                    labelColor = glass.textSecondary,
                                    selectedContainerColor = neon.primary.copy(alpha = if (glass.isAmoled) 0.16f else 0.24f),
                                    selectedLabelColor = glass.textPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = glass.rimSoft,
                                    selectedBorderColor = neon.primary
                                ),
                                shape = CircleShape,
                                modifier = Modifier
                                    .bouncePressScale(chipIx, pressedScale = 0.92f)
                                    .testTag("filter_chip_${filter.name.lowercase()}")
                            )
                        }
                    }
                }

                // Empty State
                if (uiState.filteredStations.isEmpty()) {
                    item(span = { GridItemSpan(columns) }) {
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .gridItemFluidMotion(modeGridState, gridHeaderCount, forceDirection = -1)
                                .padding(vertical = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Radio, contentDescription = null, tint = neon.primary, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(strings.emptyTitle, color = glass.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                if (strings.emptySubtitle.isNotBlank()) {
                                    Text(strings.emptySubtitle, color = glass.textSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = uiState.filteredStations,
                        key = { _, item -> "${animatedMode.name}_${item.id}" }
                    ) { idx, station ->
                        val isCurrent = activeStation?.id == station.id
                        val isStationPlaying = isCurrent && isPlaying
                        val isStationBuffering = isCurrent && isBuffering
                        val isStationError = isCurrent && hasPlaybackError
                        val programText = if (isCurrent) uiState.playback.icyMetadata else null
                        val itemGridIndex = gridHeaderCount + idx
                        val scrollMotionMod = if (policy.useSpringPhysics) {
                            Modifier
                                .animateItem(
                                    fadeInSpec = tween(180, easing = FastOutSlowInEasing),
                                    fadeOutSpec = tween(120),
                                    placementSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                                .gridItemFluidMotion(modeGridState, itemGridIndex)
                        } else {
                            Modifier.gridItemFluidMotion(modeGridState, itemGridIndex)
                        }
                        val pickLogoAction = {
                            artworkTargetStationId = station.id
                            logoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }

                        when (animatedMode) {
                            StationLayoutMode.COMPACT_4 -> Compact4StationTile(
                                station = station,
                                isCurrent = isCurrent,
                                isPlaying = isStationPlaying,
                                isBuffering = isStationBuffering,
                                hasError = isStationError,
                                onClick = { onPlayStation(station) },
                                modifier = scrollMotionMod
                            )
                            StationLayoutMode.BALANCED_3 -> Balanced3StationTile(
                                station = station,
                                isCurrent = isCurrent,
                                isPlaying = isStationPlaying,
                                isBuffering = isStationBuffering,
                                hasError = isStationError,
                                onClick = { onPlayStation(station) },
                                modifier = scrollMotionMod
                            )
                            StationLayoutMode.DETAILED_2 -> Detailed2StationCard(
                                station = station,
                                isCurrent = isCurrent,
                                isPlaying = isStationPlaying,
                                isBuffering = isStationBuffering,
                                hasError = isStationError,
                                programText = programText,
                                reorderMode = reorderMode,
                                canMoveUp = idx > 0,
                                canMoveDown = idx < uiState.filteredStations.lastIndex,
                                onClick = { onPlayStation(station) },
                                onMoveUp = { onMoveStation(station.id, true) },
                                onMoveDown = { onMoveStation(station.id, false) },
                                onPickLogo = pickLogoAction,
                                onToggleFavorite = { onToggleFavorite(station.id) },
                                onShare = { onShareStation(station) },
                                onDeleteCustom = { onDeleteCustomStation(station.id) },
                                modifier = scrollMotionMod
                            )
                            StationLayoutMode.LIST_1 -> List1StationRow(
                                station = station,
                                isCurrent = isCurrent,
                                isPlaying = isStationPlaying,
                                isBuffering = isStationBuffering,
                                hasError = isStationError,
                                programText = programText,
                                onClick = { onPlayStation(station) },
                                onToggleFavorite = { onToggleFavorite(station.id) },
                                modifier = scrollMotionMod
                            )
                            StationLayoutMode.LOGO_MINI_5 -> LogoMini5Tile(
                                station = station,
                                isCurrent = isCurrent,
                                isPlaying = isStationPlaying,
                                hasError = isStationError,
                                onClick = { onPlayStation(station) },
                                modifier = scrollMotionMod
                            )
                        }
                    }
                }
            }
            }

            // Floating Liquid Glass "Top" Quick-Scroll Pill
            AnimatedVisibility(
                visible = showScrollTop,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.78f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                ),
                exit = fadeOut() + scaleOut(targetScale = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = bottomContentPadding + 8.dp)
            ) {
                LiquidGlassSurface(
                    isHighlighted = true,
                    isFrostedDock = true,
                    shape = CircleShape,
                    onClick = {
                        scrollToTopTrigger++
                    },
                    modifier = Modifier.testTag("stations_scroll_top_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "Scroll to Top",
                            tint = neon.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.top,
                            color = glass.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showLayoutPicker) {
        LayoutModePickerDialog(
            currentMode = prefs.stationLayoutMode,
            onSelectMode = selectModeNow,
            onDismiss = { showLayoutPicker = false }
        )
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    tag: String? = null
) {
    val glass = LocalGlassColors.current
    LiquidGlassSurface(
        shape = CircleShape,
        onClick = onClick,
        modifier = Modifier
            .let { if (tag != null) it.testTag(tag) else it }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, color = glass.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}
