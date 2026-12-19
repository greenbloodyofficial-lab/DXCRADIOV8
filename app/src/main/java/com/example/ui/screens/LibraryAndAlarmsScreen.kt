package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAlarm
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.RadioAlarmEntity
import com.example.data.model.RecordedClipEntity
import com.example.data.model.ScheduledRecordingEntity
import com.example.data.model.StationEntity
import com.example.player.NetworkUsageHelper
import com.example.ui.RadioMainUiState
import com.example.ui.components.LiquidGlassSectionHeader
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.bouncePressScale
import com.example.ui.components.scrollItemFluidMotion
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveRed
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalNeonPalette

private val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

@Composable
fun LibraryAndAlarmsScreen(
    uiState: RadioMainUiState,
    onStartSleepTimer: (Int) -> Unit,
    onAddSleepMinutes: (Int) -> Unit,
    onCancelSleepTimer: () -> Unit,
    onToggleRecording: () -> Unit,
    onPauseRecording: () -> Unit,
    onResumeRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPlayRecording: (RecordedClipEntity) -> Unit,
    onToggleClipPlayPause: () -> Unit,
    onSeekClipTo: (Long) -> Unit,
    onSeekClipBy: (Long) -> Unit,
    onResumeLiveRadio: () -> Unit,
    onStopClipOnly: () -> Unit,
    onRenameRecording: (RecordedClipEntity, String) -> Unit,
    onShareRecording: (RecordedClipEntity) -> Unit,
    onDeleteRecording: (RecordedClipEntity) -> Unit,
    onAddAlarm: (StationEntity, Int, Int, Int, String) -> Unit,
    onToggleAlarm: (RadioAlarmEntity, Boolean) -> Unit,
    onDeleteAlarm: (RadioAlarmEntity) -> Unit,
    onAddScheduledRecording: (StationEntity, Int, Int, Int, Int, String) -> Unit,
    onToggleScheduledRecording: (ScheduledRecordingEntity, Boolean) -> Unit,
    onDeleteScheduledRecording: (ScheduledRecordingEntity) -> Unit,
    onOpenDhammaSchedule: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val listState = rememberLazyListState()
    var showAddAlarmDialog by remember { mutableStateOf(false) }
    var showAddAutoRecordDialog by remember { mutableStateOf(false) }
    var clipToRename by remember { mutableStateOf<RecordedClipEntity?>(null) }

    var customHours by remember { mutableIntStateOf(0) }
    var customMinutes by remember { mutableIntStateOf(30) }

    val recAccent = if (glass.isAmoled) Color.White else LiveRed

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 10.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Header
        item(key = "timers_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .scrollItemFluidMotion(listState, 0),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Timers",
                    style = MaterialTheme.typography.headlineMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                OutlinedButton(
                    onClick = onOpenDhammaSchedule,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (glass.isAmoled) Color.White else Color(0xFFFFD60A).copy(alpha = 0.7f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("timers_open_poya_button")
                ) {
                    Icon(
                        Icons.Default.Brightness3,
                        contentDescription = null,
                        tint = if (glass.isAmoled) Color.White else Color(0xFFFFD60A),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Poya", color = glass.textPrimary, fontSize = 12.sp)
                }
            }
        }

        // Sleep Timer Card (Preserving the praised Sleep Timer layout!)
        item(key = "sleep_timer_card") {
            val remaining = uiState.playback.sleepTimerRemainingSec
            LiquidGlassSurface(
                isHighlighted = remaining != null,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.scrollItemFluidMotion(listState, 1)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Bedtime, contentDescription = null, tint = neon.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Sleep Timer", color = glass.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    text = if (remaining != null) {
                                        "Stopping in ${formatSeconds(remaining)}"
                                    } else {
                                        "Hours & minutes"
                                    },
                                    color = if (remaining != null) neon.primary else glass.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (remaining != null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedButton(
                                    onClick = { onAddSleepMinutes(10) },
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, neon.primary)
                                ) {
                                    Text("+10m", color = neon.primary, fontSize = 11.sp)
                                }
                                TextButton(
                                    onClick = onCancelSleepTimer,
                                    modifier = Modifier.testTag("cancel_sleep_timer_btn")
                                ) {
                                    Text("Cancel", color = recAccent, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassSurface(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("HOURS", color = glass.textMuted, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(
                                        onClick = { customHours = (customHours - 1).coerceAtLeast(0) },
                                        modifier = Modifier.testTag("sleep_hours_minus")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease hours", tint = glass.textPrimary, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = "${customHours}h",
                                        color = neon.primary,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { customHours = (customHours + 1).coerceAtMost(24) },
                                        modifier = Modifier.testTag("sleep_hours_plus")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase hours", tint = glass.textPrimary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        LiquidGlassSurface(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("MINUTES", color = glass.textMuted, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(
                                        onClick = { customMinutes = if (customMinutes >= 5) customMinutes - 5 else 55 },
                                        modifier = Modifier.testTag("sleep_minutes_minus")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease minutes", tint = glass.textPrimary, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = "${customMinutes}m",
                                        color = neon.secondary,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { customMinutes = (customMinutes + 5) % 60 },
                                        modifier = Modifier.testTag("sleep_minutes_plus")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase minutes", tint = glass.textPrimary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { customMinutes = (customMinutes + 1) % 60 },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, glass.rimBright),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("+1 min", color = glass.textPrimary, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { onStartSleepTimer(customHours * 60 + customMinutes) },
                            enabled = (customHours * 60 + customMinutes) > 0,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (glass.isAmoled) Color.White else neon.primary,
                                contentColor = glass.onAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("start_custom_sleep_timer_btn")
                        ) {
                            Text(
                                text = "Start ${customHours}h ${customMinutes}m",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(15 to "15m", 30 to "30m", 45 to "45m", 60 to "1h", 120 to "2h", 180 to "3h").forEach { (mins, label) ->
                            Surface(
                                onClick = { onStartSleepTimer(mins) },
                                shape = CircleShape,
                                color = glass.chipContainer,
                                border = BorderStroke(0.9.dp, glass.rimSoft),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("sleep_timer_${mins}_min")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        text = label,
                                        color = glass.textPrimary,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Redesigned Live Recording Studio Card (with Record / Pause / Resume / Stop!)
        item(key = "live_recording_studio") {
            val isRec = uiState.playback.isRecording
            val isPaused = uiState.playback.isRecordingPaused
            LiquidGlassSurface(
                isHighlighted = isRec,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.scrollItemFluidMotion(listState, 2)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (glass.isAmoled) Color.Black else recAccent.copy(alpha = 0.14f))
                                    .border(0.9.dp, recAccent.copy(alpha = if (isRec) 0.95f else 0.45f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.RadioButtonChecked, contentDescription = null, tint = recAccent, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Live Recorder", color = glass.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    text = when {
                                        isRec && isPaused -> "Paused • ${uiState.playback.recordingStationName.orEmpty()}"
                                        isRec -> "Recording • ${uiState.playback.recordingStationName.orEmpty()}"
                                        else -> "Downloads/Radio"
                                    },
                                    color = if (isRec) neon.primary else glass.textSecondary,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Text(
                            text = formatSeconds(uiState.playback.recordingSeconds),
                            color = if (isRec) recAccent else glass.textMuted,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isRec) {
                            val recIx = remember { MutableInteractionSource() }
                            Button(
                                onClick = onToggleRecording,
                                interactionSource = recIx,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (glass.isAmoled) Color.White else LiveRed,
                                    contentColor = if (glass.isAmoled) Color.Black else Color.White
                                ),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .bouncePressScale(recIx, 0.93f)
                                    .testTag("library_record_toggle")
                            ) {
                                Icon(Icons.Default.RadioButtonChecked, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Record", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            val schedIx = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = { showAddAutoRecordDialog = true },
                                interactionSource = schedIx,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, glass.rimBright),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .bouncePressScale(schedIx, 0.93f)
                                    .testTag("add_scheduled_record_button")
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = neon.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Schedule", color = glass.textPrimary, fontSize = 12.sp)
                            }
                        } else {
                            // Dedicated Pause / Unpause (Resume) button!
                            val pauseResIx = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = { if (isPaused) onResumeRecording() else onPauseRecording() },
                                interactionSource = pauseResIx,
                                shape = CircleShape,
                                border = BorderStroke(1.1.dp, if (glass.isAmoled) Color.White else neon.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .bouncePressScale(pauseResIx, 0.93f)
                                    .testTag("recording_pause_resume_btn")
                            ) {
                                Icon(
                                    imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                    contentDescription = if (isPaused) "Resume Recording" else "Pause Recording",
                                    tint = neon.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isPaused) "Resume" else "Pause",
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }

                            // Dedicated Stop & Save button!
                            val stopIx = remember { MutableInteractionSource() }
                            Button(
                                onClick = onStopRecording,
                                interactionSource = stopIx,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (glass.isAmoled) Color.White else LiveRed,
                                    contentColor = if (glass.isAmoled) Color.Black else Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .bouncePressScale(stopIx, 0.93f)
                                    .testTag("recording_stop_btn")
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = "Stop Recording", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Stop & Save", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // Scheduled Auto-Recordings (compact chips/cards)
        val schedHeaderIdx = 3
        val hasSched = uiState.scheduledRecordings.isNotEmpty()
        val alarmsHeaderIdx = schedHeaderIdx + (if (hasSched) 1 + uiState.scheduledRecordings.size else 0)
        val clipPlayerIdx = alarmsHeaderIdx + 1 + (if (uiState.alarms.isEmpty()) 1 else uiState.alarms.size)
        val recHeaderIdx = clipPlayerIdx + 1

        if (hasSched) {
            item(key = "scheduled_rec_header") {
                LiquidGlassSectionHeader(
                    title = "Auto-Record Schedules (${uiState.scheduledRecordings.size})",
                    modifier = Modifier.scrollItemFluidMotion(listState, schedHeaderIdx)
                )
            }
            itemsIndexed(uiState.scheduledRecordings, key = { _, it -> "sched_${it.id}" }) { idx, sched ->
                LiquidGlassSurface(
                    isHighlighted = sched.isEnabled,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.scrollItemFluidMotion(listState, schedHeaderIdx + 1 + idx)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = String.format("%02d:%02d", sched.hour, sched.minute),
                                    color = if (sched.isEnabled) recAccent else glass.textMuted,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    border = BorderStroke(0.75.dp, glass.rimSoft)
                                ) {
                                    Text(
                                        text = "${sched.durationMinutes}m",
                                        color = glass.textSecondary,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(sched.stationName, color = glass.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${sched.label} • ${formatRepeatDays(sched.repeatDaysMask)}",
                                color = glass.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        IconButton(onClick = { onDeleteScheduledRecording(sched) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Auto-Record", tint = glass.textSecondary, modifier = Modifier.size(20.dp))
                        }
                        Switch(
                            checked = sched.isEnabled,
                            onCheckedChange = { onToggleScheduledRecording(sched, it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = glass.onAccent, checkedTrackColor = recAccent)
                        )
                    }
                }
            }
        }

        // Redesigned Wake-Up Radio Alarms Section (Modern crisp clock cards)
        item(key = "alarms_header") {
            LiquidGlassSectionHeader(
                title = "Wake-Up Alarms (${uiState.alarms.size})",
                modifier = Modifier.scrollItemFluidMotion(listState, alarmsHeaderIdx),
                trailing = {
                    val addAlarmIx = remember { MutableInteractionSource() }
                    Button(
                        onClick = { showAddAlarmDialog = true },
                        interactionSource = addAlarmIx,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (glass.isAmoled) Color.White else neon.primary,
                            contentColor = glass.onAccent
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .bouncePressScale(addAlarmIx, 0.92f)
                            .testTag("add_alarm_button")
                    ) {
                        Icon(Icons.Default.AddAlarm, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("New", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            )
        }

        if (uiState.alarms.isEmpty()) {
            item(key = "alarms_empty") {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.scrollItemFluidMotion(listState, alarmsHeaderIdx + 1)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Alarm, contentDescription = null, tint = neon.secondary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Tap 'New' to wake up with your favorite radio channel.",
                            color = glass.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            itemsIndexed(uiState.alarms, key = { _, it -> "alarm_${it.id}" }) { idx, alarm ->
                LiquidGlassSurface(
                    isHighlighted = alarm.isEnabled,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.scrollItemFluidMotion(listState, alarmsHeaderIdx + 1 + idx)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format("%02d:%02d", alarm.hour, alarm.minute),
                                color = if (alarm.isEnabled) glass.textPrimary else glass.textMuted,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Switch(
                                checked = alarm.isEnabled,
                                onCheckedChange = { onToggleAlarm(alarm, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = glass.onAccent,
                                    checkedTrackColor = neon.primary
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (glass.isAmoled) Color.Black else glass.chipContainer,
                                    border = BorderStroke(0.75.dp, if (alarm.isEnabled) neon.primary.copy(alpha = 0.7f) else glass.rimSoft)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Radio, contentDescription = null, tint = neon.primary, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = alarm.stationName,
                                            color = glass.textPrimary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    text = formatRepeatDays(alarm.repeatDaysMask),
                                    color = glass.textSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onDeleteAlarm(alarm) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Alarm", tint = glass.textSecondary, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }

        // Inline Recorded Clip Player (when user plays a saved recording)
        item(key = "clip_player_card") {
            val clipState = uiState.clipPlayback
            AnimatedVisibility(visible = clipState.activeClipId != null) {
                LiquidGlassSurface(
                    isHighlighted = true,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.scrollItemFluidMotion(listState, clipPlayerIdx)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PLAYING RECORDING",
                                    color = neon.primary,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = clipState.title.orEmpty(),
                                    color = glass.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = onStopClipOnly) {
                                Icon(Icons.Default.Close, contentDescription = "Close Clip Player", tint = glass.textSecondary, modifier = Modifier.size(20.dp))
                            }
                        }

                        val maxMs = clipState.durationMs.coerceAtLeast(1000L)
                        Slider(
                            value = clipState.positionMs.coerceIn(0L, maxMs).toFloat(),
                            onValueChange = { onSeekClipTo(it.toLong()) },
                            valueRange = 0f..maxMs.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = neon.primary,
                                activeTrackColor = neon.primary,
                                inactiveTrackColor = glass.sliderTrackInactive
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatSeconds((clipState.positionMs / 1000L).toInt()), color = glass.textSecondary, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
                            Text(formatSeconds((clipState.durationMs / 1000L).toInt()), color = glass.textSecondary, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onSeekClipBy(-10_000L) }) {
                                Icon(Icons.Default.Replay10, contentDescription = "Rewind 10s", tint = glass.textPrimary, modifier = Modifier.size(24.dp))
                            }
                            Surface(
                                onClick = onToggleClipPlayPause,
                                shape = CircleShape,
                                color = if (glass.isAmoled) Color.Black else neon.primary,
                                border = if (glass.isAmoled) BorderStroke(1.2.dp, Color.White) else null,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (clipState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play or Pause",
                                        tint = if (glass.isAmoled) Color.White else glass.onAccent,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            IconButton(onClick = { onSeekClipBy(10_000L) }) {
                                Icon(Icons.Default.Forward10, contentDescription = "Forward 10s", tint = glass.textPrimary, modifier = Modifier.size(24.dp))
                            }
                            OutlinedButton(
                                onClick = onResumeLiveRadio,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, neon.secondary)
                            ) {
                                Icon(Icons.Default.Radio, contentDescription = null, tint = neon.secondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Live", color = glass.textPrimary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Saved Recordings List
        item(key = "recordings_header") {
            LiquidGlassSectionHeader(
                title = "Saved Recordings (${uiState.recordings.size})",
                modifier = Modifier.scrollItemFluidMotion(listState, recHeaderIdx)
            )
        }

        if (uiState.recordings.isEmpty()) {
            item(key = "recordings_empty") {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.scrollItemFluidMotion(listState, recHeaderIdx + 1)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = neon.primary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "No recordings yet. Use the Live Recorder above to capture radio.",
                            color = glass.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            itemsIndexed(uiState.recordings, key = { _, it -> "clip_${it.id}" }) { idx, clip ->
                val isPlayingThisClip = uiState.clipPlayback.activeClipId == clip.id && uiState.clipPlayback.isPlaying
                LiquidGlassSurface(
                    isHighlighted = uiState.clipPlayback.activeClipId == clip.id,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.scrollItemFluidMotion(listState, recHeaderIdx + 1 + idx)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = {
                                if (uiState.clipPlayback.activeClipId == clip.id) onToggleClipPlayPause()
                                else onPlayRecording(clip)
                            },
                            shape = CircleShape,
                            color = if (glass.isAmoled) Color.Black else neon.primary.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, neon.primary),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlayingThisClip) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play Recording",
                                    tint = neon.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = clip.title,
                                color = glass.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatSeconds((clip.durationMs / 1000L).toInt())} • ${NetworkUsageHelper.formatBytes(clip.fileSizeBytes)}",
                                color = glass.textSecondary,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.5.sp
                            )
                        }
                        IconButton(onClick = { clipToRename = clip }) {
                            Icon(Icons.Default.Edit, contentDescription = "Rename", tint = glass.textSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onShareRecording(clip) }) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = neon.primary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDeleteRecording(clip) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = recAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddAlarmDialog && uiState.stations.isNotEmpty()) {
        AddRadioAlarmDialog(
            stations = uiState.stations,
            defaultStation = uiState.playback.activeStation ?: uiState.stations.first(),
            onDismiss = { showAddAlarmDialog = false },
            onSave = { station, hour, minute, mask, label ->
                onAddAlarm(station, hour, minute, mask, label)
                showAddAlarmDialog = false
            }
        )
    }

    if (showAddAutoRecordDialog && uiState.stations.isNotEmpty()) {
        AddScheduledRecordingDialog(
            stations = uiState.stations,
            defaultStation = uiState.playback.activeStation ?: uiState.stations.first(),
            onDismiss = { showAddAutoRecordDialog = false },
            onSave = { station, hour, minute, durMin, mask, label ->
                onAddScheduledRecording(station, hour, minute, durMin, mask, label)
                showAddAutoRecordDialog = false
            }
        )
    }

    clipToRename?.let { clip ->
        var newName by remember(clip.id) { mutableStateOf(clip.title) }
        AlertDialog(
            onDismissRequest = { clipToRename = null },
            containerColor = glass.dialogSurface,
            title = { Text("Rename Recording", color = glass.textPrimary) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    label = { Text("Clip Title") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRenameRecording(clip, newName)
                    clipToRename = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { clipToRename = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddRadioAlarmDialog(
    stations: List<StationEntity>,
    defaultStation: StationEntity,
    onDismiss: () -> Unit,
    onSave: (StationEntity, Int, Int, Int, String) -> Unit
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val timeState = rememberTimePickerState(initialHour = 5, initialMinute = 0, is24Hour = false)
    var selectedStation by remember { mutableStateOf(defaultStation) }
    var daysMask by remember { mutableIntStateOf(0b1111111) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = glass.dialogSurface,
        title = {
            Text("New Radio Alarm", color = glass.textPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TimePicker(state = timeState)
                Text("Station:", color = glass.textSecondary, fontSize = 12.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    stations.take(12).forEach { station ->
                        val selected = selectedStation.id == station.id
                        FilterChip(
                            selected = selected,
                            onClick = { selectedStation = station },
                            label = { Text(station.nameSinhala, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = neon.primary.copy(alpha = 0.25f),
                                selectedLabelColor = glass.textPrimary
                            )
                        )
                    }
                }
                Text("Repeat Days:", color = glass.textSecondary, fontSize = 12.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    dayLabels.forEachIndexed { idx, label ->
                        val active = (daysMask and (1 shl idx)) != 0
                        FilterChip(
                            selected = active,
                            onClick = { daysMask = daysMask xor (1 shl idx) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(selectedStation, timeState.hour, timeState.minute, daysMask, "Morning Radio Alarm")
                },
                colors = ButtonDefaults.buttonColors(containerColor = neon.primary, contentColor = glass.onAccent)
            ) {
                Text("Save Alarm", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = glass.textSecondary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddScheduledRecordingDialog(
    stations: List<StationEntity>,
    defaultStation: StationEntity,
    onDismiss: () -> Unit,
    onSave: (StationEntity, Int, Int, Int, Int, String) -> Unit
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val timeState = rememberTimePickerState(initialHour = 5, initialMinute = 0, is24Hour = false)
    var selectedStation by remember { mutableStateOf(defaultStation) }
    var durationMinutes by remember { mutableIntStateOf(30) }
    var daysMask by remember { mutableIntStateOf(0b1111111) }
    var label by remember { mutableStateOf("Daily Dhamma / Program") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = glass.dialogSurface,
        title = {
            Text("Schedule Auto-Recording", color = glass.textPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TimePicker(state = timeState)
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    singleLine = true,
                    label = { Text("Recording Label") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Duration:", color = glass.textSecondary, fontSize = 12.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(15, 30, 45, 60, 90, 120).forEach { mins ->
                        FilterChip(
                            selected = durationMinutes == mins,
                            onClick = { durationMinutes = mins },
                            label = { Text("${mins}m", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp) }
                        )
                    }
                }
                Text("Station:", color = glass.textSecondary, fontSize = 12.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    stations.take(12).forEach { station ->
                        val selected = selectedStation.id == station.id
                        FilterChip(
                            selected = selected,
                            onClick = { selectedStation = station },
                            label = { Text(station.nameSinhala, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = neon.primary.copy(alpha = 0.25f),
                                selectedLabelColor = glass.textPrimary
                            )
                        )
                    }
                }
                Text("Repeat Days:", color = glass.textSecondary, fontSize = 12.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    dayLabels.forEachIndexed { idx, dLabel ->
                        val active = (daysMask and (1 shl idx)) != 0
                        FilterChip(
                            selected = active,
                            onClick = { daysMask = daysMask xor (1 shl idx) },
                            label = { Text(dLabel, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(selectedStation, timeState.hour, timeState.minute, durationMinutes, daysMask, label)
                },
                colors = ButtonDefaults.buttonColors(containerColor = LiveRed, contentColor = Color.White)
            ) {
                Text("Schedule Rec", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = glass.textSecondary)
            }
        }
    )
}

fun formatSeconds(sec: Int): String {
    val safe = sec.coerceAtLeast(0)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s)
    else String.format("%02d:%02d", m, s)
}

private fun formatRepeatDays(mask: Int): String {
    if (mask == 0) return "One-time"
    if (mask == 0b1111111) return "Every day"
    val days = dayLabels.filterIndexed { index, _ -> (mask and (1 shl index)) != 0 }
    return days.joinToString(", ")
}
