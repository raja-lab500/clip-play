package com.clipplay.app.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clipplay.app.model.AppTab
import com.clipplay.app.model.ClipPlayUiState
import com.clipplay.app.model.HomeFilter
import com.clipplay.app.model.ParsedVideo
import com.clipplay.app.model.PlaybackSpeed
import com.clipplay.app.model.VideoEntry
import com.clipplay.app.util.YouTubeMetadataFetcher
import com.clipplay.app.util.YouTubeUrlParser
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class PlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("clipplay_prefs", Context.MODE_PRIVATE)
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    private val initialLoop = prefs.getBoolean(KEY_DEFAULT_LOOP, false)
    private val initialMute = prefs.getBoolean(KEY_DEFAULT_MUTE, false)
    private val initialSpeed = prefs.getString(KEY_DEFAULT_SPEED, null)
        ?.let { saved -> PlaybackSpeed.entries.firstOrNull { it.name == saved } }
        ?: PlaybackSpeed.X1

    private val _uiState = MutableStateFlow(
        ClipPlayUiState(
            queue = loadEntries(KEY_QUEUE),
            history = loadEntries(KEY_HISTORY),
            instantPaste = prefs.getBoolean(KEY_INSTANT_PASTE, true),
            defaultLoop = initialLoop,
            defaultMute = initialMute,
            isLooping = initialLoop,
            isMuted = initialMute,
            playbackSpeed = initialSpeed
        )
    )
    val uiState: StateFlow<ClipPlayUiState> = _uiState.asStateFlow()

    private val inFlightMetadataIds = mutableSetOf<String>()

    fun onUrlInputChange(newValue: String) {
        val parsed = YouTubeUrlParser.parse(newValue)
        _uiState.update {
            it.copy(
                urlInput = newValue,
                parsedPreview = parsed,
                errorMessage = null
            )
        }
    }

    fun onPasteText(pastedText: String, forcePlay: Boolean = false): Boolean {
        val trimmed = pastedText.trim()
        val parsed = YouTubeUrlParser.parse(trimmed)
        val shouldAutoPlay = forcePlay || _uiState.value.instantPaste
        _uiState.update {
            it.copy(
                urlInput = if (parsed != null && shouldAutoPlay) "" else trimmed,
                parsedPreview = if (parsed != null && shouldAutoPlay) null else parsed,
                errorMessage = if (parsed == null) "Not a valid YouTube link or 11-char ID." else null
            )
        }
        if (parsed != null && shouldAutoPlay) {
            playParsed(parsed)
        }
        return parsed != null
    }

    fun handleIncomingShareText(sharedText: String) {
        val parsed = YouTubeUrlParser.parse(sharedText)
        if (parsed == null) {
            _uiState.update {
                it.copy(errorMessage = "Shared text did not contain a valid YouTube link.")
            }
            return
        }
        _uiState.update {
            it.copy(
                urlInput = "",
                parsedPreview = null,
                activeTab = AppTab.HOME,
                errorMessage = null
            )
        }
        playParsed(parsed)
    }

    fun playFromInput(): Boolean {
        val parsed = YouTubeUrlParser.parse(_uiState.value.urlInput)
        if (parsed == null) {
            _uiState.update {
                it.copy(errorMessage = "Paste a valid YouTube link or 11-char video ID.")
            }
            return false
        }
        _uiState.update { it.copy(urlInput = "", parsedPreview = null) }
        playParsed(parsed)
        return true
    }

    fun playEntry(entry: VideoEntry) {
        val parsed = ParsedVideo(
            id = entry.id,
            format = entry.format,
            startSeconds = entry.startSeconds,
            originalUrl = entry.cleanUrl
        )
        playParsed(
            parsed = parsed,
            customTitle = entry.title.takeUnless { it.startsWith("YouTube Video (") },
            customAuthor = entry.authorName,
            durationLabel = entry.durationLabel
        )
    }

    fun playParsed(
        parsed: ParsedVideo,
        customTitle: String? = null,
        customAuthor: String = "",
        durationLabel: String = ""
    ) {
        val existingMeta = _uiState.value.history.firstOrNull { it.id == parsed.id }
            ?: _uiState.value.queue.firstOrNull { it.id == parsed.id }

        val resolvedTitle = customTitle?.takeIf { it.isNotBlank() }
            ?: existingMeta?.title?.takeUnless { it.startsWith("YouTube Video (") }
            ?: "YouTube Video (${parsed.id})"
        val resolvedAuthor = customAuthor.ifBlank { existingMeta?.authorName.orEmpty() }
        val resolvedDuration = durationLabel.ifBlank { existingMeta?.durationLabel.orEmpty() }

        val entry = VideoEntry(
            uid = UUID.randomUUID().toString(),
            id = parsed.id,
            title = resolvedTitle,
            authorName = resolvedAuthor,
            format = parsed.format,
            startSeconds = parsed.startSeconds,
            timestampLabel = timeFormat.format(Date()),
            durationLabel = resolvedDuration
        )
        val updatedHistory = listOf(entry) + _uiState.value.history
            .filterNot { it.id == entry.id }
            .take(24)

        saveEntries(KEY_HISTORY, updatedHistory)

        _uiState.update {
            it.copy(
                currentVideo = entry,
                isPlayerExpanded = true,
                isControlsLocked = false,
                history = updatedHistory,
                isPlaying = false,
                isBuffering = true,
                currentSecond = parsed.startSeconds,
                durationSecond = 0f,
                errorMessage = null
            )
        }

        if (resolvedTitle.startsWith("YouTube Video (") || resolvedAuthor.isBlank()) {
            fetchMetadataIfNeeded(entry.id)
        }
    }

    fun addCurrentInputToQueue(): Boolean {
        val parsed = YouTubeUrlParser.parse(_uiState.value.urlInput)
        if (parsed == null) {
            _uiState.update {
                it.copy(errorMessage = "Enter a valid YouTube link first.")
            }
            return false
        }
        addToQueue(parsed)
        _uiState.update { it.copy(urlInput = "", parsedPreview = null) }
        return true
    }

    fun addToQueue(
        parsed: ParsedVideo,
        customTitle: String? = null,
        customAuthor: String = "",
        durationLabel: String = ""
    ) {
        val entry = VideoEntry(
            uid = UUID.randomUUID().toString(),
            id = parsed.id,
            title = customTitle?.takeIf { it.isNotBlank() } ?: "YouTube Video (${parsed.id})",
            authorName = customAuthor,
            format = parsed.format,
            startSeconds = parsed.startSeconds,
            timestampLabel = timeFormat.format(Date()),
            durationLabel = durationLabel
        )
        val updatedQueue = _uiState.value.queue + entry
        saveEntries(KEY_QUEUE, updatedQueue)
        _uiState.update { it.copy(queue = updatedQueue, errorMessage = null) }

        if (entry.title.startsWith("YouTube Video (") || entry.authorName.isBlank()) {
            fetchMetadataIfNeeded(entry.id)
        }
    }

    fun addEntryToQueue(item: VideoEntry) {
        addToQueue(
            parsed = ParsedVideo(
                id = item.id,
                format = item.format,
                startSeconds = item.startSeconds,
                originalUrl = item.cleanUrl
            ),
            customTitle = item.title.takeUnless { it.startsWith("YouTube Video (") },
            customAuthor = item.authorName,
            durationLabel = item.durationLabel
        )
    }

    fun playQueueItem(uid: String) {
        val currentQueue = _uiState.value.queue
        val target = currentQueue.firstOrNull { it.uid == uid } ?: return
        val remaining = currentQueue.filterNot { it.uid == uid }
        saveEntries(KEY_QUEUE, remaining)
        _uiState.update { it.copy(queue = remaining) }
        playEntry(target)
    }

    fun moveQueueItemUp(uid: String) {
        val currentQueue = _uiState.value.queue.toMutableList()
        val index = currentQueue.indexOfFirst { it.uid == uid }
        if (index <= 0) return
        val item = currentQueue.removeAt(index)
        currentQueue.add(index - 1, item)
        saveEntries(KEY_QUEUE, currentQueue)
        _uiState.update { it.copy(queue = currentQueue) }
    }

    fun playNextInQueue(): Boolean {
        val next = _uiState.value.queue.firstOrNull() ?: return false
        playQueueItem(next.uid)
        return true
    }

    fun removeFromQueue(uid: String) {
        val remaining = _uiState.value.queue.filterNot { it.uid == uid }
        saveEntries(KEY_QUEUE, remaining)
        _uiState.update { it.copy(queue = remaining) }
    }

    fun clearQueue() {
        saveEntries(KEY_QUEUE, emptyList())
        _uiState.update { it.copy(queue = emptyList()) }
    }

    fun removeFromHistory(uid: String) {
        val remaining = _uiState.value.history.filterNot { it.uid == uid }
        saveEntries(KEY_HISTORY, remaining)
        _uiState.update { it.copy(history = remaining) }
    }

    fun clearHistory() {
        saveEntries(KEY_HISTORY, emptyList())
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun expandPlayer() {
        if (_uiState.value.currentVideo != null) {
            _uiState.update { it.copy(isPlayerExpanded = true) }
        }
    }

    fun minimizePlayer() {
        _uiState.update { it.copy(isPlayerExpanded = false, isControlsLocked = false) }
    }

    fun dismissCurrentVideo() {
        _uiState.update {
            it.copy(
                currentVideo = null,
                isPlayerExpanded = true,
                isControlsLocked = false,
                isPlaying = false,
                isBuffering = false,
                currentSecond = 0f,
                durationSecond = 0f,
                errorMessage = null
            )
        }
    }

    fun toggleInstantPaste(): Boolean {
        val newValue = !_uiState.value.instantPaste
        prefs.edit().putBoolean(KEY_INSTANT_PASTE, newValue).apply()
        _uiState.update { it.copy(instantPaste = newValue) }
        return newValue
    }

    fun toggleDefaultLoop(): Boolean {
        val newValue = !_uiState.value.defaultLoop
        prefs.edit().putBoolean(KEY_DEFAULT_LOOP, newValue).apply()
        _uiState.update { it.copy(defaultLoop = newValue, isLooping = newValue) }
        return newValue
    }

    fun toggleDefaultMute(): Boolean {
        val newValue = !_uiState.value.defaultMute
        prefs.edit().putBoolean(KEY_DEFAULT_MUTE, newValue).apply()
        _uiState.update { it.copy(defaultMute = newValue, isMuted = newValue) }
        return newValue
    }

    fun toggleLoop() {
        _uiState.update { it.copy(isLooping = !it.isLooping) }
    }

    fun toggleMute() {
        _uiState.update { it.copy(isMuted = !it.isMuted) }
    }

    fun toggleControlsLock() {
        _uiState.update { it.copy(isControlsLocked = !it.isControlsLocked) }
    }

    fun setPlaybackSpeed(speed: PlaybackSpeed) {
        prefs.edit().putString(KEY_DEFAULT_SPEED, speed.name).apply()
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun onPlaybackRateChanged(rate: PlayerConstants.PlaybackRate) {
        val matched = PlaybackSpeed.entries.firstOrNull { it.rate == rate } ?: return
        _uiState.update { it.copy(playbackSpeed = matched) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectHomeFilter(filter: HomeFilter) {
        _uiState.update { it.copy(homeFilter = filter) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onPlayerStateChanged(state: PlayerConstants.PlayerState) {
        when (state) {
            PlayerConstants.PlayerState.PLAYING -> {
                _uiState.update {
                    it.copy(isPlaying = true, isBuffering = false, errorMessage = null)
                }
            }
            PlayerConstants.PlayerState.PAUSED -> {
                _uiState.update { it.copy(isPlaying = false, isBuffering = false) }
            }
            PlayerConstants.PlayerState.BUFFERING -> {
                _uiState.update { it.copy(isBuffering = true) }
            }
            PlayerConstants.PlayerState.ENDED -> {
                _uiState.update { it.copy(isPlaying = false, isBuffering = false) }
            }
            else -> Unit
        }
    }

    fun onPlayerProgress(second: Float) {
        if (!second.isFinite()) return
        val clamped = second.coerceAtLeast(0f)
        _uiState.update { it.copy(currentSecond = clamped) }
    }

    fun onPlayerDuration(duration: Float) {
        if (!duration.isFinite() || duration <= 0f) return
        val label = YouTubeUrlParser.formatDuration(duration)
        var changedHistory: List<VideoEntry>? = null
        _uiState.update { state ->
            val current = state.currentVideo ?: return@update state.copy(durationSecond = duration)
            val updatedCurrent = if (current.durationLabel != label) {
                current.copy(durationLabel = label)
            } else {
                current
            }
            val updatedHistory = if (state.history.any { it.id == current.id && it.durationLabel != label }) {
                state.history.map { if (it.id == current.id) it.copy(durationLabel = label) else it }
                    .also { changedHistory = it }
            } else {
                state.history
            }
            state.copy(
                durationSecond = duration,
                currentVideo = updatedCurrent,
                history = updatedHistory
            )
        }
        changedHistory?.let { saveEntries(KEY_HISTORY, it) }
    }

    fun onPlayerError(error: PlayerConstants.PlayerError) {
        val message = when (error) {
            PlayerConstants.PlayerError.VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER ->
                "Owner disabled playback in embedded players."
            PlayerConstants.PlayerError.VIDEO_NOT_FOUND ->
                "Video not found or set to private."
            PlayerConstants.PlayerError.INVALID_PARAMETER_IN_REQUEST ->
                "Invalid video ID or URL parameter."
            PlayerConstants.PlayerError.REQUEST_MISSING_HTTP_REFERER ->
                "YouTube blocked playback (Error 153). Try Open in YouTube."
            else ->
                "Playback error (${error.name}). Check your connection."
        }
        _uiState.update {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                errorMessage = message
            )
        }
    }

    private fun fetchMetadataIfNeeded(videoId: String) {
        if (!inFlightMetadataIds.add(videoId)) return
        viewModelScope.launch {
            try {
                val meta = YouTubeMetadataFetcher.fetch(videoId) ?: return@launch
                var updatedHistoryToSave: List<VideoEntry>? = null
                var updatedQueueToSave: List<VideoEntry>? = null

                _uiState.update { state ->
                    val newCurrent = state.currentVideo?.let { cur ->
                        if (cur.id == videoId) {
                            cur.copy(title = meta.title, authorName = meta.authorName)
                        } else {
                            cur
                        }
                    }
                    val newHistory = state.history.map { entry ->
                        if (entry.id == videoId) {
                            entry.copy(title = meta.title, authorName = meta.authorName)
                        } else {
                            entry
                        }
                    }.also { if (it != state.history) updatedHistoryToSave = it }

                    val newQueue = state.queue.map { entry ->
                        if (entry.id == videoId) {
                            entry.copy(title = meta.title, authorName = meta.authorName)
                        } else {
                            entry
                        }
                    }.also { if (it != state.queue) updatedQueueToSave = it }

                    state.copy(
                        currentVideo = newCurrent,
                        history = newHistory,
                        queue = newQueue
                    )
                }

                updatedHistoryToSave?.let { saveEntries(KEY_HISTORY, it) }
                updatedQueueToSave?.let { saveEntries(KEY_QUEUE, it) }
            } finally {
                inFlightMetadataIds.remove(videoId)
            }
        }
    }

    private fun saveEntries(key: String, entries: List<VideoEntry>) {
        val arr = JSONArray()
        entries.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("uid", item.uid)
                    put("id", item.id)
                    put("title", item.title)
                    put("authorName", item.authorName)
                    put("format", item.format)
                    put("startSeconds", item.startSeconds.toDouble())
                    put("timestampLabel", item.timestampLabel)
                    put("durationLabel", item.durationLabel)
                }
            )
        }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    private fun loadEntries(key: String): List<VideoEntry> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    try {
                        val obj = arr.getJSONObject(i)
                        val id = obj.optString("id", "").trim()
                        if (id.isEmpty()) continue
                        val start = obj.optDouble("startSeconds", 0.0).toFloat()
                        add(
                            VideoEntry(
                                uid = obj.optString("uid", "").ifBlank { UUID.randomUUID().toString() },
                                id = id,
                                title = obj.optString("title", "YouTube Video"),
                                authorName = obj.optString("authorName", ""),
                                format = obj.optString("format", "YouTube Link"),
                                startSeconds = if (start.isFinite()) start.coerceAtLeast(0f) else 0f,
                                timestampLabel = obj.optString("timestampLabel", ""),
                                durationLabel = obj.optString("durationLabel", "")
                            )
                        )
                    } catch (_: Exception) {
                        // Skip corrupted entry without losing the rest of the list
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val KEY_QUEUE = "clipplay_queue_v1"
        private const val KEY_HISTORY = "clipplay_history_v1"
        private const val KEY_INSTANT_PASTE = "clipplay_instant_paste_v1"
        private const val KEY_DEFAULT_LOOP = "clipplay_default_loop_v1"
        private const val KEY_DEFAULT_MUTE = "clipplay_default_mute_v1"
        private const val KEY_DEFAULT_SPEED = "clipplay_default_speed_v1"
    }
}
