package com.clipplay.app.model

import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants

data class ParsedVideo(
    val id: String,
    val format: String,
    val startSeconds: Float = 0f,
    val originalUrl: String
)

data class VideoEntry(
    val uid: String,
    val id: String,
    val title: String,
    val authorName: String = "",
    val format: String,
    val startSeconds: Float = 0f,
    val timestampLabel: String,
    val durationLabel: String = ""
) {
    val thumbnailUrl: String
        get() = "https://i.ytimg.com/vi/$id/hqdefault.jpg"

    val compactThumbnailUrl: String
        get() = "https://i.ytimg.com/vi/$id/mqdefault.jpg"

    val cleanUrl: String
        get() = "https://youtu.be/$id"
}

enum class PlaybackSpeed(val label: String, val rate: PlayerConstants.PlaybackRate) {
    X0_5("0.5x", PlayerConstants.PlaybackRate.RATE_0_5),
    X0_75("0.75x", PlayerConstants.PlaybackRate.RATE_0_75),
    X1("1x", PlayerConstants.PlaybackRate.RATE_1),
    X1_25("1.25x", PlayerConstants.PlaybackRate.RATE_1_25),
    X1_5("1.5x", PlayerConstants.PlaybackRate.RATE_1_5),
    X2("2x", PlayerConstants.PlaybackRate.RATE_2)
}

enum class AppTab {
    HOME,
    QUEUE,
    HISTORY,
    YOU
}

enum class HomeFilter(val label: String) {
    ALL("All"),
    FEATURED("Featured"),
    RECENT("Recent")
}

data class ClipPlayUiState(
    val urlInput: String = "",
    val parsedPreview: ParsedVideo? = null,
    val currentVideo: VideoEntry? = null,
    val isPlayerExpanded: Boolean = true,
    val queue: List<VideoEntry> = emptyList(),
    val history: List<VideoEntry> = emptyList(),
    val activeTab: AppTab = AppTab.HOME,
    val homeFilter: HomeFilter = HomeFilter.ALL,
    val instantPaste: Boolean = true,
    val defaultLoop: Boolean = false,
    val defaultMute: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isMuted: Boolean = false,
    val isLooping: Boolean = false,
    val isControlsLocked: Boolean = false,
    val playbackSpeed: PlaybackSpeed = PlaybackSpeed.X1,
    val currentSecond: Float = 0f,
    val durationSecond: Float = 0f,
    val errorMessage: String? = null
)

object FeaturedVideos {
    val samples: List<VideoEntry> = listOf(
        VideoEntry(
            uid = "featured_bbb",
            id = "aqz-KE-bpKQ",
            title = "Big Buck Bunny 60fps 4K - Official Blender Foundation Short Film",
            authorName = "Blender",
            format = "Watch URL",
            startSeconds = 0f,
            timestampLabel = "4K 60fps",
            durationLabel = "10:35"
        ),
        VideoEntry(
            uid = "featured_sintel",
            id = "eRsGyueVLvQ",
            title = "Sintel - Open Movie by Blender Foundation",
            authorName = "Blender",
            format = "Watch URL",
            startSeconds = 0f,
            timestampLabel = "Open Movie",
            durationLabel = "14:48"
        ),
        VideoEntry(
            uid = "featured_tos",
            id = "R6MlUcmOul8",
            title = "Tears of Steel - Blender VFX Open Movie",
            authorName = "Blender",
            format = "Watch URL",
            startSeconds = 0f,
            timestampLabel = "Sci-Fi Short",
            durationLabel = "12:14"
        )
    )
}
