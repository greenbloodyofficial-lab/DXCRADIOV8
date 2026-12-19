package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PlaybackStatus
import com.example.data.model.RecordedClipEntity
import com.example.data.model.StationEntity
import com.example.ui.components.AmoledLiquidBackground
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.StationArtwork
import com.example.ui.components.bouncePressScale
import com.example.ui.screens.AddCustomStationDialog
import com.example.ui.screens.AudioFxScreen
import com.example.ui.screens.DhammaScheduleScreen
import com.example.ui.screens.FullPlayerPane
import com.example.ui.screens.HelpScreen
import com.example.ui.screens.LibraryAndAlarmsScreen
import com.example.ui.screens.MediaFoldersDialog
import com.example.ui.screens.MusicPlayerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StationsScreen
import com.example.ui.theme.LiveRed
import com.example.ui.theme.LocalAnimationPolicy
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalBottomDockClearancePx
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalNeonPalette
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private const val TAB_RADIO = 0
private const val TAB_FX = 1
private const val TAB_MUSIC = 2
private const val TAB_TIMERS = 3
private const val TAB_SETTINGS = 4

private data class NavTab(
    val index: Int,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun HelaWaveRoot(
    viewModel: RadioPlayerViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spectrumBarsFlow = viewModel.spectrumBars
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val pagerState = rememberPagerState(initialPage = TAB_RADIO, pageCount = { 5 })
    val snackbarHostState = remember { SnackbarHostState() }

    var showFullPlayer by remember { mutableStateOf(false) }
    var showAddCustomDialog by remember { mutableStateOf(false) }
    var showHelpOverlay by remember { mutableStateOf(false) }
    var showDhammaOverlay by remember { mutableStateOf(false) }
    var showMediaFoldersDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val animationPolicy = LocalAnimationPolicy.current

    val navigateToTab: (Int) -> Unit = { targetIndex ->
        showHelpOverlay = false
        showDhammaOverlay = false
        coroutineScope.launch {
            val safeTarget = targetIndex.coerceIn(0, 4)
            if (animationPolicy.useAnimatedTransitions) {
                pagerState.animateScrollToPage(
                    page = safeTarget,
                    animationSpec = if (animationPolicy.useSpringPhysics) {
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    } else {
                        tween(durationMillis = 160, easing = FastOutSlowInEasing)
                    }
                )
            } else {
                pagerState.scrollToPage(safeTarget)
            }
        }
    }

    val openDhammaSchedule: () -> Unit = {
        showHelpOverlay = false
        showDhammaOverlay = true
    }

    val openHelpScreen: () -> Unit = {
        showDhammaOverlay = false
        showHelpOverlay = true
    }

    val openMediaFolders: () -> Unit = {
        viewModel.refreshMediaFolders()
        showMediaFoldersDialog = true
    }

    val shareStation: (StationEntity) -> Unit = { station ->
        val intent = viewModel.createShareStationIntent(station)
        context.startActivity(Intent.createChooser(intent, "Share Radio Channel"))
    }

    val shareRecording: (RecordedClipEntity) -> Unit = { clip ->
        viewModel.createShareRecordingIntent(clip)?.let { intent ->
            context.startActivity(Intent.createChooser(intent, "Share Recording"))
        }
    }

    val isPlaying = uiState.playback.status == PlaybackStatus.PLAYING
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val strings = LocalAppStrings.current

    val localizedTabs = remember(strings) {
        listOf(
            NavTab(TAB_RADIO, strings.navStations, Icons.Default.Radio, "nav_stations"),
            NavTab(TAB_FX, strings.navAudioFx, Icons.Default.Equalizer, "nav_audio_fx"),
            NavTab(TAB_MUSIC, strings.navMusic, Icons.Default.LibraryMusic, "nav_music"),
            NavTab(TAB_TIMERS, strings.navTimers, Icons.Default.Alarm, "nav_alarms_library"),
            NavTab(TAB_SETTINGS, strings.navSettings, Icons.Default.Settings, "nav_settings")
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 820.dp
        val morphProgressState = animateFloatAsState(
            targetValue = if (showFullPlayer && !isWideScreen) 1f else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "playerMorphBg"
        )

        AmoledLiquidBackground(isPlaying = isPlaying) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.navigationBarsPadding()
                    )
                },
                modifier = Modifier.graphicsLayer {
                    val morphProgress = morphProgressState.value
                    if (morphProgress > 0.001f) {
                        val scale = 1f - (morphProgress * 0.06f)
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - (morphProgress * 0.26f)
                        translationY = -morphProgress * 20f
                    } else {
                        scaleX = 1f
                        scaleY = 1f
                        alpha = 1f
                        translationY = 0f
                    }
                }
            ) { _ ->
                if (isWideScreen) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        NavigationRail(
                            containerColor = if (glass.isAmoled) Color.Black else glass.dockTop,
                            contentColor = glass.textPrimary,
                            modifier = Modifier
                                .fillMaxHeight()
                                .let {
                                    if (glass.isAmoled) {
                                        it.border(
                                            width = 0.75.dp,
                                            color = glass.rimSoft
                                        )
                                    } else it
                                }
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))
                            localizedTabs.forEach { tab ->
                                val selected = pagerState.currentPage == tab.index &&
                                    !showHelpOverlay && !showDhammaOverlay
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.index) },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = glass.onAccent,
                                        selectedTextColor = neon.primary,
                                        indicatorColor = neon.primary,
                                        unselectedIconColor = glass.textSecondary,
                                        unselectedTextColor = glass.textMuted
                                    ),
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1.35f)
                                .fillMaxHeight()
                        ) {
                            MainSwipePager(
                                pagerState = pagerState,
                                uiState = uiState,
                                spectrumBarsFlow = spectrumBarsFlow,
                                viewModel = viewModel,
                                bottomContentPadding = 24.dp,
                                onNavigateToTab = navigateToTab,
                                onOpenDhammaSchedule = openDhammaSchedule,
                                onOpenHelp = openHelpScreen,
                                onOpenMediaFolders = openMediaFolders,
                                onOpenFullPlayer = { showFullPlayer = true },
                                onOpenAddCustomDialog = { showAddCustomDialog = true },
                                onShareStation = shareStation,
                                onShareRecording = shareRecording
                            )

                            SecondaryOverlays(
                                showHelpOverlay = showHelpOverlay,
                                showDhammaOverlay = showDhammaOverlay,
                                uiState = uiState,
                                bottomContentPadding = 24.dp,
                                onCloseHelp = { showHelpOverlay = false },
                                onCloseDhamma = { showDhammaOverlay = false },
                                onPlayStationById = viewModel::playStationById,
                                onSetProgramAlarm = viewModel::setDhammaProgramAlarm,
                                onScheduleProgramRecord = viewModel::scheduleDhammaProgramAutoRecord
                            )
                        }

                        LiquidGlassSurface(
                            isHighlighted = isPlaying,
                            shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp),
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight()
                                .padding(vertical = 8.dp, horizontal = 8.dp)
                        ) {
                            FullPlayerPane(
                                uiState = uiState,
                                spectrumBarsFlow = spectrumBarsFlow,
                                showCloseButton = false,
                                onClose = {},
                                onPlayPause = viewModel::togglePlayPause,
                                onNext = viewModel::playNextStation,
                                onPrevious = viewModel::playPreviousStation,
                                onRandomStation = viewModel::playRandomStation,
                                onReconnectStream = viewModel::reconnectStream,
                                onUpdateVolume = viewModel::setPlayerVolume,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleRecording = viewModel::toggleRecording,
                                onStartSleepTimer = viewModel::startSleepTimer,
                                onCancelSleepTimer = viewModel::cancelSleepTimer,
                                onOpenEqualizer = { navigateToTab(TAB_FX) },
                                onShareStation = shareStation,
                                onToggleCarMode = viewModel::setCarModeDefault,
                                onCycleTheme = viewModel::cycleNeonTheme
                            )
                        }
                    }
                } else {
                    var bottomDockHeightPx by remember { mutableIntStateOf(0) }
                    val density = LocalDensity.current
                    val measuredBottomPadding = with(density) {
                        bottomDockHeightPx.toDp() + 24.dp
                    }.coerceAtLeast(210.dp)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        CompositionLocalProvider(
                            LocalBottomDockClearancePx provides bottomDockHeightPx.toFloat()
                        ) {
                            MainSwipePager(
                                pagerState = pagerState,
                                uiState = uiState,
                                spectrumBarsFlow = spectrumBarsFlow,
                                viewModel = viewModel,
                                bottomContentPadding = measuredBottomPadding,
                                onNavigateToTab = navigateToTab,
                                onOpenDhammaSchedule = openDhammaSchedule,
                                onOpenHelp = openHelpScreen,
                                onOpenMediaFolders = openMediaFolders,
                                onOpenFullPlayer = { showFullPlayer = true },
                                onOpenAddCustomDialog = { showAddCustomDialog = true },
                                onShareStation = shareStation,
                                onShareRecording = shareRecording
                            )

                            SecondaryOverlays(
                                showHelpOverlay = showHelpOverlay,
                                showDhammaOverlay = showDhammaOverlay,
                                uiState = uiState,
                                bottomContentPadding = measuredBottomPadding,
                                onCloseHelp = { showHelpOverlay = false },
                                onCloseDhamma = { showDhammaOverlay = false },
                                onPlayStationById = viewModel::playStationById,
                                onSetProgramAlarm = viewModel::setDhammaProgramAlarm,
                                onScheduleProgramRecord = viewModel::scheduleDhammaProgramAutoRecord
                            )
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .onSizeChanged { bottomDockHeightPx = it.height }
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            glass.bottomDockFadeMid,
                                            glass.background
                                        )
                                    )
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val activeStation = uiState.playback.activeStation
                                if (activeStation != null) {
                                    MiniPlayerCapsule(
                                        uiState = uiState,
                                        onTap = { showFullPlayer = true },
                                        onToggleFavorite = { viewModel.toggleFavorite(activeStation.id) },
                                        onPlayPause = viewModel::togglePlayPause,
                                        onNext = viewModel::playNextStation,
                                        onPrevious = viewModel::playPreviousStation
                                    )
                                }

                                LiquidGlassCapsuleNavBar(
                                    tabs = localizedTabs,
                                    pagerState = pagerState,
                                    onSelectTab = navigateToTab
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showFullPlayer && !isWideScreen,
                enter = fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)),
                exit = fadeOut(animationSpec = tween(200))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (glass.isLight) 0.25f else 0.45f))
                )
            }

            AnimatedVisibility(
                visible = showFullPlayer && !isWideScreen,
                enter = slideInVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    initialOffsetY = { (it * 0.58f).roundToInt() }
                ) + scaleIn(
                    initialScale = 0.88f,
                    transformOrigin = TransformOrigin(0.5f, 0.92f),
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)),
                exit = slideOutVertically(
                    animationSpec = tween(240, easing = FastOutSlowInEasing),
                    targetOffsetY = { (it * 0.65f).roundToInt() }
                ) + scaleOut(
                    targetScale = 0.92f,
                    transformOrigin = TransformOrigin(0.5f, 0.92f),
                    animationSpec = tween(220)
                ) + fadeOut(animationSpec = tween(180))
            ) {
                BackHandler { showFullPlayer = false }
                FullPlayerPane(
                    uiState = uiState,
                    spectrumBarsFlow = spectrumBarsFlow,
                    showCloseButton = true,
                    onClose = { showFullPlayer = false },
                    onPlayPause = viewModel::togglePlayPause,
                    onNext = viewModel::playNextStation,
                    onPrevious = viewModel::playPreviousStation,
                    onRandomStation = viewModel::playRandomStation,
                    onReconnectStream = viewModel::reconnectStream,
                    onUpdateVolume = viewModel::setPlayerVolume,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onToggleRecording = viewModel::toggleRecording,
                    onStartSleepTimer = viewModel::startSleepTimer,
                    onCancelSleepTimer = viewModel::cancelSleepTimer,
                    onOpenEqualizer = {
                        showFullPlayer = false
                        navigateToTab(TAB_FX)
                    },
                    onShareStation = shareStation,
                    onToggleCarMode = viewModel::setCarModeDefault,
                    onCycleTheme = viewModel::cycleNeonTheme
                )
            }
        }
    }

    if (showAddCustomDialog) {
        AddCustomStationDialog(
            onDismiss = { showAddCustomDialog = false },
            onConfirm = { name, url, freq, cat, logoUri ->
                viewModel.addCustomStation(name, url, freq, cat, logoUri)
                showAddCustomDialog = false
            }
        )
    }

    if (showMediaFoldersDialog) {
        MediaFoldersDialog(
            hasPermission = uiState.hasAudioPermission,
            folders = uiState.mediaFolders,
            initiallySelected = uiState.preferences.selectedMediaFolders,
            language = uiState.preferences.appLanguage,
            onRefreshFolders = viewModel::refreshMediaFolders,
            onSaveSelection = { selected ->
                viewModel.saveSelectedMediaFolders(selected)
                showMediaFoldersDialog = false
            },
            onDismiss = { showMediaFoldersDialog = false }
        )
    }
}

@Composable
private fun MainSwipePager(
    pagerState: PagerState,
    uiState: RadioMainUiState,
    spectrumBarsFlow: StateFlow<List<Float>>,
    viewModel: RadioPlayerViewModel,
    bottomContentPadding: Dp,
    onNavigateToTab: (Int) -> Unit,
    onOpenDhammaSchedule: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenMediaFolders: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    onOpenAddCustomDialog: () -> Unit,
    onShareStation: (StationEntity) -> Unit,
    onShareRecording: (RecordedClipEntity) -> Unit
) {
    val policy = LocalAnimationPolicy.current
    val pagerFling = PagerDefaults.flingBehavior(
        state = pagerState,
        snapPositionalThreshold = 0.25f
    )
    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = policy.beyondViewportPages,
        flingBehavior = pagerFling,
        key = { it },
        modifier = Modifier.fillMaxSize()
    ) { page ->
        when (page) {
            TAB_RADIO -> StationsScreen(
                uiState = uiState,
                spectrumBarsFlow = spectrumBarsFlow,
                onSelectFilter = viewModel::selectFilter,
                onSearchChange = viewModel::updateSearchQuery,
                onPlayStation = viewModel::playStation,
                onTogglePlayPause = viewModel::togglePlayPause,
                onReconnectStream = viewModel::reconnectStream,
                onRandomStation = viewModel::playRandomStation,
                onToggleFavorite = viewModel::toggleFavorite,
                onMoveStation = viewModel::moveStation,
                onPickStationArtwork = viewModel::setStationArtworkFromPicker,
                onDeleteCustomStation = viewModel::deleteCustomStation,
                onShareStation = onShareStation,
                onOpenFullPlayer = onOpenFullPlayer,
                onOpenEqualizer = { onNavigateToTab(TAB_FX) },
                onOpenAlarmsSleep = { onNavigateToTab(TAB_TIMERS) },
                onOpenDhammaSchedule = onOpenDhammaSchedule,
                onOpenAddCustomDialog = onOpenAddCustomDialog,
                onSyncDirectory = viewModel::syncDirectory,
                onToggleRecording = viewModel::toggleRecording,
                onSelectLayoutMode = viewModel::setStationLayoutMode,
                onToggleLockscreenControls = viewModel::setLockscreenControlsEnabled,
                onToggleLanguage = viewModel::toggleAppLanguage,
                onCycleTheme = viewModel::cycleNeonTheme,
                bottomContentPadding = bottomContentPadding
            )

            TAB_FX -> AudioFxScreen(
                uiState = uiState,
                spectrumBarsFlow = spectrumBarsFlow,
                onToggleEqEnabled = viewModel::setEqEnabled,
                onSelectPreset = viewModel::selectEqPreset,
                onResetFlat = viewModel::resetEqualizerFlat,
                onUpdateBand = viewModel::updateEqBand,
                onUpdateBassBoost = viewModel::setBassBoost,
                onUpdateVirtualizer = viewModel::setVirtualizer,
                onUpdateLoudness = viewModel::setLoudnessGain,
                onUpdateVolume = viewModel::setPlayerVolume,
                onToggleVisualizer = viewModel::setVisualizerEnabled,
                bottomContentPadding = bottomContentPadding
            )

            TAB_MUSIC -> MusicPlayerScreen(
                uiState = uiState,
                onPlayLocalTrack = viewModel::playLocalTrack,
                onImportLocalAudio = viewModel::importLocalAudioUris,
                onDeleteLocalTrack = viewModel::deleteLocalTrack,
                onToggleClipPlayPause = viewModel::toggleClipPlayPause,
                onSeekClipTo = viewModel::seekClipTo,
                onNextLocalTrack = viewModel::playNextLocalTrack,
                onPrevLocalTrack = viewModel::playPreviousLocalTrack,
                onToggleShuffle = viewModel::toggleLocalShuffle,
                onToggleRepeatOne = viewModel::toggleLocalRepeatOne,
                onResumeLiveRadio = viewModel::stopClipAndResumeRadio,
                onOpenFolderPicker = onOpenMediaFolders,
                bottomContentPadding = bottomContentPadding
            )

            TAB_TIMERS -> LibraryAndAlarmsScreen(
                uiState = uiState,
                onStartSleepTimer = viewModel::startSleepTimer,
                onAddSleepMinutes = viewModel::addSleepMinutes,
                onCancelSleepTimer = viewModel::cancelSleepTimer,
                onToggleRecording = viewModel::toggleRecording,
                onPauseRecording = viewModel::pauseRecording,
                onResumeRecording = viewModel::resumeRecording,
                onStopRecording = viewModel::stopRecording,
                onPlayRecording = viewModel::playRecording,
                onToggleClipPlayPause = viewModel::toggleClipPlayPause,
                onSeekClipTo = viewModel::seekClipTo,
                onSeekClipBy = viewModel::seekClipBy,
                onResumeLiveRadio = viewModel::stopClipAndResumeRadio,
                onStopClipOnly = viewModel::stopClipOnly,
                onRenameRecording = viewModel::renameRecording,
                onShareRecording = onShareRecording,
                onDeleteRecording = viewModel::deleteRecording,
                onAddAlarm = viewModel::addOrUpdateAlarm,
                onToggleAlarm = viewModel::toggleAlarm,
                onDeleteAlarm = viewModel::deleteAlarm,
                onAddScheduledRecording = viewModel::addScheduledRecording,
                onToggleScheduledRecording = viewModel::toggleScheduledRecording,
                onDeleteScheduledRecording = viewModel::deleteScheduledRecording,
                onOpenDhammaSchedule = onOpenDhammaSchedule,
                bottomContentPadding = bottomContentPadding
            )

            TAB_SETTINGS -> SettingsScreen(
                uiState = uiState,
                onSelectThemeMode = viewModel::setAppThemeMode,
                onSelectAnimationLimitMode = viewModel::setAnimationLimitMode,
                onSelectNeonTheme = viewModel::setNeonTheme,
                onToggleVisualizer = viewModel::setVisualizerEnabled,
                onSelectLayoutMode = viewModel::setStationLayoutMode,
                onToggleLockscreenControls = viewModel::setLockscreenControlsEnabled,
                onSelectLanguage = viewModel::setAppLanguage,
                onToggleAutoReconnect = viewModel::setAutoReconnect,
                onToggleWifiOnly = viewModel::setWifiOnlyStreaming,
                onToggleAutoPauseNoisy = viewModel::setAutoPauseOnNoisy,
                onSetDataLimit = viewModel::setDataLimit,
                onSetLowDataMode = viewModel::setLowDataMode,
                onResetDataUsage = viewModel::resetDataUsageCounter,
                onToggleCarMode = viewModel::setCarModeDefault,
                onSyncDirectory = viewModel::syncDirectory,
                onOpenAddCustomDialog = onOpenAddCustomDialog,
                onOpenEqualizer = { onNavigateToTab(TAB_FX) },
                onOpenTimers = { onNavigateToTab(TAB_TIMERS) },
                onOpenDhammaSchedule = onOpenDhammaSchedule,
                onOpenMediaFolders = onOpenMediaFolders,
                onOpenHelp = onOpenHelp,
                bottomContentPadding = bottomContentPadding
            )
        }
    }
}

@Composable
private fun SecondaryOverlays(
    showHelpOverlay: Boolean,
    showDhammaOverlay: Boolean,
    uiState: RadioMainUiState,
    bottomContentPadding: Dp,
    onCloseHelp: () -> Unit,
    onCloseDhamma: () -> Unit,
    onPlayStationById: (String) -> Unit,
    onSetProgramAlarm: (com.example.data.model.DhammaProgramSlot) -> Unit,
    onScheduleProgramRecord: (com.example.data.model.DhammaProgramSlot) -> Unit
) {
    val glass = LocalGlassColors.current
    val slideSpring = spring<androidx.compose.ui.unit.IntOffset>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    AnimatedVisibility(
        visible = showHelpOverlay,
        enter = slideInHorizontally(animationSpec = slideSpring, initialOffsetX = { it / 2 }) +
            fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)),
        exit = slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { it / 2 }) +
            fadeOut(animationSpec = tween(160))
    ) {
        BackHandler { onCloseHelp() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glass.background)
        ) {
            HelpScreen(
                language = uiState.preferences.appLanguage,
                bottomContentPadding = bottomContentPadding,
                showBackButton = true,
                onBack = onCloseHelp
            )
        }
    }

    AnimatedVisibility(
        visible = showDhammaOverlay,
        enter = slideInHorizontally(animationSpec = slideSpring, initialOffsetX = { it / 2 }) +
            fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)),
        exit = slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { it / 2 }) +
            fadeOut(animationSpec = tween(160))
    ) {
        BackHandler { onCloseDhamma() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glass.background)
        ) {
            DhammaScheduleScreen(
                showBackButton = true,
                onBack = onCloseDhamma,
                onPlayStationById = onPlayStationById,
                onSetProgramAlarm = onSetProgramAlarm,
                onScheduleProgramRecord = onScheduleProgramRecord,
                bottomContentPadding = bottomContentPadding
            )
        }
    }
}

@Composable
private fun MiniPlayerCapsule(
    uiState: RadioMainUiState,
    onTap: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val station = uiState.playback.activeStation
    val isPlaying = uiState.playback.status == PlaybackStatus.PLAYING
    val isBuffering = uiState.playback.status == PlaybackStatus.BUFFERING
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    val animatedOffsetX by animateFloatAsState(
        targetValue = dragOffsetX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "miniSwipeOffset"
    )
    val swipeThresholdPx = 110f

    LiquidGlassSurface(
        isHighlighted = isPlaying,
        isFrostedDock = true,
        shape = CircleShape,
        onClick = onTap,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = animatedOffsetX
                rotationZ = (animatedOffsetX / 160f) * 2.2f
                scaleX = 1f - (abs(animatedOffsetX) / 160f) * 0.03f
                scaleY = 1f - (abs(animatedOffsetX) / 160f) * 0.03f
            }
            .pointerInput(station?.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        when {
                            dragOffsetX <= -swipeThresholdPx -> onNext()
                            dragOffsetX >= swipeThresholdPx -> onPrevious()
                        }
                        dragOffsetX = 0f
                    },
                    onDragCancel = { dragOffsetX = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragOffsetX = (dragOffsetX + dragAmount).coerceIn(-160f, 160f)
                    }
                )
            }
            .testTag("mini_player_capsule")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle glass grab handle hinting upward elastic morph
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 4.dp)
                    .width(34.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(glass.rimBright)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 6.dp, top = 3.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StationArtwork(
                    station = station,
                    size = 38.dp,
                    isPlaying = isPlaying,
                    rotateWhenPlaying = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = station?.nameSinhala ?: "DXCRADIO",
                        color = glass.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            uiState.clipPlayback.activeTrackId != null && uiState.clipPlayback.isPlaying ->
                                "Music • ${uiState.clipPlayback.title.orEmpty()}"
                            uiState.clipPlayback.activeClipId != null && uiState.clipPlayback.isPlaying ->
                                "Recording • ${uiState.clipPlayback.title.orEmpty()}"
                            uiState.playback.icyMetadata != null ->
                                uiState.playback.icyMetadata
                            else ->
                                station?.frequency ?: "Live Stream"
                        },
                        color = neon.primary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (station != null) {
                    val favInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onToggleFavorite,
                        interactionSource = favInteraction,
                        modifier = Modifier
                            .bouncePressScale(favInteraction, 0.84f)
                            .testTag("mini_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (station.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (station.isFavorite) {
                                if (glass.isAmoled) Color.White else LiveRed
                            } else {
                                glass.textSecondary
                            },
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                val playInteraction = remember { MutableInteractionSource() }
                IconButton(
                    onClick = onPlayPause,
                    interactionSource = playInteraction,
                    modifier = Modifier
                        .bouncePressScale(playInteraction, 0.84f)
                        .testTag("mini_play_pause_button")
                ) {
                    if (isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = neon.primary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = glass.textPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                val nextInteraction = remember { MutableInteractionSource() }
                IconButton(
                    onClick = onNext,
                    interactionSource = nextInteraction,
                    modifier = Modifier
                        .bouncePressScale(nextInteraction, 0.84f)
                        .testTag("mini_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next Channel",
                        tint = glass.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassCapsuleNavBar(
    tabs: List<NavTab>,
    pagerState: PagerState,
    onSelectTab: (Int) -> Unit
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val settledIndex by remember { derivedStateOf { pagerState.currentPage } }

    LiquidGlassSurface(
        isFrostedDock = true,
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp, vertical = 5.dp)
        ) {
            val slotWidth = if (tabs.isNotEmpty()) maxWidth / tabs.size else maxWidth
            val maxPosition = (tabs.size - 1).coerceAtLeast(0).toFloat()

            val pillFillColor = remember(glass, neon.primary) {
                when {
                    glass.isAmoled -> Color.Transparent
                    glass.isLight -> neon.primary.copy(alpha = 0.14f)
                    else -> Color.White.copy(alpha = 0.14f)
                }
            }
            val pillBorderBrush = remember(glass, neon.primary) {
                Brush.verticalGradient(
                    colors = when {
                        glass.isAmoled -> listOf(
                            Color.White.copy(alpha = 0.92f),
                            Color.White.copy(alpha = 0.45f)
                        )
                        glass.isLight -> listOf(
                            neon.primary.copy(alpha = 0.55f),
                            neon.primary.copy(alpha = 0.22f)
                        )
                        else -> listOf(
                            Color.White.copy(alpha = 0.36f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    }
                )
            }
            val pillBorderWidth = if (glass.isAmoled) 1.0.dp else 0.75.dp

            val policy = LocalAnimationPolicy.current
            // Pure GPU-phase water-slide translation + stretch (zero recomposition/relayout on swipe!)
            Box(
                modifier = Modifier
                    .width(slotWidth)
                    .height(50.dp)
                    .graphicsLayer {
                        val pos = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                            .coerceIn(0f, maxPosition)
                        val frac = abs(pagerState.currentPageOffsetFraction)
                        val wave = (if (frac <= 0.5f) frac * 2f else (1f - frac) * 2f).coerceIn(0f, 1f)
                        translationX = pos * size.width
                        if (policy.pillStretchEnabled) {
                            scaleX = 1f + wave * 0.24f
                            scaleY = 1f - wave * 0.08f
                        } else {
                            scaleX = 1f
                            scaleY = 1f
                        }
                    }
                    .clip(CircleShape)
                    .background(pillFillColor)
                    .border(
                        width = pillBorderWidth,
                        brush = pillBorderBrush,
                        shape = CircleShape
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = settledIndex == tab.index
                    val tabInteraction = remember { MutableInteractionSource() }
                    val iconScaleState = if (policy.useAnimatedTransitions) {
                        animateFloatAsState(
                            targetValue = if (selected) (if (policy.useSpringPhysics) 1.12f else 1.06f) else 1f,
                            animationSpec = if (policy.useSpringPhysics) {
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            } else {
                                tween(durationMillis = 100)
                            },
                            label = "navTabIconScale_${tab.tag}"
                        )
                    } else null
                    Surface(
                        onClick = { onSelectTab(tab.index) },
                        interactionSource = tabInteraction,
                        shape = CircleShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .bouncePressScale(tabInteraction, 0.90f)
                            .testTag(tab.tag)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) neon.primary else glass.textSecondary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        val s = iconScaleState?.value ?: 1f
                                        scaleX = s
                                        scaleY = s
                                    }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                color = if (selected) glass.textPrimary else glass.textMuted,
                                fontSize = 9.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
