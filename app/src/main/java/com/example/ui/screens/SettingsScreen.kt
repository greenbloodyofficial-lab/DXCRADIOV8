package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HeadsetOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.NeonThemePreset
import com.example.data.model.StationLayoutMode
import com.example.player.NetworkUsageHelper
import com.example.ui.RadioMainUiState
import com.example.ui.components.LiquidGlassSectionHeader
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.StationLayoutSegmentedBar
import com.example.ui.components.bouncePressScale
import com.example.ui.components.scrollItemFluidMotion
import com.example.ui.theme.BufferingAmber
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.data.model.AnimationLimitMode
import com.example.ui.theme.LocalAnimationPolicy
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.SuccessGreen

@Composable
fun SettingsScreen(
    uiState: RadioMainUiState,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectAnimationLimitMode: (AnimationLimitMode) -> Unit,
    onSelectNeonTheme: (NeonThemePreset) -> Unit,
    onToggleVisualizer: (Boolean) -> Unit,
    onSelectLayoutMode: (StationLayoutMode) -> Unit,
    onToggleLockscreenControls: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleAutoReconnect: (Boolean) -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onToggleAutoPauseNoisy: (Boolean) -> Unit,
    onSetDataLimit: (enabled: Boolean, value: Int, unitMb: Boolean) -> Unit,
    onSetLowDataMode: (Boolean) -> Unit,
    onResetDataUsage: () -> Unit,
    onToggleCarMode: (Boolean) -> Unit,
    onSyncDirectory: () -> Unit,
    onOpenAddCustomDialog: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenTimers: () -> Unit,
    onOpenDhammaSchedule: () -> Unit,
    onOpenMediaFolders: () -> Unit,
    onOpenHelp: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val strings = LocalAppStrings.current
    val animationPolicy = LocalAnimationPolicy.current
    val prefs = uiState.preferences
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val listState = rememberLazyListState()

    var limitValueText by remember { mutableStateOf(prefs.dataLimitValue.toString()) }
    var limitUnitMb by remember { mutableStateOf(prefs.dataLimitUnitMb) }

    LaunchedEffect(prefs.dataLimitValue, prefs.dataLimitUnitMb) {
        limitValueText = prefs.dataLimitValue.toString()
        limitUnitMb = prefs.dataLimitUnitMb
    }

    var isBatteryUnrestricted by remember {
        mutableStateOf(
            context.getSystemService(PowerManager::class.java)
                ?.isIgnoringBatteryOptimizations(context.packageName) == true
        )
    }
    var areNotificationsEnabled by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isBatteryUnrestricted = context.getSystemService(PowerManager::class.java)
                    ?.isIgnoringBatteryOptimizations(context.packageName) == true
                areNotificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        areNotificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (granted) {
            onToggleLockscreenControls(true)
        }
    }

    val handleLockscreenSwitch: (Boolean) -> Unit = { enabled ->
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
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
            onToggleLockscreenControls(enabled)
        }
    }

    val openUrl: (String) -> Unit = { url ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    val openBatteryOptimizationSettings: () -> Unit = {
        val primary = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val fallback = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(primary) }.onFailure {
            runCatching { context.startActivity(fallback) }
        }
    }

    val openAppDetailsSettings: () -> Unit = {
        runCatching {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    val openNotificationSettings: () -> Unit = {
        runCatching {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        }
    }

    val itemMotionSpec = spring<androidx.compose.ui.unit.IntOffset>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 10.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // 0: Header
        item(key = "settings_header") {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 0)
            )
        }

        // 1: Brand Identity Card + Official YouTube & Website Links
        item(key = "brand_identity_card") {
            LiquidGlassSurface(
                isHighlighted = true,
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 1)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_dxcradio_logo),
                            contentDescription = "DXCRADIO Liquid Glass Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = 1.2.dp,
                                    brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), neon.primary)),
                                    shape = RoundedCornerShape(16.dp)
                                )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Image(
                            painter = painterResource(id = R.drawable.img_dxcflix_main_logo),
                            contentDescription = "DXCFLIX Studio Main Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DXCRADIO",
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Powered by DXCFLIX STUDIO",
                                color = neon.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Sri Lanka Sinhala & Buddhist Live",
                                color = glass.textSecondary,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val ytInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = { openUrl("https://www.youtube.com/@dxcflixstuio") },
                            interactionSource = ytInteraction,
                            shape = CircleShape,
                            border = BorderStroke(1.2.dp, Color(0xFFFF2D55).copy(alpha = 0.85f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(ytInteraction, 0.93f)
                                .testTag("settings_youtube_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircleFilled,
                                contentDescription = "YouTube Channel",
                                tint = Color(0xFFFF2D55),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "YouTube",
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        val webInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = { openUrl("https://dxcflixstudio.blogspot.com") },
                            interactionSource = webInteraction,
                            shape = CircleShape,
                            border = BorderStroke(1.2.dp, neon.primary.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(webInteraction, 0.93f)
                                .testTag("settings_website_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = "Website",
                                tint = neon.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Website",
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Text(
                        text = "@dxcflixstuio  •  dxcflixstudio.blogspot.com",
                        color = glass.textMuted,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // 1.5: Language (EN / SI) + Enable to Lockscreen Controls Card
        item(key = "language_and_lockscreen_card") {
            LiquidGlassSurface(
                isHighlighted = true,
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 2)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiquidGlassSectionHeader(
                        title = strings.languageSectionTitle,
                        subtitle = strings.languageSectionSubtitle
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = prefs.appLanguage == lang
                            val chipIx = remember { MutableInteractionSource() }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLanguage(lang) },
                                interactionSource = chipIx,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = lang.displayLabel,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = glass.chipContainer,
                                    labelColor = glass.textSecondary,
                                    iconColor = glass.textSecondary,
                                    selectedContainerColor = neon.primary.copy(alpha = if (glass.isAmoled) 0.16f else 0.24f),
                                    selectedLabelColor = glass.textPrimary,
                                    selectedLeadingIconColor = neon.primary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = glass.rimSoft,
                                    selectedBorderColor = neon.primary
                                ),
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .bouncePressScale(chipIx, 0.94f)
                                    .testTag("settings_lang_${lang.code.lowercase()}")
                            )
                        }
                    }

                    SettingsToggleRow(
                        icon = if (prefs.lockscreenControlsEnabled) Icons.Default.LockOpen else Icons.Default.Lock,
                        iconTint = if (prefs.lockscreenControlsEnabled) SuccessGreen else neon.primary,
                        title = strings.lockscreenToggleTitle,
                        subtitle = if (prefs.lockscreenControlsEnabled) {
                            strings.lockscreenToggleSubtitleOn
                        } else {
                            strings.lockscreenToggleSubtitleOff
                        },
                        checked = prefs.lockscreenControlsEnabled,
                        onCheckedChange = handleLockscreenSwitch,
                        tag = "settings_lockscreen_switch"
                    )

                    if (!areNotificationsEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val notifPermIx = remember { MutableInteractionSource() }
                        Button(
                            onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            interactionSource = notifPermIx,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = neon.primary,
                                contentColor = glass.onAccent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(notifPermIx, 0.94f)
                                .testTag("settings_lockscreen_permission_button")
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.lockscreenPermissionBtn, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 2: Data Usage, Custom MB/GB Auto-Stop Limit & Low Data Mode Card
        item(key = "data_usage_limit_card") {
            LiquidGlassSurface(
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 3)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassSectionHeader(title = "Data & Limits")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.DataUsage, contentDescription = null, tint = neon.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Streaming Data Counter", color = glass.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    text = "Session: ${NetworkUsageHelper.formatBytes(uiState.playback.sessionDataBytes)} • Total: ${NetworkUsageHelper.formatBytes(prefs.totalDataBytesUsed)}",
                                    color = neon.primary,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        val resetInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = onResetDataUsage,
                            interactionSource = resetInteraction,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, neon.secondary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(resetInteraction, 0.92f)
                                .testTag("settings_reset_data_button")
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, tint = neon.secondary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", color = glass.textPrimary, fontSize = 11.sp)
                        }
                    }

                    if (prefs.dataLimitEnabled && prefs.dataLimitBytes > 0L) {
                        val used = uiState.playback.sessionDataBytes.coerceAtLeast(0L)
                        val fraction = (used.toFloat() / prefs.dataLimitBytes.toFloat()).coerceIn(0f, 1f)
                        val unitStr = if (prefs.dataLimitUnitMb) "MB" else "GB"
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Limit Progress",
                                    color = glass.textSecondary,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "${NetworkUsageHelper.formatBytes(used)} / ${prefs.dataLimitValue} $unitStr",
                                    color = if (fraction >= 0.9f) BufferingAmber else neon.primary,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            LinearProgressIndicator(
                                progress = { fraction },
                                color = if (fraction >= 0.9f) BufferingAmber else neon.primary,
                                trackColor = glass.sliderTrackInactive,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }

                    SettingsToggleRow(
                        icon = Icons.Default.Speed,
                        iconTint = neon.primary,
                        title = "Data Auto-Stop",
                        subtitle = "",
                        checked = prefs.dataLimitEnabled,
                        onCheckedChange = { enabled ->
                            val parsed = limitValueText.toIntOrNull()?.coerceAtLeast(1)
                                ?: prefs.dataLimitValue.coerceAtLeast(1)
                            onSetDataLimit(enabled, parsed, limitUnitMb)
                        },
                        tag = "settings_data_limit_switch"
                    )

                    AnimatedVisibility(
                        visible = prefs.dataLimitEnabled,
                        enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                        exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(glass.chipContainer)
                                .border(1.dp, glass.rimSoft, RoundedCornerShape(16.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = limitValueText,
                                    onValueChange = { raw ->
                                        val digits = raw.filter { it.isDigit() }.take(6)
                                        limitValueText = digits
                                    },
                                    label = { Text("Amount (1+)", fontSize = 11.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(14.dp),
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
                                        .weight(1f)
                                        .testTag("settings_data_limit_input")
                                )

                                val mbInteraction = remember { MutableInteractionSource() }
                                FilterChip(
                                    selected = limitUnitMb,
                                    onClick = {
                                        limitUnitMb = true
                                        val parsed = limitValueText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                        limitValueText = parsed.toString()
                                        onSetDataLimit(true, parsed, true)
                                    },
                                    interactionSource = mbInteraction,
                                    label = { Text("MB", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = glass.chipContainer,
                                        labelColor = glass.textSecondary,
                                        selectedContainerColor = neon.primary.copy(alpha = if (glass.isAmoled) 0.16f else 0.24f),
                                        selectedLabelColor = glass.textPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = limitUnitMb,
                                        borderColor = glass.rimSoft,
                                        selectedBorderColor = neon.primary
                                    ),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .bouncePressScale(mbInteraction, 0.90f)
                                        .testTag("limit_unit_mb")
                                )

                                val gbInteraction = remember { MutableInteractionSource() }
                                FilterChip(
                                    selected = !limitUnitMb,
                                    onClick = {
                                        limitUnitMb = false
                                        val parsed = limitValueText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                        limitValueText = parsed.toString()
                                        onSetDataLimit(true, parsed, false)
                                    },
                                    interactionSource = gbInteraction,
                                    label = { Text("GB", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = glass.chipContainer,
                                        labelColor = glass.textSecondary,
                                        selectedContainerColor = neon.secondary.copy(alpha = if (glass.isAmoled) 0.16f else 0.24f),
                                        selectedLabelColor = glass.textPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = !limitUnitMb,
                                        borderColor = glass.rimSoft,
                                        selectedBorderColor = neon.secondary
                                    ),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .bouncePressScale(gbInteraction, 0.90f)
                                        .testTag("limit_unit_gb")
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val presets = listOf(
                                    Triple(50, true, "50 MB"),
                                    Triple(100, true, "100 MB"),
                                    Triple(500, true, "500 MB"),
                                    Triple(1, false, "1 GB"),
                                    Triple(2, false, "2 GB")
                                )
                                presets.forEach { (presetVal, presetIsMb, label) ->
                                    val pInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = {
                                            limitValueText = presetVal.toString()
                                            limitUnitMb = presetIsMb
                                            onSetDataLimit(true, presetVal, presetIsMb)
                                        },
                                        interactionSource = pInteraction,
                                        shape = CircleShape,
                                        color = glass.chipContainer,
                                        border = BorderStroke(1.dp, neon.primary.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .bouncePressScale(pInteraction, 0.92f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                            Text(label, color = glass.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }

                            val applyInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    val parsed = (limitValueText.toIntOrNull() ?: 1).coerceAtLeast(1)
                                    limitValueText = parsed.toString()
                                    onSetDataLimit(true, parsed, limitUnitMb)
                                },
                                interactionSource = applyInteraction,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = neon.primary,
                                    contentColor = glass.onAccent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .bouncePressScale(applyInteraction, 0.95f)
                                    .testTag("settings_apply_data_limit_button")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                val previewVal = (limitValueText.toIntOrNull() ?: 1).coerceAtLeast(1)
                                val previewUnit = if (limitUnitMb) "MB" else "GB"
                                Text("Set Auto-Stop Limit ($previewVal $previewUnit)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    SettingsToggleRow(
                        icon = Icons.Default.DataSaverOn,
                        iconTint = SuccessGreen,
                        title = "Data Saver (Max)",
                        subtitle = if (prefs.lowDataMode) "Low bitrate • tight buffer • no remote art" else "",
                        checked = prefs.lowDataMode,
                        onCheckedChange = onSetLowDataMode,
                        tag = "settings_low_data_switch"
                    )

                    SettingsToggleRow(
                        icon = Icons.Default.Wifi,
                        iconTint = neon.primary,
                        title = "Wi-Fi Only",
                        subtitle = "",
                        checked = prefs.wifiOnlyStreaming,
                        onCheckedChange = onToggleWifiOnly,
                        tag = "settings_wifi_only_switch"
                    )

                    SettingsToggleRow(
                        icon = Icons.Default.HeadsetOff,
                        iconTint = neon.secondary,
                        title = "Pause on Unplug",
                        subtitle = "",
                        checked = prefs.autoPauseOnCallAndNoisy,
                        onCheckedChange = onToggleAutoPauseNoisy,
                        tag = "settings_noisy_pause_switch"
                    )
                }
            }
        }

        // 3: Background & Battery Optimization Permission Card
        item(key = "battery_permission_card") {
            LiquidGlassSurface(
                isHighlighted = !isBatteryUnrestricted,
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 4)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassSectionHeader(title = "Background & Battery")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusChipBadge(
                            icon = Icons.Default.BatteryChargingFull,
                            label = if (isBatteryUnrestricted) "Battery: OK ✓" else "Battery: Limited",
                            accent = if (isBatteryUnrestricted) SuccessGreen else BufferingAmber,
                            modifier = Modifier.weight(1f)
                        )
                        StatusChipBadge(
                            icon = Icons.Default.NotificationsActive,
                            label = if (areNotificationsEnabled) "Alerts: OK ✓" else "Alerts: Off",
                            accent = if (areNotificationsEnabled) SuccessGreen else BufferingAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    val batteryBtnInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = openBatteryOptimizationSettings,
                        interactionSource = batteryBtnInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBatteryUnrestricted) neon.secondary else neon.primary,
                            contentColor = glass.onAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .bouncePressScale(batteryBtnInteraction, 0.94f)
                            .testTag("settings_battery_allow_button")
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBatteryUnrestricted) "Review Battery Optimization" else "Allow Unrestricted Battery",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val detailsInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = openAppDetailsSettings,
                            interactionSource = detailsInteraction,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, neon.primary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(detailsInteraction, 0.93f)
                                .testTag("settings_app_details_button")
                        ) {
                            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = neon.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("App Permissions", color = glass.textPrimary, fontSize = 11.sp)
                        }

                        val notifInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = openNotificationSettings,
                            interactionSource = notifInteraction,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, neon.secondary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(notifInteraction, 0.93f)
                                .testTag("settings_notif_settings_button")
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = neon.secondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Notifications", color = glass.textPrimary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // 4: Theme Mode (System / Light / Dark / Full AMOLED) + Accent Sub-Themes
        item(key = "neon_theme_selector_card") {
            val isSi = prefs.appLanguage == AppLanguage.SINHALA
            LiquidGlassSurface(
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 5)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = neon.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSi) "Theme Mode" else "Theme Mode",
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 4 Main Modes: System, Light, Dark, Full AMOLED
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.chunked(2).forEach { rowModes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowModes.forEach { mode ->
                                    val selected = prefs.appThemeMode == mode
                                    LiquidGlassSurface(
                                        isHighlighted = selected,
                                        shape = RoundedCornerShape(16.dp),
                                        onClick = { onSelectThemeMode(mode) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("theme_mode_${mode.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (isSi) mode.titleSi else mode.titleEn,
                                                    color = if (selected) neon.primary else glass.textPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                                Text(
                                                    text = if (isSi) mode.subtitleSi else mode.subtitleEn,
                                                    color = glass.textMuted,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = neon.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (isSi) "අනු Accent Themes" else "Accent Sub-Themes",
                        color = glass.textSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeonThemePreset.entries.forEach { preset ->
                            val selected = prefs.neonTheme == preset
                            val primaryColor = Color(preset.primaryHex)
                            val secondaryColor = Color(preset.secondaryHex)

                            LiquidGlassSurface(
                                isHighlighted = selected,
                                shape = RoundedCornerShape(18.dp),
                                onClick = { onSelectNeonTheme(preset) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("theme_option_${preset.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(primaryColor, secondaryColor)
                                                )
                                            )
                                            .border(
                                                width = 1.5.dp,
                                                color = Color.White.copy(alpha = 0.65f),
                                                shape = CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.title,
                                            color = glass.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = preset.subtitle,
                                            color = glass.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = primaryColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5: Player & Display Toggles
        item(key = "player_display_card") {
            LiquidGlassSurface(
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 6)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassSectionHeader(title = "Playback & Display")

                    SettingsToggleRow(
                        icon = Icons.Default.GraphicEq,
                        iconTint = neon.primary,
                        title = "Spectrum",
                        subtitle = "",
                        checked = prefs.visualizerEnabled,
                        onCheckedChange = onToggleVisualizer,
                        tag = "settings_visualizer_switch"
                    )

                    // Animation Limit (Full / Lite / Off + Android system reduced-motion indicator)
                    val isSiAnim = prefs.appLanguage == AppLanguage.SINHALA
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = neon.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isSiAnim) "Animation Limit" else "Animation Limit",
                                    color = glass.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (animationPolicy.systemReducedMotion) {
                                        if (isSiAnim) "System reduced motion active (Off)" else "System reduced motion active (Off)"
                                    } else {
                                        if (isSiAnim) prefs.animationLimitMode.subtitleSi else prefs.animationLimitMode.subtitleEn
                                    },
                                    color = if (animationPolicy.systemReducedMotion) BufferingAmber else glass.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnimationLimitMode.entries.forEach { mode ->
                                val selected = prefs.animationLimitMode == mode
                                val chipIx = remember { MutableInteractionSource() }
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectAnimationLimitMode(mode) },
                                    interactionSource = chipIx,
                                    label = {
                                        Text(
                                            text = if (isSiAnim) mode.titleSi else mode.titleEn,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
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
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .bouncePressScale(chipIx, 0.93f)
                                        .testTag("settings_anim_limit_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.GridView, contentDescription = null, tint = neon.secondary, modifier = Modifier.size(20.dp))
                            Text(strings.layoutSectionTitle, color = glass.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                        StationLayoutSegmentedBar(
                            currentMode = prefs.stationLayoutMode,
                            onSelectMode = onSelectLayoutMode,
                            testTagPrefix = "settings_layout"
                        )
                    }

                    SettingsToggleRow(
                        icon = Icons.Default.Sync,
                        iconTint = neon.primary,
                        title = "Auto-Reconnect",
                        subtitle = "",
                        checked = prefs.autoReconnect,
                        onCheckedChange = onToggleAutoReconnect,
                        tag = "settings_auto_reconnect_switch"
                    )

                    SettingsToggleRow(
                        icon = Icons.Default.DirectionsCar,
                        iconTint = neon.secondary,
                        title = "Car Mode",
                        subtitle = "",
                        checked = prefs.carModeDefault,
                        onCheckedChange = onToggleCarMode,
                        tag = "car_mode_switch"
                    )
                }
            }
        }

        // 6: Quick Tools & Channel Management
        item(key = "channel_tools_card") {
            LiquidGlassSurface(
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 7)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    LiquidGlassSectionHeader(title = "Channels & Tools")
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val syncInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onSyncDirectory,
                            enabled = !uiState.isSyncingDirectory,
                            interactionSource = syncInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = neon.primary,
                                contentColor = glass.onAccent
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(syncInteraction, 0.93f)
                                .testTag("settings_sync_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.isSyncingDirectory) "Syncing..." else "Sync Channels",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        val addInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = onOpenAddCustomDialog,
                            interactionSource = addInteraction,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, neon.secondary),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(addInteraction, 0.93f)
                                .testTag("settings_add_custom_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = neon.secondary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add URL", color = glass.textPrimary, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val eqInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = onOpenEqualizer,
                            interactionSource = eqInteraction,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, neon.primary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(eqInteraction, 0.93f)
                                .testTag("settings_open_eq_button")
                        ) {
                            Icon(Icons.Default.Equalizer, contentDescription = null, tint = neon.primary, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Equalizer FX", color = glass.textPrimary, fontSize = 12.sp)
                        }

                        val poyaInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = onOpenDhammaSchedule,
                            interactionSource = poyaInteraction,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color(0xFFFFD60A).copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(poyaInteraction, 0.93f)
                                .testTag("settings_open_poya_button")
                        ) {
                            Icon(Icons.Default.Brightness3, contentDescription = null, tint = Color(0xFFFFD60A), modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Poya Schedule", color = glass.textPrimary, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val timersInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = onOpenTimers,
                            interactionSource = timersInteraction,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, neon.secondary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .bouncePressScale(timersInteraction, 0.93f)
                                .testTag("settings_open_timers_button")
                        ) {
                            Icon(Icons.Default.Bedtime, contentDescription = null, tint = neon.secondary, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Timers & Local Audio", color = glass.textPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 7: Media Access Folders (VLC-style in-app multi-folder selector)
        item(key = "media_access_folders_card") {
            val isSi = prefs.appLanguage == AppLanguage.SINHALA
            LiquidGlassSurface(
                isHighlighted = prefs.selectedMediaFolders.isNotEmpty(),
                onClick = onOpenMediaFolders,
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 8)
                    .testTag("settings_media_folders_button")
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
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSi) "Media Access Folders" else "Media Access Folders",
                            color = glass.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${prefs.selectedMediaFolders.size} folder(s) • ${uiState.localTracks.size} song(s)",
                            color = glass.textSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open Media Folders",
                        tint = glass.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // 8: Storage Info
        item(key = "storage_info_card") {
            LiquidGlassSurface(
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 9)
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
                        tint = neon.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Recordings Folder", color = glass.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            text = "Downloads/Radio (${uiState.recordings.size} saved clips)",
                            color = glass.textSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // 9: Help (intentionally placed at the very bottom of Settings!)
        item(key = "settings_help_footer") {
            val isSi = prefs.appLanguage == AppLanguage.SINHALA
            LiquidGlassSurface(
                onClick = onOpenHelp,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .animateItem(placementSpec = itemMotionSpec)
                    .scrollItemFluidMotion(listState, 10)
                    .testTag("settings_open_help_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = null,
                        tint = glass.textSecondary,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isSi) "උදව් (Help)" else "Help",
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open Help",
                        tint = glass.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChipBadge(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = if (glass.isAmoled) 0.08f else 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = glass.textPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    color = glass.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        color = glass.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = glass.onAccent,
                checkedTrackColor = iconTint
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
