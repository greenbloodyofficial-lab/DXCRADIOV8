package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EqualizerPreset
import com.example.data.model.PlaybackStatus
import com.example.ui.RadioMainUiState
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiveNeonAudioVisualizer
import com.example.ui.components.bouncePressScale
import com.example.ui.components.scrollItemFluidMotion
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalNeonPalette
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

private val eqBandLabels = listOf("60Hz", "230Hz", "910Hz", "3.6k", "14k")
private val eqBandNames = listOf("Sub", "Low", "Vocal", "High", "Air")

@Composable
fun AudioFxScreen(
    uiState: RadioMainUiState,
    spectrumBarsFlow: StateFlow<List<Float>>,
    onToggleEqEnabled: (Boolean) -> Unit,
    onSelectPreset: (EqualizerPreset) -> Unit,
    onResetFlat: () -> Unit,
    onUpdateBand: (Int, Int) -> Unit,
    onUpdateBassBoost: (Int) -> Unit,
    onUpdateVirtualizer: (Int) -> Unit,
    onUpdateLoudness: (Int) -> Unit,
    onUpdateVolume: (Float) -> Unit,
    onToggleVisualizer: (Boolean) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val prefs = uiState.preferences
    val isPlaying = uiState.playback.status == PlaybackStatus.PLAYING
    val listState = rememberLazyListState()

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
        // Header
        item(key = "fx_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .scrollItemFluidMotion(listState, 0),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Audio FX",
                    style = MaterialTheme.typography.headlineMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                val resetIx = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = onResetFlat,
                    interactionSource = resetIx,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (glass.isAmoled) Color.White else neon.primary.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .bouncePressScale(resetIx, pressedScale = 0.92f)
                        .testTag("reset_eq_button")
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, tint = neon.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Reset", color = glass.textPrimary, fontSize = 12.sp)
                }
            }
        }

        // Split 2-Up Top Studio Row (Spectrum + Volume tiles — varied geometry!)
        item(key = "fx_top_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .scrollItemFluidMotion(listState, 1),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassSurface(
                    isHighlighted = isPlaying && prefs.visualizerEnabled,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.weight(1.35f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = neon.primary, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Spectrum", color = glass.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                            Switch(
                                checked = prefs.visualizerEnabled,
                                onCheckedChange = onToggleVisualizer,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = glass.onAccent,
                                    checkedTrackColor = neon.primary
                                ),
                                modifier = Modifier.testTag("visualizer_switch")
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LiveNeonAudioVisualizer(
                            barsFlow = spectrumBarsFlow,
                            isPlaying = isPlaying && prefs.visualizerEnabled,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        )
                    }
                }

                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = neon.primary, modifier = Modifier.size(18.dp))
                            Text(
                                text = "${(prefs.playerVolume * 100).roundToInt()}%",
                                color = neon.primary,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Master", color = glass.textSecondary, fontSize = 11.sp)
                        Slider(
                            value = prefs.playerVolume,
                            onValueChange = onUpdateVolume,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = neon.primary,
                                activeTrackColor = neon.primary,
                                inactiveTrackColor = glass.sliderTrackInactive
                            ),
                            modifier = Modifier.testTag("master_volume_slider")
                        )
                    }
                }
            }
        }

        // Preset Pills Strip (Compact horizontal strip outside heavy card)
        item(key = "fx_presets_strip") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .scrollItemFluidMotion(listState, 2),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EqualizerPreset.entries.filter { it != EqualizerPreset.CUSTOM }.forEach { preset ->
                    val selected = prefs.eqPreset == preset
                    val chipIx = remember { MutableInteractionSource() }
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPreset(preset) },
                        enabled = prefs.eqEnabled,
                        interactionSource = chipIx,
                        label = {
                            Text(
                                text = preset.displayName,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = glass.chipContainer,
                            labelColor = glass.textSecondary,
                            selectedContainerColor = if (glass.isAmoled) Color.Black else neon.primary.copy(alpha = 0.22f),
                            selectedLabelColor = if (glass.isAmoled) Color.White else glass.textPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = prefs.eqEnabled,
                            selected = selected,
                            borderColor = glass.rimSoft,
                            selectedBorderColor = if (glass.isAmoled) Color.White else neon.primary
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .bouncePressScale(chipIx, pressedScale = 0.92f)
                            .testTag("eq_preset_${preset.name.lowercase()}")
                    )
                }
            }
        }

        // 5-Band Equalizer Console
        item(key = "fx_eq_card") {
            LiquidGlassSurface(
                isHighlighted = prefs.eqEnabled,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.scrollItemFluidMotion(listState, 3)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Equalizer, contentDescription = null, tint = neon.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("5-Band Equalizer", color = glass.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                        Switch(
                            checked = prefs.eqEnabled,
                            onCheckedChange = onToggleEqEnabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = glass.onAccent,
                                checkedTrackColor = neon.primary
                            ),
                            modifier = Modifier.testTag("eq_master_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    eqBandLabels.forEachIndexed { index, freq ->
                        val dbVal = prefs.eqBandsDb.getOrElse(index) { 0 }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.width(48.dp)) {
                                Text(
                                    text = freq,
                                    color = if (prefs.eqEnabled) glass.textPrimary else glass.textMuted,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = eqBandNames[index],
                                    color = glass.textMuted,
                                    fontSize = 9.5.sp
                                )
                            }
                            Slider(
                                value = dbVal.toFloat(),
                                onValueChange = { onUpdateBand(index, it.roundToInt()) },
                                valueRange = -12f..12f,
                                enabled = prefs.eqEnabled,
                                colors = SliderDefaults.colors(
                                    thumbColor = neon.primary,
                                    activeTrackColor = neon.primary,
                                    inactiveTrackColor = glass.sliderTrackInactive
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("eq_band_slider_$index")
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Transparent,
                                border = BorderStroke(0.75.dp, if (prefs.eqEnabled && dbVal != 0) neon.primary.copy(alpha = 0.7f) else glass.rimSoft),
                                modifier = Modifier.width(48.dp)
                            ) {
                                Text(
                                    text = "${if (dbVal > 0) "+" else ""}$dbVal",
                                    color = if (prefs.eqEnabled) neon.primary else glass.textMuted,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Side-by-side Enhancer Duo (Bass Boost + 3D Virtualizer)
        item(key = "fx_enhancer_duo") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .scrollItemFluidMotion(listState, 4),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FxCompactEnhancerCard(
                    icon = Icons.Default.Speaker,
                    title = "Bass Boost",
                    valueLabel = "${prefs.bassBoostStrength / 10}%",
                    value = prefs.bassBoostStrength.toFloat(),
                    range = 0f..1000f,
                    enabled = prefs.eqEnabled,
                    accent = neon.secondary,
                    onChange = { onUpdateBassBoost(it.roundToInt()) },
                    tag = "bass_boost_slider",
                    modifier = Modifier.weight(1f)
                )
                FxCompactEnhancerCard(
                    icon = Icons.Default.SpatialAudioOff,
                    title = "3D Stereo",
                    valueLabel = "${prefs.virtualizerStrength / 10}%",
                    value = prefs.virtualizerStrength.toFloat(),
                    range = 0f..1000f,
                    enabled = prefs.eqEnabled,
                    accent = neon.primary,
                    onChange = { onUpdateVirtualizer(it.roundToInt()) },
                    tag = "virtualizer_slider",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Loudness Gain Bar
        item(key = "fx_loudness_bar") {
            LiquidGlassSurface(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.scrollItemFluidMotion(listState, 5)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SurroundSound, contentDescription = null, tint = neon.secondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Loudness Gain", color = glass.textPrimary, fontWeight = FontWeight.Medium, fontSize = 13.5.sp)
                        }
                        Text(
                            text = "+${prefs.loudnessGainMb / 100} dB",
                            color = neon.secondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Slider(
                        value = prefs.loudnessGainMb.toFloat(),
                        onValueChange = { onUpdateLoudness(it.roundToInt()) },
                        valueRange = 0f..1200f,
                        enabled = prefs.eqEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = neon.secondary,
                            activeTrackColor = neon.secondary,
                            inactiveTrackColor = glass.sliderTrackInactive
                        ),
                        modifier = Modifier.testTag("loudness_slider")
                    )
                }
            }
        }
    }
}

@Composable
private fun FxCompactEnhancerCard(
    icon: ImageVector,
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    accent: Color,
    onChange: (Float) -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    LiquidGlassSurface(
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Text(
                    text = valueLabel,
                    color = accent,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, color = glass.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
            Slider(
                value = value,
                onValueChange = onChange,
                valueRange = range,
                enabled = enabled,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = glass.sliderTrackInactive
                ),
                modifier = Modifier.testTag(tag)
            )
        }
    }
}
