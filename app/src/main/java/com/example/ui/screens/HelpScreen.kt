package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.bouncePressScale
import com.example.ui.components.scrollItemFluidMotion
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalNeonPalette

private data class HelpGuideItem(
    val id: String,
    val icon: ImageVector,
    val titleEn: String,
    val bodyEn: String,
    val titleSi: String,
    val bodySi: String
)

private val helpGuides = listOf(
    HelpGuideItem(
        id = "listen",
        icon = Icons.Default.Radio,
        titleEn = "Playing & Mini-Player",
        bodyEn = "Tap any station card to start live streaming. Swipe the mini-player left or right to skip stations, or tap it to open the full player.",
        titleSi = "රේඩියෝ ඇසීම & Mini-Player",
        bodySi = "ඕනෑම නාලිකාවක් මත tap කරන්න. Mini-player එක වමට හෝ දකුණට swipe කර නාලිකා මාරු කරන්න. Tap කර full player විවෘත කරන්න."
    ),
    HelpGuideItem(
        id = "refresh",
        icon = Icons.Default.Refresh,
        titleEn = "Missing or Offline Channels",
        bodyEn = "Tap the Refresh icon at the top to sync working live stream URLs from the global directory. Only playable stations are displayed.",
        titleSi = "වැඩ නොකරන / URL නැති නාලිකා",
        bodySi = "ඉහළින් ඇති Refresh බොත්තම ඔබා නවතම live stream links sync කරගන්න. වැඩ කරන URL ඇති නාලිකා පමණක් ලැයිස්තුවේ පෙන්වයි."
    ),
    HelpGuideItem(
        id = "add_custom",
        icon = Icons.Default.Add,
        titleEn = "Add Custom Stream URL",
        bodyEn = "Tap '+' in the top bar to add any http:// or https:// MP3, AAC, or HLS (.m3u8) radio stream with a custom name and gallery logo.",
        titleSi = "Custom URL නාලිකාවක් එක් කිරීම",
        bodySi = "ඉහළ '+' බොත්තම ඔබා ඕනෑම MP3, AAC හෝ .m3u8 live radio link එකක් නම සහ logo එකක් සමඟ එක් කළ හැක."
    ),
    HelpGuideItem(
        id = "reorder",
        icon = Icons.Default.SwapVert,
        titleEn = "Reorder & Custom Logos",
        bodyEn = "Tap the Order icon (up/down arrows) to rearrange station positions or replace any station's icon with a photo from your gallery.",
        titleSi = "නාලිකා පිළිවෙල & Logo මාරු කිරීම",
        bodySi = "ඉහළ ඇති ඊතල (Order) බොත්තම ඔබා නාලිකා උඩට/පහළට ගෙනයාමට හෝ gallery එකෙන් logo මාරු කිරීමට පුළුවන්."
    ),
    HelpGuideItem(
        id = "layouts",
        icon = Icons.Default.GridView,
        titleEn = "Layout Modes (1x to 5x)",
        bodyEn = "Tap the grid icon at the top or choose in Settings to switch between 1-column list, 2x, 3x, 4x, or 5x mini-logo grid views.",
        titleSi = "නාලිකා පෙනුම (1x - 5x)",
        bodySi = "ඉහළ ඇති grid බොත්තමෙන් හෝ Settings තුළින් 1x list, 2x, 3x, 4x හෝ 5x logo grid ක්‍රමයකට මාරු වෙන්න."
    ),
    HelpGuideItem(
        id = "record",
        icon = Icons.Default.RadioButtonChecked,
        titleEn = "Live Recording & Local MP3",
        bodyEn = "Tap the Record dot in the player to save live audio straight to Downloads/Radio. Open the Timers tab to play recordings or import local MP3 files.",
        titleSi = "Live Record & Local MP3",
        bodySi = "Player එකේ රතු Record බොත්තමෙන් සජීවී ශබ්දය Downloads/Radio folder එකට save වේ. Timers tab එකෙන් ඒවා සහ local MP3 ඇසිය හැක."
    ),
    HelpGuideItem(
        id = "timers",
        icon = Icons.Default.Alarm,
        titleEn = "Sleep Timer, Alarms & Poya",
        bodyEn = "Set custom hours/minutes sleep timers with smooth fade-out, schedule wake-up radio alarms, auto-record Dhamma programs, and view Sri Lanka Poya dates.",
        titleSi = "Sleep Timer, Alarm & පෝය",
        bodySi = "Timers tab එකෙන් Sleep Timer, උදෑසන radio alarms, ස්වයංක්‍රීය recording සහ පෝය ධර්ම වැඩසටහන් කාලසටහන සකසා ගත හැක."
    ),
    HelpGuideItem(
        id = "fx",
        icon = Icons.Default.Equalizer,
        titleEn = "Equalizer & Audio FX",
        bodyEn = "Use the FX tab to toggle the 5-band equalizer, presets, deep bass boost, 3D stereo virtualizer, loudness gain, and master volume.",
        titleSi = "Equalizer & Audio FX",
        bodySi = "FX tab එකෙන් 5-band EQ, bass boost, 3D stereo virtualizer, loudness gain සහ master volume පාලනය කළ හැක."
    ),
    HelpGuideItem(
        id = "lockscreen",
        icon = Icons.Default.Lock,
        titleEn = "Lockscreen Controls",
        bodyEn = "Turn on Lockscreen Controls from the quick button or Settings (allow notifications on Android 13+) to control playback without unlocking.",
        titleSi = "Lockscreen Controls",
        bodySi = "Lockscreen බොත්තම හෝ Settings මඟින් ON කර (Android 13+ notification අවසරය දෙන්න) screen lock තත්වයේදීම play/pause/skip කරන්න."
    ),
    HelpGuideItem(
        id = "data",
        icon = Icons.Default.DataSaverOn,
        titleEn = "Data Saver & MB/GB Auto-Stop",
        bodyEn = "In Settings, enable Low Data Mode to prefer lighter streams, Wi-Fi Only to block mobile data, or a custom MB/GB auto-stop limit.",
        titleSi = "Data Saver & MB/GB Limit",
        bodySi = "Settings වලින් Low Data Mode, Wi-Fi Only, හෝ නියමිත MB/GB ප්‍රමාණයකින් radio නවතින Auto-Stop Limit සකසන්න."
    ),
    HelpGuideItem(
        id = "battery",
        icon = Icons.Default.BatteryChargingFull,
        titleEn = "Stop Auto-Closing in Background",
        bodyEn = "Set DXCRADIO battery usage to Unrestricted in Settings so Android never stops playback or alarms when the screen turns off.",
        titleSi = "Background එකේ නැවතීම වැළැක්වීම",
        bodySi = "Screen off වූ විට radio හෝ alarm නැවතීමට නම් Settings වලින් DXCRADIO battery usage 'Unrestricted' කරන්න."
    )
)

@Composable
fun HelpScreen(
    language: AppLanguage,
    bottomContentPadding: Dp,
    showBackButton: Boolean = false,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val neon = LocalNeonPalette.current
    val glass = LocalGlassColors.current
    val isSinhala = language == AppLanguage.SINHALA
    val listState = rememberLazyListState()
    var expandedId by remember { mutableStateOf<String?>("listen") }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 10.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("help_screen_list")
    ) {
        item(key = "help_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
                    .scrollItemFluidMotion(listState, 0)
            ) {
                if (showBackButton && onBack != null) {
                    val backIx = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onBack,
                        interactionSource = backIx,
                        modifier = Modifier
                            .bouncePressScale(backIx, 0.86f)
                            .testTag("help_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = glass.textPrimary
                        )
                    }
                }
                Text(
                    text = if (isSinhala) "උදව්" else "Help",
                    style = MaterialTheme.typography.headlineMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        itemsIndexed(helpGuides, key = { _, item -> item.id }) { index, item ->
            val isExpanded = expandedId == item.id
            LiquidGlassSurface(
                isHighlighted = isExpanded,
                shape = RoundedCornerShape(18.dp),
                onClick = {
                    expandedId = if (isExpanded) null else item.id
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .scrollItemFluidMotion(listState, index + 1)
                    .testTag("help_item_${item.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (isExpanded) neon.primary else glass.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isSinhala) item.titleSi else item.titleEn,
                            color = glass.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = glass.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(tween(160)),
                        exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isSinhala) item.bodySi else item.bodyEn,
                                color = glass.textSecondary,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
