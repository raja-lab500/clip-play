package com.clipplay.app.ui.components

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.clipplay.app.model.ClipPlayUiState
import com.clipplay.app.model.PlaybackSpeed
import com.clipplay.app.model.VideoEntry
import com.clipplay.app.ui.theme.DividerDark
import com.clipplay.app.ui.theme.OledBlack
import com.clipplay.app.ui.theme.SurfaceCard
import com.clipplay.app.ui.theme.SurfaceElevated
import com.clipplay.app.ui.theme.TextMuted
import com.clipplay.app.ui.theme.TextPrimary
import com.clipplay.app.ui.theme.TextSecondary
import com.clipplay.app.ui.theme.YouTubeRed
import com.clipplay.app.util.YouTubeUrlParser
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.FullscreenListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

@Stable
class ClipPlayPlayerController {
    var player: YouTubePlayer? by mutableStateOf(null)
        internal set
    internal var pendingRate: PlayerConstants.PlaybackRate? = null

    fun play() {
        player?.play()
    }

    fun pause() {
        player?.pause()
    }

    fun seekTo(seconds: Float) {
        player?.seekTo(seconds)
    }

    fun mute() {
        player?.mute()
    }

    fun unMute() {
        player?.unMute()
    }

    fun setPlaybackSpeed(speed: PlaybackSpeed) {
        pendingRate = null
        player?.setPlaybackRate(speed.rate)
    }
}

/**
 * Single persistent YouTubePlayerView instance that stays alive while switching tabs
 * or morphing between the full 16:9 watch stage and the compact bottom mini-player.
 */
@Composable
fun PersistentYouTubePlayer(
    uiState: ClipPlayUiState,
    controller: ClipPlayPlayerController,
    onStateChanged: (PlayerConstants.PlayerState) -> Unit,
    onProgress: (Float) -> Unit,
    onDuration: (Float) -> Unit,
    onError: (PlayerConstants.PlayerError) -> Unit,
    onPlaybackRateChanged: (PlayerConstants.PlaybackRate) -> Unit,
    onPlayNextInQueue: () -> Unit,
    onEnterFullscreen: (View, () -> Unit) -> Unit,
    onExitFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context: Context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentVideo = uiState.currentVideo

    var lastLoadedUid by remember { mutableStateOf<String?>(null) }
    var isInFullscreen by remember { mutableStateOf(false) }

    val latestIsLooping by rememberUpdatedState(uiState.isLooping)
    val latestOnStateChanged by rememberUpdatedState(onStateChanged)
    val latestOnProgress by rememberUpdatedState(onProgress)
    val latestOnDuration by rememberUpdatedState(onDuration)
    val latestOnError by rememberUpdatedState(onError)
    val latestOnPlaybackRateChanged by rememberUpdatedState(onPlaybackRateChanged)
    val latestOnPlayNextInQueue by rememberUpdatedState(onPlayNextInQueue)
    val latestOnEnterFullscreen by rememberUpdatedState(onEnterFullscreen)
    val latestOnExitFullscreen by rememberUpdatedState(onExitFullscreen)

    val playerView = remember(context) {
        YouTubePlayerView(context).apply {
            enableAutomaticInitialization = false
            addFullscreenListener(object : FullscreenListener {
                override fun onEnterFullscreen(fullscreenView: View, exitFullscreen: () -> Unit) {
                    isInFullscreen = true
                    latestOnEnterFullscreen(fullscreenView, exitFullscreen)
                }

                override fun onExitFullscreen() {
                    isInFullscreen = false
                    latestOnExitFullscreen()
                }
            })

            // Passing context sets the app package referrer automatically, preventing YouTube Error 153
            val options = IFramePlayerOptions.Builder(context)
                .controls(1)
                .fullscreen(1)
                .rel(0)
                .build()

            initialize(
                object : AbstractYouTubePlayerListener() {
                    override fun onReady(player: YouTubePlayer) {
                        controller.player = player
                    }

                    override fun onStateChange(
                        player: YouTubePlayer,
                        state: PlayerConstants.PlayerState
                    ) {
                        latestOnStateChanged(state)
                        if (state == PlayerConstants.PlayerState.PLAYING) {
                            controller.pendingRate?.let { desiredRate ->
                                controller.pendingRate = null
                                player.setPlaybackRate(desiredRate)
                            }
                        } else if (state == PlayerConstants.PlayerState.ENDED) {
                            if (latestIsLooping) {
                                player.seekTo(0f)
                                player.play()
                            } else {
                                latestOnPlayNextInQueue()
                            }
                        }
                    }

                    override fun onPlaybackRateChange(
                        player: YouTubePlayer,
                        playbackRate: PlayerConstants.PlaybackRate
                    ) {
                        if (controller.pendingRate == null) {
                            latestOnPlaybackRateChanged(playbackRate)
                        }
                    }

                    override fun onCurrentSecond(player: YouTubePlayer, second: Float) {
                        latestOnProgress(second)
                    }

                    override fun onVideoDuration(player: YouTubePlayer, duration: Float) {
                        latestOnDuration(duration)
                    }

                    override fun onError(
                        player: YouTubePlayer,
                        error: PlayerConstants.PlayerError
                    ) {
                        latestOnError(error)
                    }
                },
                options
            )
        }
    }

    DisposableEffect(lifecycleOwner, playerView) {
        lifecycleOwner.lifecycle.addObserver(playerView)
        onDispose {
            if (isInFullscreen) {
                isInFullscreen = false
                latestOnExitFullscreen()
            }
            lifecycleOwner.lifecycle.removeObserver(playerView)
            playerView.release()
            controller.player = null
            controller.pendingRate = null
            lastLoadedUid = null
        }
    }

    LaunchedEffect(currentVideo?.uid, controller.player) {
        val player = controller.player ?: return@LaunchedEffect
        val video = currentVideo ?: return@LaunchedEffect
        if (lastLoadedUid != video.uid) {
            lastLoadedUid = video.uid
            controller.pendingRate = uiState.playbackSpeed.rate
            player.loadVideo(video.id, video.startSeconds)
            player.setPlaybackRate(uiState.playbackSpeed.rate)
            if (uiState.isMuted) player.mute() else player.unMute()
        }
    }

    AndroidView(
        factory = {
            (playerView.parent as? ViewGroup)?.removeView(playerView)
            playerView
        },
        onRelease = { view ->
            (view.parent as? ViewGroup)?.removeView(view)
        },
        modifier = modifier.background(Color.Black)
    )
}

@Composable
fun WatchPlayerControls(
    uiState: ClipPlayUiState,
    video: VideoEntry,
    hasPlayer: Boolean,
    onPlayPause: () -> Unit,
    onRewind10: () -> Unit,
    onForward10: () -> Unit,
    onNext: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleLoop: () -> Unit,
    onToggleLock: () -> Unit,
    onOpenSpeedSheet: () -> Unit,
    onCopyLink: () -> Unit,
    onShareLink: () -> Unit,
    onOpenInYouTube: () -> Unit,
    onMinimize: () -> Unit
) {
    val locked = uiState.isControlsLocked
    val progressFraction = if (uiState.durationSecond > 0f) {
        (uiState.currentSecond / uiState.durationSecond).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(OledBlack)
    ) {
        // Slim YouTube-style red progress bar directly beneath the video stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(DividerDark)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .height(2.5.dp)
                    .background(YouTubeRed)
            )
        }

        // Timestamp line
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = YouTubeUrlParser.formatDuration(uiState.currentSecond),
                color = TextSecondary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
            if (uiState.isBuffering && hasPlayer) {
                CircularProgressIndicator(
                    color = TextSecondary,
                    strokeWidth = 1.5.dp,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = YouTubeUrlParser.formatDuration(uiState.durationSecond),
                color = TextMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        // Crisp centered transport strip using minimal rounded white icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                enabled = hasPlayer && !locked,
                onClick = onRewind10
            ) {
                Icon(
                    imageVector = ClipPlayIcons.Rewind,
                    contentDescription = "Back 10 seconds",
                    tint = if (hasPlayer && !locked) TextPrimary else TextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(26.dp)
                )
            }

            Surface(
                enabled = hasPlayer && !locked,
                onClick = onPlayPause,
                shape = CircleShape,
                color = if (hasPlayer && !locked) TextPrimary else SurfaceElevated,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (uiState.isPlaying) ClipPlayIcons.Pause else ClipPlayIcons.Play,
                        contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                        tint = if (hasPlayer && !locked) OledBlack else TextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            IconButton(
                enabled = hasPlayer && !locked,
                onClick = onForward10
            ) {
                Icon(
                    imageVector = ClipPlayIcons.FastForward,
                    contentDescription = "Forward 10 seconds",
                    tint = if (hasPlayer && !locked) TextPrimary else TextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(26.dp)
                )
            }

            IconButton(
                enabled = uiState.queue.isNotEmpty() && !locked,
                onClick = onNext
            ) {
                Icon(
                    imageVector = ClipPlayIcons.SkipNext,
                    contentDescription = "Next in queue",
                    tint = if (uiState.queue.isNotEmpty() && !locked) TextPrimary else TextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(
                enabled = hasPlayer && !locked,
                onClick = onToggleMute
            ) {
                Icon(
                    imageVector = if (uiState.isMuted) ClipPlayIcons.VolumeMute else ClipPlayIcons.VolumeOn,
                    contentDescription = if (uiState.isMuted) "Unmute" else "Mute",
                    tint = when {
                        !hasPlayer || locked -> TextMuted.copy(alpha = 0.4f)
                        uiState.isMuted -> YouTubeRed
                        else -> TextPrimary
                    },
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Video title & channel row (clean YouTube watch style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val metaParts = buildList {
                    if (video.authorName.isNotBlank()) add(video.authorName)
                    add(video.format)
                    if (video.timestampLabel.isNotBlank()) add(video.timestampLabel)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = metaParts.joinToString(" · "),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onMinimize) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Minimize player",
                    tint = TextSecondary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Minimal pill action strip (Screenshot 2 inspired — zero noisy boxes)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionPill(
                icon = Icons.Rounded.Speed,
                label = uiState.playbackSpeed.label,
                active = uiState.playbackSpeed != PlaybackSpeed.X1,
                enabled = hasPlayer && !locked,
                onClick = onOpenSpeedSheet
            )
            ActionPill(
                icon = ClipPlayIcons.Loop,
                label = "Loop",
                active = uiState.isLooping,
                enabled = !locked,
                onClick = onToggleLoop
            )
            ActionPill(
                icon = if (locked) ClipPlayIcons.Lock else ClipPlayIcons.Unlock,
                label = if (locked) "Locked" else "Lock",
                active = locked,
                enabled = true,
                onClick = onToggleLock
            )
            ActionPill(
                icon = Icons.Rounded.ContentCopy,
                label = "Copy",
                active = false,
                enabled = !locked,
                onClick = onCopyLink
            )
            ActionPill(
                icon = Icons.Rounded.Share,
                label = "Share",
                active = false,
                enabled = !locked,
                onClick = onShareLink
            )
            ActionPill(
                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                label = "YouTube",
                active = false,
                enabled = !locked,
                onClick = onOpenInYouTube
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ActionPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        enabled = enabled,
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (active) TextPrimary else SurfaceElevated
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = when {
                    active -> OledBlack
                    enabled -> TextPrimary
                    else -> TextMuted
                },
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                color = when {
                    active -> OledBlack
                    enabled -> TextPrimary
                    else -> TextMuted
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Compact YouTube-style mini-player bar sitting directly above the 4-tab bottom bar.
 * The left 106dp x 60dp slot intentionally stays transparent so the persistent
 * YouTubePlayerView renders underneath without restarting playback.
 */
@Composable
fun MiniPlayerChrome(
    video: VideoEntry,
    isPlaying: Boolean,
    currentSecond: Float,
    durationSecond: Float,
    hasPlayer: Boolean,
    onExpand: () -> Unit,
    onPlayPause: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (durationSecond > 0f) (currentSecond / durationSecond).coerceIn(0f, 1f) else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tap shield over the live 106x60 video thumbnail slot to expand cleanly
            Box(
                modifier = Modifier
                    .width(106.dp)
                    .height(60.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onExpand
                    )
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onExpand)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = video.title,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = video.authorName.ifBlank { video.format },
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(enabled = hasPlayer, onClick = onPlayPause) {
                Icon(
                    imageVector = if (isPlaying) ClipPlayIcons.Pause else ClipPlayIcons.Play,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = if (hasPlayer) TextPrimary else TextMuted,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close player",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Ultra-slim red progress strip at bottom of mini-player
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(DividerDark)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(2.dp)
                    .background(YouTubeRed)
            )
        }
    }
}
