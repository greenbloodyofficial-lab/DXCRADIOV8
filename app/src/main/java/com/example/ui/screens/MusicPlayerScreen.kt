package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.LocalAudioTrackEntity
import com.example.ui.RadioMainUiState
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.bouncePressScale
import com.example.ui.components.scrollItemFluidMotion
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveRed
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalNeonPalette

/**
 * Promoted full Music Player tab for local MP3/audio tracks from selected storage folders.
 * Uses varied card geometry (hero player + 2-up action tiles + clean compact rows).
 */
@Composable
fun MusicPlayerScreen(
    uiState: RadioMainUiState,
    onPlayLocalTrack: (LocalAudioTrackEntity) -> Unit,
    onImportLocalAudio: (List<Uri>) -> Unit,
    onDeleteLocalTrack: (LocalAudioTrackEntity) -> Unit,
    onToggleClipPlayPause: () -> Unit,
    onSeekClipTo: (Long) -> Unit,
    onNextLocalTrack: () -> Unit,
    onPrevLocalTrack: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeatOne: () -> Unit,
    onResumeLiveRadio: () -> Unit,
    onOpenFolderPicker: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val isSi = uiState.preferences.appLanguage == AppLanguage.SINHALA
    val listState = rememberLazyListState()
    val clip = uiState.clipPlayback
    val activeLocalTrack = uiState.localTracks.firstOrNull { it.id == clip.activeTrackId }
    var searchQuery by remember { mutableStateOf("") }

    val displayedTracks = remember(uiState.localTracks, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) uiState.localTracks
        else uiState.localTracks.filter {
            it.title.contains(q, ignoreCase = true) || it.artist.contains(q, ignoreCase = true)
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onImportLocalAudio(uris)
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 10.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("music_player_screen")
    ) {
        // Header
        item(key = "music_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .scrollItemFluidMotion(listState, 0),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isSi) "ගීත" else "Music",
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (clip.isLocalTrack) {
                    val radioIx = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onResumeLiveRadio,
                        interactionSource = radioIx,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, if (glass.isAmoled) Color.White else neon.secondary),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .bouncePressScale(radioIx, 0.92f)
                            .testTag("music_return_radio_btn")
                    ) {
                        Icon(Icons.Default.Radio, contentDescription = null, tint = neon.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isSi) "Radio" else "Radio", color = glass.textPrimary, fontSize = 12.sp)
                    }
                }
            }
        }

        // Now Playing Hero Deck
        item(key = "music_hero_card") {
            LiquidGlassSurface(
                isHighlighted = clip.isLocalTrack && clip.isPlaying,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .scrollItemFluidMotion(listState, 1)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (glass.isAmoled) Color.Black else glass.chipContainer)
                                .border(
                                    width = if (clip.isLocalTrack && clip.isPlaying) 1.3.dp else 0.9.dp,
                                    color = if (clip.isLocalTrack && clip.isPlaying) neon.primary else glass.rimBright,
                                    shape = RoundedCornerShape(18.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LibraryMusic,
                                contentDescription = null,
                                tint = if (clip.isLocalTrack) neon.primary else glass.textSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeLocalTrack?.title
                                    ?: clip.title?.takeIf { clip.isLocalTrack }
                                    ?: (if (isSi) "සින්දුවක් තෝරන්න" else "Pick a track"),
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = activeLocalTrack?.artist
                                    ?: clip.stationName?.takeIf { clip.isLocalTrack }
                                    ?: "${uiState.localTracks.size} ${if (isSi) "ගීත" else "songs"}",
                                color = glass.textSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val maxMs = if (clip.isLocalTrack) clip.durationMs.coerceAtLeast(1000L) else 1000L
                    val curMs = if (clip.isLocalTrack) clip.positionMs.coerceIn(0L, maxMs) else 0L
                    Column {
                        Slider(
                            value = curMs.toFloat(),
                            onValueChange = { if (clip.isLocalTrack) onSeekClipTo(it.toLong()) },
                            valueRange = 0f..maxMs.toFloat(),
                            enabled = clip.isLocalTrack,
                            colors = SliderDefaults.colors(
                                thumbColor = neon.primary,
                                activeTrackColor = neon.primary,
                                inactiveTrackColor = glass.sliderTrackInactive
                            ),
                            modifier = Modifier.testTag("music_seek_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatSeconds((curMs / 1000L).toInt()),
                                color = glass.textMuted,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp
                            )
                            Text(
                                text = formatSeconds((if (clip.isLocalTrack) clip.durationMs else 0L).div(1000L).toInt()),
                                color = glass.textMuted,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val shuffleIx = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = onToggleShuffle,
                            interactionSource = shuffleIx,
                            modifier = Modifier
                                .bouncePressScale(shuffleIx, 0.85f)
                                .testTag("music_shuffle_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (clip.isShuffleEnabled) neon.primary else glass.textMuted,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        val prevIx = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = onPrevLocalTrack,
                            enabled = uiState.localTracks.isNotEmpty(),
                            interactionSource = prevIx,
                            modifier = Modifier
                                .bouncePressScale(prevIx, 0.86f)
                                .testTag("music_prev_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Previous",
                                tint = glass.textPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        val playPauseIx = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                if (clip.isLocalTrack) {
                                    onToggleClipPlayPause()
                                } else {
                                    uiState.localTracks.firstOrNull()?.let(onPlayLocalTrack)
                                }
                            },
                            interactionSource = playPauseIx,
                            shape = CircleShape,
                            color = if (glass.isAmoled) Color.Black else neon.primary,
                            border = if (glass.isAmoled) BorderStroke(1.3.dp, Color.White) else null,
                            modifier = Modifier
                                .size(56.dp)
                                .bouncePressScale(playPauseIx, 0.90f)
                                .testTag("music_play_pause_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (clip.isLocalTrack && clip.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play or Pause",
                                    tint = if (glass.isAmoled) Color.White else glass.onAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        val nextIx = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = onNextLocalTrack,
                            enabled = uiState.localTracks.isNotEmpty(),
                            interactionSource = nextIx,
                            modifier = Modifier
                                .bouncePressScale(nextIx, 0.86f)
                                .testTag("music_next_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next",
                                tint = glass.textPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        val repeatIx = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = onToggleRepeatOne,
                            interactionSource = repeatIx,
                            modifier = Modifier
                                .bouncePressScale(repeatIx, 0.85f)
                                .testTag("music_repeat_btn")
                        ) {
                            Icon(
                                imageVector = if (clip.repeatOne) Icons.Default.RepeatOne else Icons.Default.Repeat,
                                contentDescription = "Repeat",
                                tint = if (clip.repeatOne) neon.primary else glass.textMuted,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }

        // Split 2-Up Action Cards (Varied proportions instead of identical long cards)
        item(key = "music_action_tiles") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .scrollItemFluidMotion(listState, 2),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(20.dp),
                    isHighlighted = uiState.preferences.selectedMediaFolders.isNotEmpty(),
                    onClick = onOpenFolderPicker,
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("music_folders_tile")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = neon.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isSi) "Folders" else "Folders",
                                color = glass.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${uiState.preferences.selectedMediaFolders.size} active",
                                color = glass.textSecondary,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                LiquidGlassSurface(
                    shape = RoundedCornerShape(20.dp),
                    onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("music_add_files_tile")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = neon.secondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isSi) "Add MP3" else "Add Files",
                                color = glass.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${uiState.localTracks.size} tracks",
                                color = glass.textSecondary,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        val searchOffset = if (uiState.localTracks.isNotEmpty()) 1 else 0
        if (uiState.localTracks.isNotEmpty()) {
            item(key = "music_search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = if (isSi) "ගීත සොයන්න..." else "Filter songs...",
                            color = glass.textMuted,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = glass.textSecondary, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = glass.textSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (glass.isAmoled) Color.Black else glass.chipContainer,
                        unfocusedContainerColor = if (glass.isAmoled) Color.Black else glass.chipContainer,
                        focusedBorderColor = neon.primary,
                        unfocusedBorderColor = glass.rimSoft,
                        focusedTextColor = glass.textPrimary,
                        unfocusedTextColor = glass.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scrollItemFluidMotion(listState, 3)
                        .testTag("music_search_input")
                )
            }
        }

        if (displayedTracks.isEmpty()) {
            item(key = "music_empty_card") {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.scrollItemFluidMotion(listState, 3 + searchOffset)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = neon.primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = if (isSi) "ගීත හමු නොවීය" else "No songs yet",
                            color = glass.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        val chooseIx = remember { MutableInteractionSource() }
                        Button(
                            onClick = onOpenFolderPicker,
                            interactionSource = chooseIx,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (glass.isAmoled) Color.White else neon.primary,
                                contentColor = glass.onAccent
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(chooseIx, 0.93f)
                                .testTag("music_empty_choose_folders_btn")
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSi) "Folders තෝරන්න" else "Choose Folders",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        } else {
            itemsIndexed(displayedTracks, key = { _, t -> "music_track_${t.id}_${t.contentUri}" }) { index, track ->
                val isCurrent = clip.activeTrackId == track.id
                val isPlayingThis = isCurrent && clip.isPlaying
                LiquidGlassSurface(
                    isHighlighted = isCurrent,
                    shape = RoundedCornerShape(16.dp),
                    onClick = {
                        if (isCurrent) onToggleClipPlayPause() else onPlayLocalTrack(track)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .scrollItemFluidMotion(listState, index + 3 + searchOffset)
                        .testTag("music_track_row_${track.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (glass.isAmoled) Color.Black
                                    else if (isCurrent) neon.primary.copy(alpha = 0.22f)
                                    else glass.chipContainer
                                )
                                .border(
                                    width = if (isCurrent) 1.dp else 0.7.dp,
                                    color = if (isCurrent) neon.primary else glass.rimSoft,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = if (isCurrent) neon.primary else glass.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                color = if (isCurrent) neon.primary else glass.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.artist,
                                color = glass.textSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (track.durationMs > 0L) {
                            Text(
                                text = formatSeconds((track.durationMs / 1000L).toInt()),
                                color = glass.textMuted,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                        IconButton(onClick = { onDeleteLocalTrack(track) }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remove Track",
                                tint = if (glass.isAmoled) glass.textMuted else LiveRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
