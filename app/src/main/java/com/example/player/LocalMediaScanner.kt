package com.example.player

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import com.example.data.model.LocalAudioTrackEntity
import com.example.data.model.MediaFolderInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Queries MediaStore audio files grouped by storage folder so users can pick
 * multiple folders inside the app (VLC-style) using only audio media permission.
 */
object LocalMediaScanner {

    fun requiredPermission(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    fun hasAudioPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            requiredPermission()
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun scanAudioFolders(context: Context): List<MediaFolderInfo> = withContext(Dispatchers.IO) {
        if (!hasAudioPermission(context)) return@withContext emptyList()
        val folderCounts = linkedMapOf<String, Int>()
        val projection = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION
        ).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Audio.Media.RELATIVE_PATH)
            }
        }.toTypedArray()

        val selection = "(${MediaStore.Audio.Media.IS_MUSIC} != 0 OR ${MediaStore.Audio.Media.MIME_TYPE} LIKE 'audio/%')"

        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                null
            )?.use { cursor ->
                val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
                val relCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
                } else -1
                val durCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)

                while (cursor.moveToNext()) {
                    val dur = if (durCol >= 0) cursor.getLong(durCol) else 0L
                    if (dur in 1L..1500L) continue
                    val relPath = if (relCol >= 0) cursor.getString(relCol)?.trim('/') else null
                    val rawPath = if (dataCol >= 0) cursor.getString(dataCol) else null
                    val bucket = resolveBucketPath(relPath, rawPath) ?: continue
                    folderCounts[bucket] = (folderCounts[bucket] ?: 0) + 1
                }
            }
        }

        folderCounts.entries
            .map { (path, count) ->
                val name = path.substringAfterLast('/').ifBlank { "Internal Storage" }
                MediaFolderInfo(bucketPath = path, displayName = name, trackCount = count)
            }
            .sortedBy { it.displayName.lowercase() }
    }

    suspend fun scanTracksInFolders(
        context: Context,
        selectedFolders: Set<String>
    ): List<LocalAudioTrackEntity> = withContext(Dispatchers.IO) {
        if (!hasAudioPermission(context) || selectedFolders.isEmpty()) return@withContext emptyList()
        val normalizedTargets = selectedFolders.map { it.trim('/').lowercase() }.toSet()
        val results = mutableListOf<LocalAudioTrackEntity>()

        val projection = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATA
        ).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Audio.Media.RELATIVE_PATH)
            }
        }.toTypedArray()

        val selection = "(${MediaStore.Audio.Media.IS_MUSIC} != 0 OR ${MediaStore.Audio.Media.MIME_TYPE} LIKE 'audio/%')"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val displayCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
                val artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val durCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val dateCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
                val relCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
                } else -1

                while (cursor.moveToNext()) {
                    val dur = if (durCol >= 0) cursor.getLong(durCol) else 0L
                    if (dur in 1L..1500L) continue
                    val relPath = if (relCol >= 0) cursor.getString(relCol)?.trim('/') else null
                    val rawPath = if (dataCol >= 0) cursor.getString(dataCol) else null
                    val bucket = resolveBucketPath(relPath, rawPath) ?: continue
                    if (bucket.trim('/').lowercase() !in normalizedTargets) continue

                    val mediaId = cursor.getLong(idCol)
                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        mediaId
                    ).toString()
                    val displayName = if (displayCol >= 0) {
                        cursor.getString(displayCol)?.substringBeforeLast('.')
                    } else null
                    val title = (if (titleCol >= 0) cursor.getString(titleCol) else null)
                        ?.takeIf { it.isNotBlank() && it != "<unknown>" }
                        ?: displayName
                        ?: "Audio Track"
                    val rawArtist = if (artistCol >= 0) cursor.getString(artistCol) else null
                    val folderLabel = bucket.substringAfterLast('/').ifBlank { "Storage" }
                    val artist = rawArtist?.takeIf { it.isNotBlank() && it != "<unknown>" }
                        ?: folderLabel
                    val addedAt = if (dateCol >= 0) cursor.getLong(dateCol) * 1000L else System.currentTimeMillis()
                    // Stable negative ID avoids colliding with Room auto-generated positive IDs.
                    val stableId = -((mediaId and 0x7FFFFFFF).toInt().coerceAtLeast(1))

                    results += LocalAudioTrackEntity(
                        id = stableId,
                        title = title,
                        artist = artist,
                        contentUri = contentUri,
                        durationMs = dur.coerceAtLeast(0L),
                        addedAt = addedAt
                    )
                }
            }
        }
        results
    }

    private fun resolveBucketPath(relativePath: String?, rawPath: String?): String? {
        if (!relativePath.isNullOrBlank()) return relativePath.trim('/')
        if (!rawPath.isNullOrBlank()) {
            val parent = File(rawPath).parent ?: return null
            val marker = "/0/"
            val idx = parent.indexOf(marker)
            return if (idx >= 0) parent.substring(idx + marker.length).trim('/') else parent.trim('/')
        }
        return null
    }
}
