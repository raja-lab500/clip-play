package com.clipplay.app.util

import com.clipplay.app.model.ParsedVideo
import java.net.URI
import java.net.URLDecoder
import java.util.Locale

object YouTubeUrlParser {

    private val videoIdRegex = Regex("^[a-zA-Z0-9_-]{11}$")
    private val urlInTextRegex = Regex(
        "https?://[^\\s<>\"']+|(?:(?:www|m|music)\\.)?(?:youtube(?:-nocookie)?\\.com|youtu\\.be)/[^\\s<>\"']+",
        RegexOption.IGNORE_CASE
    )
    private val fallbackRegex = Regex(
        "(?:youtube(?:-nocookie)?\\.com/(?:watch/?\\?(?:[^\\s#]*&)?v=|shorts/|embed/|live/|v/)|youtu\\.be/)([a-zA-Z0-9_-]{11})(?![a-zA-Z0-9_-])",
        RegexOption.IGNORE_CASE
    )
    private val fragmentTimestampRegex = Regex("(?:^|[&#])(?:t|start)=([^&#]+)", RegexOption.IGNORE_CASE)
    private val hoursRegex = Regex("(\\d+)h", RegexOption.IGNORE_CASE)
    private val minutesRegex = Regex("(\\d+)m", RegexOption.IGNORE_CASE)
    private val secondsRegex = Regex("(\\d+)s", RegexOption.IGNORE_CASE)
    private val trailingMinutesSecondsRegex = Regex("\\d+m(\\d+)$", RegexOption.IGNORE_CASE)

    fun parse(rawInput: String?): ParsedVideo? {
        val input = rawInput?.trim().orEmpty()
        if (input.isEmpty()) return null

        // Direct 11-character video ID
        if (videoIdRegex.matches(input)) {
            return ParsedVideo(
                id = input,
                format = "Raw Video ID",
                startSeconds = 0f,
                originalUrl = "https://www.youtube.com/watch?v=$input"
            )
        }

        // Extract candidate URLs from shared text snippets first so timestamps and link types are preserved
        val candidates = buildList {
            urlInTextRegex.findAll(input).forEach { match ->
                val cleaned = match.value.trimEnd('.', ',', ';', ')', ']', '!')
                if (cleaned.isNotEmpty()) add(cleaned)
            }
            if (isEmpty()) add(input)
        }

        for (candidate in candidates) {
            parseSingleUrl(candidate)?.let { return it }
        }

        val match = fallbackRegex.find(input)
        val extractedId = match?.groupValues?.getOrNull(1)
        if (extractedId != null && videoIdRegex.matches(extractedId)) {
            val fragmentTime = fragmentTimestampRegex.find(input)?.groupValues?.getOrNull(1)
            return ParsedVideo(
                id = extractedId,
                format = "Extracted Link",
                startSeconds = parseTimestamp(fragmentTime),
                originalUrl = "https://www.youtube.com/watch?v=$extractedId"
            )
        }

        return null
    }

    private fun parseSingleUrl(rawUrl: String): ParsedVideo? {
        val normalized = if (!rawUrl.startsWith("http://", ignoreCase = true) &&
            !rawUrl.startsWith("https://", ignoreCase = true) &&
            (rawUrl.contains("youtube.com", ignoreCase = true) ||
                rawUrl.contains("youtube-nocookie.com", ignoreCase = true) ||
                rawUrl.contains("youtu.be", ignoreCase = true))
        ) {
            "https://$rawUrl"
        } else {
            rawUrl
        }

        try {
            val uri = URI(normalized)
            val host = uri.host?.lowercase(Locale.US)?.removePrefix("www.") ?: return null
            val segments = uri.rawPath.orEmpty().split('/').filter { it.isNotEmpty() }
            val queryParams = parseQueryParams(uri.rawQuery)
            val rawTimestamp = queryParams["t"]
                ?: queryParams["start"]
                ?: uri.rawFragment?.let { frag ->
                    fragmentTimestampRegex.find(frag)?.groupValues?.getOrNull(1)
                }
            val startSeconds = parseTimestamp(rawTimestamp)

            var id: String? = null
            var format = "Watch URL"

            when (host) {
                "youtu.be" -> {
                    id = segments.firstOrNull()
                    format = "Short Link (youtu.be)"
                }
                "youtube.com", "m.youtube.com", "music.youtube.com", "youtube-nocookie.com" -> {
                    val firstSegment = segments.firstOrNull()?.lowercase(Locale.US)
                    when {
                        firstSegment == "watch" -> {
                            id = queryParams["v"]
                            format = if (host == "music.youtube.com") "YouTube Music" else "Watch URL"
                        }
                        segments.size >= 2 && firstSegment == "shorts" -> {
                            id = segments[1]
                            format = "YouTube Shorts"
                        }
                        segments.size >= 2 && firstSegment == "embed" -> {
                            id = segments[1]
                            format = "Embed URL"
                        }
                        segments.size >= 2 && firstSegment == "live" -> {
                            id = segments[1]
                            format = "Live Stream"
                        }
                        segments.size >= 2 && firstSegment == "v" -> {
                            id = segments[1]
                            format = "Legacy Embed"
                        }
                    }
                }
            }

            if (id != null && videoIdRegex.matches(id)) {
                return ParsedVideo(
                    id = id,
                    format = format,
                    startSeconds = startSeconds,
                    originalUrl = normalized
                )
            }
        } catch (_: Exception) {
            return null
        }

        return null
    }

    private fun parseQueryParams(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        val result = mutableMapOf<String, String>()
        for (pair in rawQuery.split('&')) {
            if (pair.isEmpty()) continue
            val eqIdx = pair.indexOf('=')
            val key = if (eqIdx >= 0) pair.substring(0, eqIdx) else pair
            val rawValue = if (eqIdx >= 0) pair.substring(eqIdx + 1) else ""
            val decodedKey = decodeComponent(key)
            if (decodedKey !in result) {
                result[decodedKey] = decodeComponent(rawValue)
            }
        }
        return result
    }

    private fun decodeComponent(value: String): String {
        return try {
            URLDecoder.decode(value, "UTF-8")
        } catch (_: Exception) {
            value
        }
    }

    internal fun parseTimestamp(raw: String?): Float {
        if (raw.isNullOrBlank()) return 0f
        val trimmed = raw.trim()
        trimmed.toFloatOrNull()?.let { parsed ->
            return if (parsed.isFinite()) parsed.coerceAtLeast(0f) else 0f
        }

        var total = 0f
        var matched = false
        hoursRegex.find(trimmed)?.let {
            total += it.groupValues[1].toFloat() * 3600f
            matched = true
        }
        minutesRegex.find(trimmed)?.let {
            total += it.groupValues[1].toFloat() * 60f
            matched = true
        }
        secondsRegex.find(trimmed)?.let {
            total += it.groupValues[1].toFloat()
            matched = true
        }
        trailingMinutesSecondsRegex.find(trimmed)?.let {
            total += it.groupValues[1].toFloat()
            matched = true
        }
        return if (matched && total.isFinite()) total.coerceAtLeast(0f) else 0f
    }

    fun formatDuration(seconds: Float): String {
        val safeSeconds = if (seconds.isFinite()) seconds else 0f
        val total = safeSeconds.toInt().coerceAtLeast(0)
        val hours = total / 3600
        val minutes = (total % 3600) / 60
        val secs = total % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, secs)
        }
    }
}
