package com.example.data.repository

import com.example.data.local.HelaWaveDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.RadioDao
import com.example.data.local.UserAudioPreferences
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.EqualizerPreset
import com.example.data.model.LocalAudioTrackEntity
import com.example.data.model.NeonThemePreset
import com.example.data.model.RadioAlarmEntity
import com.example.data.model.RecordedClipEntity
import com.example.data.model.ScheduledRecordingEntity
import com.example.data.model.StationCategory
import com.example.data.model.StationEntity
import com.example.data.model.StationLayoutMode
import com.example.data.remote.RadioBrowserApi
import com.example.data.remote.RadioBrowserStationDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

data class SyncSummary(
    val addedCount: Int,
    val updatedCount: Int,
    val dedupedCount: Int
) {
    val totalChanged: Int get() = addedCount + updatedCount + dedupedCount
}

class RadioRepository(
    private val dao: RadioDao,
    private val prefs: PreferencesRepository,
    private val api: RadioBrowserApi
) {
    val stationsFlow: Flow<List<StationEntity>> = dao.observeAllStations()
    val alarmsFlow: Flow<List<RadioAlarmEntity>> = dao.observeAlarms()
    val recordingsFlow: Flow<List<RecordedClipEntity>> = dao.observeRecordings()
    val scheduledRecordingsFlow: Flow<List<ScheduledRecordingEntity>> = dao.observeScheduledRecordings()
    val localTracksFlow: Flow<List<LocalAudioTrackEntity>> = dao.observeLocalTracks()
    val preferencesFlow: Flow<UserAudioPreferences> = prefs.preferencesFlow

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            val existing = dao.getAllStationsOnce()
            val existingById = existing.associateBy { it.id }

            // Seed/refresh curated stations while preserving user's favorites, play history, artwork & sortOrder.
            // Also strictly resets stale duplicate URLs and cross-station fake fallbacks from previous installs.
            for (curated in HelaWaveDatabase.curatedSinhalaBuddhistStations) {
                val old = existingById[curated.id]
                if (old == null) {
                    dao.upsertStation(curated)
                } else {
                    dao.upsertStation(
                        curated.copy(
                            isFavorite = old.isFavorite,
                            lastPlayedAt = old.lastPlayedAt,
                            artworkUrl = old.artworkUrl ?: curated.artworkUrl,
                            sortOrder = old.sortOrder
                        )
                    )
                }
            }

            // Clean up any duplicate remote (rb_*) entries left over from earlier versions that share
            // a normalized streamUrl with a curated station or another remote station.
            val allAfterSeed = dao.getAllStationsOnce()
            val claimedUrls = mutableSetOf<String>()
            val curatedList = allAfterSeed.filter { !it.id.startsWith("rb_") }
            for (st in curatedList) {
                val norm = normalizeStreamUrl(st.streamUrl)
                if (norm.isNotBlank()) claimedUrls.add(norm)
            }
            for (remoteSt in allAfterSeed.filter { it.id.startsWith("rb_") }) {
                val norm = normalizeStreamUrl(remoteSt.streamUrl)
                if (norm.isBlank() || !claimedUrls.add(norm)) {
                    dao.deleteRemoteStation(remoteSt.id)
                }
            }
        }
    }

    suspend fun syncSinhalaBuddhistDirectory(): Result<SyncSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val missingCuratedNames = dao.getAllStationsOnce()
                .filter { it.streamUrl.isBlank() && !it.isCustom }
                .map { it.nameSinhala }

            val mergedDtos = coroutineScope {
                var collected: List<RadioBrowserStationDto> = emptyList()
                val clients = listOf(api) + RadioBrowserApi.mirrors().drop(1).map { RadioBrowserApi.create(it) }
                for (client in clients) {
                    val batch = coroutineScope {
                        val lkDeferred = async { runCatching { client.getSriLankaStations() }.getOrDefault(emptyList()) }
                        val siLangDeferred = async { runCatching { client.getSinhalaStations() }.getOrDefault(emptyList()) }
                        val buddhistDeferred = async { runCatching { client.getBuddhistStations() }.getOrDefault(emptyList()) }
                        val pirithDeferred = async { runCatching { client.getPirithStations() }.getOrDefault(emptyList()) }
                        val siTagDeferred = async { runCatching { client.getSinhalaTagStations() }.getOrDefault(emptyList()) }
                        val missingDeferred = missingCuratedNames.take(8).map { name ->
                            async { runCatching { client.searchStationsByName(name.substringBefore(" ")) }.getOrDefault(emptyList()) }
                        }

                        (lkDeferred.await() + siLangDeferred.await() + buddhistDeferred.await() +
                            pirithDeferred.await() + siTagDeferred.await() +
                            missingDeferred.flatMap { it.await() })
                            .distinctBy { dto ->
                                dto.stationUuid.ifBlank { normalizeStreamUrl(dto.urlResolved.ifBlank { dto.url }) }
                            }
                    }
                    if (batch.isNotEmpty()) {
                        collected = batch
                        break
                    }
                }
                collected
            }

            if (mergedDtos.isEmpty()) {
                throw IllegalStateException("No radio directory entries reachable")
            }

            val filtered = mergedDtos.filter { isStrictlySinhalaOrBuddhist(it) }
            val existing = dao.getAllStationsOnce().toMutableList()

            val claimedUrls = mutableSetOf<String>()
            val existingNamesNorm = mutableSetOf<String>()
            var dedupedCount = 0

            // Track URLs already owned by valid stations (curated & custom take precedence)
            for (st in existing) {
                val norm = normalizeStreamUrl(st.streamUrl)
                if (norm.isNotBlank()) {
                    if (!claimedUrls.add(norm) && st.id.startsWith("rb_")) {
                        dao.deleteRemoteStation(st.id)
                        dedupedCount++
                    }
                }
                existingNamesNorm.add(normalizeStationName(st.nameSinhala))
            }

            var updatedCount = 0
            val newStations = mutableListOf<StationEntity>()
            var nextSort = (existing.maxOfOrNull { it.sortOrder } ?: 100) + 1

            for (dto in filtered) {
                val cleanUrl = dto.urlResolved.ifBlank { dto.url }.trim()
                val lowerUrl = cleanUrl.lowercase()
                if (!lowerUrl.startsWith("http://") && !lowerUrl.startsWith("https://")) continue
                if (lowerUrl.contains("listen2myradio.com") ||
                    lowerUrl.endsWith(".html") ||
                    lowerUrl.endsWith(".php") ||
                    lowerUrl.endsWith(".pls") ||
                    lowerUrl.endsWith(".asx")
                ) {
                    continue
                }
                if (dto.lastCheckOk != 1) continue

                val normUrl = normalizeStreamUrl(cleanUrl)
                if (normUrl.isBlank()) continue

                val safeFavicon = dto.favicon
                    ?.trim()
                    ?.takeIf { url ->
                        url.startsWith("https://") &&
                            !url.endsWith(".svg", ignoreCase = true) &&
                            !url.endsWith(".ico", ignoreCase = true)
                    }

                val matchIdx = existing.indexOfFirst { local ->
                    namesMatch(local.nameSinhala, dto.name)
                }

                if (matchIdx >= 0) {
                    val matchedExisting = existing[matchIdx]
                    if (!matchedExisting.isCustom) {
                        val existingNorm = normalizeStreamUrl(matchedExisting.streamUrl)
                        val isSameUrl = existingNorm == normUrl
                        val canClaimNewUrl = isSameUrl || !claimedUrls.contains(normUrl)

                        if (canClaimNewUrl) {
                            val shouldFillPrimary = matchedExisting.streamUrl.isBlank()
                            val shouldSetFallback = !shouldFillPrimary &&
                                !isSameUrl &&
                                matchedExisting.fallbackUrl.isNullOrBlank()

                            if (shouldFillPrimary || shouldSetFallback || (matchedExisting.artworkUrl == null && safeFavicon != null)) {
                                if (shouldFillPrimary) {
                                    claimedUrls.add(normUrl)
                                }
                                val updated = matchedExisting.copy(
                                    streamUrl = if (shouldFillPrimary) cleanUrl else matchedExisting.streamUrl,
                                    fallbackUrl = if (shouldSetFallback) cleanUrl else matchedExisting.fallbackUrl,
                                    artworkUrl = matchedExisting.artworkUrl ?: safeFavicon,
                                    bitrateKbps = dto.bitrate.takeIf { it > 0 } ?: matchedExisting.bitrateKbps,
                                    codec = dto.codec.ifBlank { matchedExisting.codec }
                                )
                                dao.upsertStation(updated)
                                existing[matchIdx] = updated
                                updatedCount++
                            }
                        }
                    }
                } else {
                    // Strictly prevent adding a station whose streamUrl or normalized name already exists
                    if (claimedUrls.contains(normUrl)) continue
                    val normName = normalizeStationName(dto.name)
                    if (normName.length < 3 || !existingNamesNorm.add(normName)) continue

                    claimedUrls.add(normUrl)
                    val category = inferCategory(dto)
                    val entity = StationEntity(
                        id = "rb_${dto.stationUuid.ifBlank { UUID.randomUUID().toString() }}",
                        nameSinhala = dto.name.trim(),
                        subtitleSinhala = when (category) {
                            StationCategory.BUDDHIST -> "Sri Lanka Buddhist Live Stream"
                            StationCategory.NEWS_TALK -> "Sinhala News & Talk Radio"
                            else -> "Sri Lanka Sinhala FM Stream"
                        },
                        frequency = if (dto.bitrate > 0) "${dto.bitrate} kbps" else "Online FM",
                        categoryName = category.name,
                        streamUrl = cleanUrl,
                        fallbackUrl = null,
                        artworkUrl = safeFavicon,
                        bitrateKbps = dto.bitrate.takeIf { it > 0 } ?: 128,
                        codec = dto.codec.ifBlank { "MP3" },
                        isFavorite = false,
                        isCustom = false,
                        sortOrder = nextSort++
                    )
                    newStations += entity
                    existing += entity
                }
            }

            if (newStations.isNotEmpty()) {
                dao.insertStationsIgnore(newStations)
            }
            SyncSummary(
                addedCount = newStations.size,
                updatedCount = updatedCount,
                dedupedCount = dedupedCount
            )
        }
    }

    private fun normalizeStreamUrl(url: String): String {
        return url.trim()
            .lowercase()
            .removeSuffix("/")
            .removeSuffix(";")
            .removeSuffix("/stream/1")
            .removeSuffix("/;")
            .substringBefore("#")
    }

    private fun normalizeStationName(name: String): String {
        return name.lowercase()
            .replace("sri lanka", "")
            .replace("radio", "")
            .replace("fm", "")
            .replace("live", "")
            .replace(Regex("[^a-z0-9]"), "")
    }

    private fun isStrictlySinhalaOrBuddhist(dto: RadioBrowserStationDto): Boolean {
        val combined = "${dto.name} ${dto.tags} ${dto.language}".lowercase()
        val excludedKeywords = listOf(
            "tamil", "sooriyan", "shakthi", "capital fm", "vasantham", "thendral",
            "gold fm", "sun fm", "yes fm", "kiss fm", "t-fm", "lite fm", "fox ",
            "english", "hindi", "arabic", "islam", "muslim", "quran", "christian",
            "gospel", "catholic", "church", "tamilfm", "tamil radio", "eelan",
            "jaffna", "batticaloa", "malayalam", "telugu", "kannada", "punjabi"
        )
        if (excludedKeywords.any { combined.contains(it) }) return false

        val includedKeywords = listOf(
            "sinhala", "sinhalese", "buddhist", "buddhism", "dhamma", "dharma", "pirith",
            "bana", "hiru", "sirasa", "neth", "shaa", "siyatha", "derana", "lakhanda",
            "rangiri", "shraddha", "lakviru", "waharaka", "damsara", "shree",
            "ran fm", "ranfm", "y fm", "yfm", "city fm", "rhythm", "slbc", "swadeshiya",
            "velanda", "welanda", "lak fm", "lakfm", "sitha", "mihira", "kandurata",
            "rajarata", "ruhunu", "wayamba", "uva ", "classic", "parani", "radio plus",
            "kothmale", "v fm", "vfm", "laksara", "freefm", "raafm", "hitzlive",
            "sambodhi", "saddhamma", "thripitaka", "seth pirith", "mahamevnawa", "asapuwa",
            "helaradio", "hela", "lankawe", "deranafm", "hirufm", "shaafm", "sirasafm"
        )
        return includedKeywords.any { combined.contains(it) }
    }

    private fun inferCategory(dto: RadioBrowserStationDto): StationCategory {
        val combined = "${dto.name} ${dto.tags}".lowercase()
        return when {
            listOf(
                "buddh", "dhamma", "dharma", "pirith", "bana", "rangiri",
                "shraddha", "lakviru", "waharaka", "damsara", "sambodhi",
                "mahamevnawa", "saddhamma", "asapuwa"
            ).any { combined.contains(it) } -> StationCategory.BUDDHIST

            listOf(
                "news", "neth", "lakhanda", "swadeshiya", "velanda", "welanda",
                "talk", "kandurata", "rajarata", "ruhunu", "wayamba", "uva ",
                "city fm", "radio sri lanka"
            ).any { combined.contains(it) } -> StationCategory.NEWS_TALK

            else -> StationCategory.SINHALA_MUSIC
        }
    }

    private fun namesMatch(localName: String, remoteName: String): Boolean {
        val l = localName.lowercase()
        val r = remoteName.lowercase()
        val exactChecks = listOf(
            "hiru" to listOf("hiru"),
            "sirasa" to listOf("sirasa"),
            "neth" to listOf("neth"),
            "shaa" to listOf("shaa"),
            "siyatha" to listOf("siyatha"),
            "derana" to listOf("derana"),
            "lakhanda" to listOf("lakhanda", "itn fm", "itnfm"),
            "rangiri" to listOf("rangiri"),
            "shraddha" to listOf("shraddha"),
            "lakviru" to listOf("lakviru"),
            "the buddhist" to listOf("the buddhist", "buddhist radio", "buddhist tv"),
            "seth pirith" to listOf("seth pirith"),
            "waharaka" to listOf("waharaka"),
            "damsara" to listOf("damsara"),
            "shree" to listOf("shree"),
            "sitha" to listOf("sitha"),
            "ran fm" to listOf("ran fm", "ranfm"),
            "city fm" to listOf("city fm", "cityfm"),
            "y fm" to listOf("y fm", "yfm"),
            "rhythm" to listOf("rhythm world", "rhythm fm"),
            "swadeshiya" to listOf("swadeshiya"),
            "velanda" to listOf("velanda", "welanda"),
            "radio sri lanka" to listOf("radio sri lanka", "rsl"),
            "kandurata" to listOf("kandurata"),
            "rajarata" to listOf("rajarata"),
            "ruhunu" to listOf("ruhunu"),
            "wayamba" to listOf("wayamba"),
            "uva sevaya" to listOf("uva sevaya", "uva fm", "uva radio"),
            "lak fm" to listOf("lak fm", "lakfm"),
            "mihira" to listOf("mihira"),
            "classic radio" to listOf("classic radio"),
            "radio plus" to listOf("radio plus"),
            "hitzlive" to listOf("hitzlive"),
            "parani" to listOf("parani"),
            "kothmale" to listOf("kothmale"),
            "v fm" to listOf("v fm", "vfm"),
            "laksara" to listOf("laksara"),
            "freefm" to listOf("freefm"),
            "raafm" to listOf("raafm")
        )
        return exactChecks.any { (localKey, remoteKeys) ->
            l.contains(localKey) && remoteKeys.any { r.contains(it) }
        }
    }

    suspend fun toggleFavorite(stationId: String) = withContext(Dispatchers.IO) {
        dao.toggleFavorite(stationId)
    }

    suspend fun markPlayed(stationId: String) = withContext(Dispatchers.IO) {
        dao.updateLastPlayed(stationId, System.currentTimeMillis())
        prefs.setLastStationId(stationId)
    }

    suspend fun updateStationArtwork(stationId: String, artworkUri: String?) = withContext(Dispatchers.IO) {
        dao.updateStationArtwork(stationId, artworkUri)
    }

    suspend fun moveStationInOrder(stationId: String, moveUp: Boolean) = withContext(Dispatchers.IO) {
        val current = dao.getAllStationsOnce().toMutableList()
        val idx = current.indexOfFirst { it.id == stationId }
        if (idx == -1) return@withContext
        val targetIdx = if (moveUp) idx - 1 else idx + 1
        if (targetIdx !in current.indices) return@withContext
        val item = current.removeAt(idx)
        current.add(targetIdx, item)
        dao.updateStationsOrder(current.map { it.id })
    }

    suspend fun addCustomStation(
        name: String,
        streamUrl: String,
        frequency: String,
        category: StationCategory,
        artworkUrl: String? = null
    ): StationEntity = withContext(Dispatchers.IO) {
        val minOrder = (dao.getAllStationsOnce().minOfOrNull { it.sortOrder } ?: 1) - 1
        val station = StationEntity(
            id = "custom_${UUID.randomUUID()}",
            nameSinhala = name.trim(),
            subtitleSinhala = "Custom User Stream",
            frequency = frequency.ifBlank { "Custom URL" },
            categoryName = category.name,
            streamUrl = streamUrl.trim(),
            artworkUrl = artworkUrl,
            isFavorite = true,
            isCustom = true,
            sortOrder = minOrder.coerceAtLeast(0)
        )
        dao.upsertStation(station)
        station
    }

    suspend fun deleteCustomStation(stationId: String) = withContext(Dispatchers.IO) {
        dao.deleteCustomStation(stationId)
    }

    suspend fun getStationById(id: String): StationEntity? = withContext(Dispatchers.IO) {
        dao.getStationById(id)
    }

    suspend fun saveAlarm(alarm: RadioAlarmEntity): Int = withContext(Dispatchers.IO) {
        dao.upsertAlarm(alarm).toInt()
    }

    suspend fun setAlarmEnabled(id: Int, enabled: Boolean) = withContext(Dispatchers.IO) {
        dao.setAlarmEnabled(id, enabled)
    }

    suspend fun deleteAlarm(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteAlarm(id)
    }

    suspend fun getAlarmById(id: Int): RadioAlarmEntity? = withContext(Dispatchers.IO) {
        dao.getAlarmById(id)
    }

    suspend fun getEnabledAlarms(): List<RadioAlarmEntity> = withContext(Dispatchers.IO) {
        dao.getEnabledAlarmsOnce()
    }

    // Scheduled Auto-Recordings
    suspend fun saveScheduledRecording(item: ScheduledRecordingEntity): Int = withContext(Dispatchers.IO) {
        dao.upsertScheduledRecording(item).toInt()
    }

    suspend fun setScheduledRecordingEnabled(id: Int, enabled: Boolean) = withContext(Dispatchers.IO) {
        dao.setScheduledRecordingEnabled(id, enabled)
    }

    suspend fun deleteScheduledRecording(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteScheduledRecording(id)
    }

    suspend fun getScheduledRecordingById(id: Int): ScheduledRecordingEntity? = withContext(Dispatchers.IO) {
        dao.getScheduledRecordingById(id)
    }

    suspend fun getEnabledScheduledRecordings(): List<ScheduledRecordingEntity> = withContext(Dispatchers.IO) {
        dao.getEnabledScheduledRecordingsOnce()
    }

    // Recordings
    suspend fun saveRecording(clip: RecordedClipEntity): Long = withContext(Dispatchers.IO) {
        dao.insertRecording(clip)
    }

    suspend fun renameRecording(id: Int, newTitle: String) = withContext(Dispatchers.IO) {
        dao.renameRecording(id, newTitle)
    }

    suspend fun deleteRecording(clip: RecordedClipEntity) = withContext(Dispatchers.IO) {
        dao.deleteRecording(clip.id)
    }

    // Local Audio Tracks
    suspend fun addLocalTrack(track: LocalAudioTrackEntity): Long = withContext(Dispatchers.IO) {
        dao.insertLocalTrack(track)
    }

    suspend fun deleteLocalTrack(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteLocalTrack(id)
    }

    suspend fun updateStationStreamUrl(stationId: String, newUrl: String) = withContext(Dispatchers.IO) {
        val current = dao.getStationById(stationId) ?: return@withContext
        if (current.streamUrl != newUrl && newUrl.isNotBlank()) {
            dao.upsertStation(current.copy(streamUrl = newUrl))
        }
    }

    suspend fun setAppThemeMode(mode: AppThemeMode) = prefs.setAppThemeMode(mode)
    suspend fun setAnimationLimitMode(mode: com.example.data.model.AnimationLimitMode) = prefs.setAnimationLimitMode(mode)
    suspend fun setSelectedMediaFolders(folders: Set<String>) = prefs.setSelectedMediaFolders(folders)
    suspend fun setNeonTheme(preset: NeonThemePreset) = prefs.setNeonTheme(preset)
    suspend fun setEqEnabled(enabled: Boolean) = prefs.setEqEnabled(enabled)
    suspend fun setEqualizerState(preset: EqualizerPreset, bandsDb: List<Int>) =
        prefs.setEqualizerState(preset, bandsDb)
    suspend fun setBassBoost(strength: Int) = prefs.setBassBoost(strength)
    suspend fun setVirtualizer(strength: Int) = prefs.setVirtualizer(strength)
    suspend fun setLoudnessGain(gainMb: Int) = prefs.setLoudnessGain(gainMb)
    suspend fun setPlayerVolume(volume: Float) = prefs.setPlayerVolume(volume)
    suspend fun setVisualizerEnabled(enabled: Boolean) = prefs.setVisualizerEnabled(enabled)
    suspend fun setCarModeDefault(enabled: Boolean) = prefs.setCarModeDefault(enabled)
    suspend fun setStationLayoutMode(mode: StationLayoutMode) = prefs.setStationLayoutMode(mode)
    suspend fun setCompactGridMode(compact: Boolean) = prefs.setCompactGridMode(compact)
    suspend fun setLockscreenControlsEnabled(enabled: Boolean) = prefs.setLockscreenControlsEnabled(enabled)
    suspend fun setAppLanguage(language: AppLanguage) = prefs.setAppLanguage(language)
    suspend fun setAutoReconnect(enabled: Boolean) = prefs.setAutoReconnect(enabled)
    suspend fun setWifiOnlyStreaming(enabled: Boolean) = prefs.setWifiOnlyStreaming(enabled)
    suspend fun setAutoPauseOnNoisy(enabled: Boolean) = prefs.setAutoPauseOnNoisy(enabled)
    suspend fun addDataBytesUsed(deltaBytes: Long) = prefs.addDataBytesUsed(deltaBytes)
    suspend fun resetDataBytesUsed() = prefs.resetDataBytesUsed()
    suspend fun setDataLimit(enabled: Boolean, value: Int, unitMb: Boolean) =
        prefs.setDataLimit(enabled, value, unitMb)
    suspend fun setLowDataMode(enabled: Boolean) = prefs.setLowDataMode(enabled)
}
