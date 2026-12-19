package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.MediaFolderInfo
import com.example.player.LocalMediaScanner
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalNeonPalette

/**
 * VLC-style in-app multi-folder audio picker using READ_MEDIA_AUDIO / READ_EXTERNAL_STORAGE (<=32).
 * Users toggle as many folders as they want at once without launching Android's Download Manager.
 */
@Composable
fun MediaFoldersDialog(
    hasPermission: Boolean,
    folders: List<MediaFolderInfo>,
    initiallySelected: Set<String>,
    language: AppLanguage,
    onRefreshFolders: () -> Unit,
    onSaveSelection: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    val neon = LocalNeonPalette.current
    val isSi = language == AppLanguage.SINHALA

    var draftSelection by remember(initiallySelected) {
        mutableStateOf(initiallySelected)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onRefreshFolders()
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission && folders.isEmpty()) {
            onRefreshFolders()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassSurface(
            isHighlighted = true,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 580.dp)
                .testTag("media_folders_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glass.dialogSurface.copy(alpha = if (glass.isAmoled) 1f else 0.96f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = neon.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isSi) "Media Access Folders" else "Media Access Folders",
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (isSi) "${draftSelection.size} folder(s) තෝරා ඇත" else "${draftSelection.size} folder(s) selected",
                                color = glass.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(onClick = onRefreshFolders, modifier = Modifier.testTag("folders_refresh_btn")) {
                        Icon(Icons.Default.Refresh, contentDescription = "Scan Folders", tint = neon.primary)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("folders_close_btn")) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = glass.textSecondary)
                    }
                }

                if (!hasPermission) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(glass.chipContainer)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = neon.primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = if (isSi) "Audio අවසරය ලබා දෙන්න" else "Allow Audio Access",
                            color = glass.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isSi) {
                                "Storage එකේ ඇති සින්දු folders කිහිපයක්ම එකවර තෝරාගෙන play කිරීමට audio අවසරය දෙන්න."
                            } else {
                                "Grant audio permission to pick multiple music folders inside the app."
                            },
                            color = glass.textSecondary,
                            fontSize = 12.sp
                        )
                        Button(
                            onClick = {
                                permissionLauncher.launch(LocalMediaScanner.requiredPermission())
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (glass.isAmoled) Color.White else neon.primary,
                                contentColor = glass.onAccent
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("folders_grant_permission_btn")
                        ) {
                            Text(
                                text = if (isSi) "අවසරය දෙන්න" else "Grant Permission",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else if (folders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isSi) "Audio folders හමු නොවීය" else "No audio folders found on device",
                            color = glass.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                draftSelection = folders.map { it.bucketPath }.toSet()
                            },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, glass.rimBright),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("folders_select_all_btn")
                        ) {
                            Text(if (isSi) "සියල්ල" else "Select All", color = glass.textPrimary, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { draftSelection = emptySet() },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, glass.rimSoft),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("folders_clear_all_btn")
                        ) {
                            Text(if (isSi) "ඉවත්" else "Clear", color = glass.textSecondary, fontSize = 12.sp)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .heightIn(max = 310.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(folders, key = { it.bucketPath }) { folder ->
                            val isChecked = folder.bucketPath in draftSelection
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (glass.isAmoled) Color.Black else glass.chipContainer,
                                border = BorderStroke(
                                    width = if (isChecked) 1.dp else 0.7.dp,
                                    color = if (isChecked) neon.primary else glass.rimSoft
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        draftSelection = if (isChecked) {
                                            draftSelection - folder.bucketPath
                                        } else {
                                            draftSelection + folder.bucketPath
                                        }
                                    }
                                    .testTag("folder_row_${folder.displayName.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            draftSelection = if (checked) {
                                                draftSelection + folder.bucketPath
                                            } else {
                                                draftSelection - folder.bucketPath
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = neon.primary,
                                            uncheckedColor = glass.textMuted,
                                            checkmarkColor = glass.onAccent
                                        )
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = if (isChecked) neon.primary else glass.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = folder.displayName,
                                            color = glass.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = folder.bucketPath,
                                            color = glass.textMuted,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        border = BorderStroke(0.75.dp, glass.rimSoft)
                                    ) {
                                        Text(
                                            text = "${folder.trackCount}",
                                            color = neon.primary,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(if (isSi) "අවලංගු" else "Cancel", color = glass.textSecondary)
                        }
                        Button(
                            onClick = {
                                onSaveSelection(draftSelection)
                                onDismiss()
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (glass.isAmoled) Color.White else neon.primary,
                                contentColor = glass.onAccent
                            ),
                            modifier = Modifier
                                .weight(1.4f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("folders_save_btn")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSi) "සුරකින්න" else "Save Folders", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
