package com.clipplay.app.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class VideoMetadata(
    val title: String,
    val authorName: String
)

object YouTubeMetadataFetcher {

    private val videoIdRegex = Regex("^[a-zA-Z0-9_-]{11}$")

    suspend fun fetch(videoId: String): VideoMetadata? = withContext(Dispatchers.IO) {
        if (!videoIdRegex.matches(videoId)) return@withContext null
        var connection: HttpURLConnection? = null
        try {
            val endpoint = "https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=$videoId&format=json"
            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("Accept", "application/json")
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val title = json.optString("title", "").trim()
            val author = json.optString("author_name", "").trim()
            if (title.isEmpty()) return@withContext null
            VideoMetadata(title = title, authorName = author)
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
