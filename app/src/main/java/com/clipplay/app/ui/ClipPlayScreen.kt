package com.clipplay.app.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.clipplay.app.model.AppTab
import com.clipplay.app.model.ClipPlayUiState
import com.clipplay.app.model.FeaturedVideos
import com.clipplay.app.model.HomeFilter
import com.clipplay.app.model.PlaybackSpeed
import com.clipplay.app.model.VideoEntry
import com.clipplay.app.ui.components.ClipPlayIcons
import com.clipplay.app.ui.components.ClipPlayPlayerController
import com.clipplay.app.ui.components.MiniPlayerChrome
import com.clipplay.app.ui.components.PersistentYouTubePlayer
import com.clipplay.app.ui.components.WatchPlayerControls
import com.clipplay.app.ui.theme.DividerDark
import com.clipplay.app.ui.theme.OledBlack
import com.clipplay.app.ui.theme.SurfaceCard
import com.clipplay.app.ui.theme.SurfaceElevated
import com.clipplay.app.ui.theme.SurfaceOverlay
import com.clipplay.app.ui.theme.TextMuted
import com.clipplay.app.ui.theme.TextPrimary
import com.clipplay.app.ui.theme.TextSecondary
import com.clipplay.app.ui.theme.YouTubeRed
import com.clipplay.app.viewmodel.PlayerViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClipPlayScreen(
    viewModel: PlayerViewModel,
    onEnterFullscreen: (View, () -> Unit) -> Unit,
    onExitFullscreen: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val playerController = remember { ClipPlayPlayerController() }

    var showAddSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun hideKeyboard() {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    fun handleQuickPaste(forcePlay: Boolean = false) {
        hideKeyboard()
        val text = clipboard.getText()?.text
        if (text.isNullOrBlank()) {
            showMessage("Clipboard is empty")
            return
        }
        val ok = viewModel.onPasteText(text, forcePlay = forcePlay)
        when {
            ok && (forcePlay || uiState.instantPaste) -> showMessage("Playing link")
            ok -> showMessage("Link pasted")
            else -> showMessage("Not a valid YouTube link")
        }
    }

    fun openExternalYouTube(videoId: String) {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.youtube.com/watch?v=$videoId")
        )
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            showMessage("No app found to open YouTube links")
        }
    }

    fun shareVideo(entry: VideoEntry) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, entry.cleanUrl)
            type = "text/plain"
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, "Share video"))
        } catch (_: ActivityNotFoundException) {
            showMessage("Unable to open share sheet")
        }
    }

    val currentVideo = uiState.currentVideo
    val isMiniVisible = currentVideo != null && !uiState.isPlayerExpanded
    val isWatchExpanded = currentVideo != null && uiState.isPlayerExpanded

    Scaffold(
        containerColor = OledBlack,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (isMiniVisible) 64.dp else 8.dp)
            )
        },
        bottomBar = {
            ClipPlayBottomBar(
                activeTab = uiState.activeTab,
                queueCount = uiState.queue.size,
                onTabSelected = { tab ->
                    hideKeyboard()
                    if (isWatchExpanded) {
                        viewModel.minimizePlayer()
                    }
                    viewModel.selectTab(tab)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OledBlack)
                .padding(innerPadding)
                .imePadding()
        ) {
            // Layer 1: Either active tab screen OR full expanded Watch page
            if (isWatchExpanded && currentVideo != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(OledBlack)
                ) {
                    // Reserve exact 16:9 slot for the persistent video player drawn on Layer 3
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        WatchPlayerControls(
                            uiState = uiState,
                            video = currentVideo,
                            hasPlayer = playerController.player != null,
                            onPlayPause = {
                                if (uiState.isPlaying) playerController.pause() else playerController.play()
                            },
                            onRewind10 = {
                                val target = (uiState.currentSecond - 10f).coerceAtLeast(0f)
                                viewModel.onPlayerProgress(target)
                                playerController.seekTo(target)
                            },
                            onForward10 = {
                                val raw = uiState.currentSecond + 10f
                                val target = if (uiState.durationSecond > 0f) {
                                    raw.coerceAtMost(uiState.durationSecond)
                                } else {
                                    raw
                                }
                                viewModel.onPlayerProgress(target)
                                playerController.seekTo(target)
                            },
                            onNext = {
                                if (!viewModel.playNextInQueue()) {
                                    showMessage("Queue is empty")
                                }
                            },
                            onToggleMute = {
                                if (uiState.isMuted) playerController.unMute() else playerController.mute()
                                viewModel.toggleMute()
                            },
                            onToggleLoop = viewModel::toggleLoop,
                            onToggleLock = viewModel::toggleControlsLock,
                            onOpenSpeedSheet = { showSpeedSheet = true },
                            onCopyLink = {
                                clipboard.setText(AnnotatedString(currentVideo.cleanUrl))
                                showMessage("Link copied")
                            },
                            onShareLink = { shareVideo(currentVideo) },
                            onOpenInYouTube = { openExternalYouTube(currentVideo.id) },
                            onMinimize = viewModel::minimizePlayer
                        )

                        uiState.errorMessage?.let { err ->
                            ErrorBanner(
                                message = err,
                                onDismiss = viewModel::dismissError,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }

                        HorizontalDivider(color = DividerDark, thickness = 0.5.dp)

                        // Watch Page Up Next / Recommended feed
                        val upNextItems = if (uiState.queue.isNotEmpty()) {
                            uiState.queue
                        } else {
                            FeaturedVideos.samples.filterNot { it.id == currentVideo.id }
                        }
                        val sectionTitle = if (uiState.queue.isNotEmpty()) "Up Next" else "Suggested"

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sectionTitle,
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(onClick = { showAddSheet = true }) {
                                Text("Add link", color = TextSecondary, fontSize = 12.sp)
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            upNextItems.forEachIndexed { idx, entry ->
                                key(entry.uid) {
                                    CompactVideoCard(
                                        entry = entry,
                                        badgeText = if (uiState.queue.isNotEmpty()) "#${idx + 1}" else entry.durationLabel,
                                        onPlay = {
                                            if (uiState.queue.isNotEmpty()) {
                                                viewModel.playQueueItem(entry.uid)
                                            } else {
                                                viewModel.playEntry(entry)
                                            }
                                        },
                                        trailingIcon = if (uiState.queue.isNotEmpty()) {
                                            Icons.Rounded.DeleteOutline
                                        } else {
                                            Icons.AutoMirrored.Rounded.PlaylistAdd
                                        },
                                        trailingContentDescription = if (uiState.queue.isNotEmpty()) "Remove" else "Queue",
                                        onTrailingAction = {
                                            if (uiState.queue.isNotEmpty()) {
                                                viewModel.removeFromQueue(entry.uid)
                                            } else {
                                                viewModel.addEntryToQueue(entry)
                                                showMessage("Added to queue")
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                    }
                }
            } else {
                // Tab scaffold content (Home / Queue / History / You)
                Column(modifier = Modifier.fillMaxSize()) {
                    ClipPlayTopBar(
                        activeTab = uiState.activeTab,
                        onAddClick = { showAddSheet = true },
                        onPasteClick = { handleQuickPaste(forcePlay = false) }
                    )

                    val bottomSafeSpace = if (isMiniVisible) 74.dp else 16.dp

                    when (uiState.activeTab) {
                        AppTab.HOME -> HomeTabContent(
                            uiState = uiState,
                            bottomPadding = bottomSafeSpace,
                            onUrlChange = viewModel::onUrlInputChange,
                            onPlayInput = {
                                if (viewModel.playFromInput()) hideKeyboard()
                            },
                            onQueueInput = {
                                if (viewModel.addCurrentInputToQueue()) {
                                    hideKeyboard()
                                    showMessage("Added to queue")
                                }
                            },
                            onPasteClick = { handleQuickPaste(forcePlay = false) },
                            onFilterSelected = viewModel::selectHomeFilter,
                            onPlayVideo = { entry ->
                                hideKeyboard()
                                viewModel.playEntry(entry)
                            },
                            onQueueVideo = { entry ->
                                viewModel.addEntryToQueue(entry)
                                showMessage("Added to queue")
                            },
                            onShareVideo = ::shareVideo,
                            onDismissError = viewModel::dismissError
                        )

                        AppTab.QUEUE -> QueueTabContent(
                            queue = uiState.queue,
                            bottomPadding = bottomSafeSpace,
                            onAddLinkClick = { showAddSheet = true },
                            onPlayItem = { viewModel.playQueueItem(it.uid) },
                            onMoveUp = { viewModel.moveQueueItemUp(it.uid) },
                            onRemove = { viewModel.removeFromQueue(it.uid) },
                            onClearAll = {
                                viewModel.clearQueue()
                                showMessage("Queue cleared")
                            }
                        )

                        AppTab.HISTORY -> HistoryTabContent(
                            history = uiState.history,
                            bottomPadding = bottomSafeSpace,
                            onPlayItem = { viewModel.playEntry(it) },
                            onAddToQueue = {
                                viewModel.addEntryToQueue(it)
                                showMessage("Added to queue")
                            },
                            onRemoveItem = { viewModel.removeFromHistory(it.uid) },
                            onClearAll = {
                                viewModel.clearHistory()
                                showMessage("History cleared")
                            }
                        )

                        AppTab.YOU -> YouTabContent(
                            uiState = uiState,
                            bottomPadding = bottomSafeSpace,
                            onToggleAutoPlay = {
                                val enabled = viewModel.toggleInstantPaste()
                                showMessage(if (enabled) "Auto-Play on Paste ON" else "Auto-Play on Paste OFF")
                            },
                            onToggleDefaultLoop = {
                                val enabled = viewModel.toggleDefaultLoop()
                                showMessage(if (enabled) "Default Loop ON" else "Default Loop OFF")
                            },
                            onToggleDefaultMute = {
                                val enabled = viewModel.toggleDefaultMute()
                                if (enabled) playerController.mute() else playerController.unMute()
                                showMessage(if (enabled) "Start Muted ON" else "Start Muted OFF")
                            },
                            onOpenSpeedSheet = { showSpeedSheet = true },
                            onClearQueue = {
                                viewModel.clearQueue()
                                showMessage("Queue cleared")
                            },
                            onClearHistory = {
                                viewModel.clearHistory()
                                showMessage("History cleared")
                            }
                        )
                    }
                }
            }

            // Layer 2: Mini-player bar background & controls (when minimized)
            if (isMiniVisible && currentVideo != null) {
                MiniPlayerChrome(
                    video = currentVideo,
                    isPlaying = uiState.isPlaying,
                    currentSecond = uiState.currentSecond,
                    durationSecond = uiState.durationSecond,
                    hasPlayer = playerController.player != null,
                    onExpand = viewModel::expandPlayer,
                    onPlayPause = {
                        if (uiState.isPlaying) playerController.pause() else playerController.play()
                    },
                    onDismiss = viewModel::dismissCurrentVideo,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Layer 3: Single persistent YouTubePlayerView instance (NEVER reparented or recreated!)
            if (currentVideo != null) {
                val playerModifier = if (isWatchExpanded) {
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                } else {
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 2.dp)
                        .height(60.dp)
                        .aspectRatio(16f / 9f)
                }

                PersistentYouTubePlayer(
                    uiState = uiState,
                    controller = playerController,
                    onStateChanged = viewModel::onPlayerStateChanged,
                    onProgress = viewModel::onPlayerProgress,
                    onDuration = viewModel::onPlayerDuration,
                    onError = viewModel::onPlayerError,
                    onPlaybackRateChanged = viewModel::onPlaybackRateChanged,
                    onPlayNextInQueue = { viewModel.playNextInQueue() },
                    onEnterFullscreen = onEnterFullscreen,
                    onExitFullscreen = onExitFullscreen,
                    modifier = playerModifier
                )

                // Tap shield when minimized so tapping the tiny video expands instead of hitting iframe UI
                if (isMiniVisible) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 2.dp)
                            .height(60.dp)
                            .aspectRatio(16f / 9f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = viewModel::expandPlayer
                            )
                    )
                }

                // Touch shield on player stage while Locked
                if (isWatchExpanded && uiState.isControlsLocked) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { showMessage("Tap Locked below to unlock") }
                            )
                    ) {
                        Surface(
                            onClick = viewModel::toggleControlsLock,
                            shape = RoundedCornerShape(999.dp),
                            color = SurfaceOverlay,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = ClipPlayIcons.Lock,
                                    contentDescription = "Unlock",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text("Unlock", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Paste Link Bottom Sheet
    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Add YouTube Link",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = uiState.urlInput,
                    onValueChange = viewModel::onUrlInputChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = {
                        Text("Paste link or 11-char ID", color = TextMuted, fontSize = 14.sp)
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Link, contentDescription = null, tint = TextSecondary)
                    },
                    trailingIcon = {
                        if (uiState.urlInput.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onUrlInputChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear", tint = TextSecondary)
                            }
                        } else {
                            IconButton(onClick = {
                                val text = clipboard.getText()?.text
                                if (text.isNullOrBlank()) {
                                    showMessage("Clipboard is empty")
                                } else {
                                    viewModel.onUrlInputChange(text)
                                }
                            }) {
                                Icon(
                                    Icons.Rounded.ContentPaste,
                                    contentDescription = "Paste",
                                    tint = TextPrimary
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = {
                        if (viewModel.playFromInput()) {
                            hideKeyboard()
                            showAddSheet = false
                        }
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = YouTubeRed,
                        unfocusedBorderColor = DividerDark,
                        focusedContainerColor = SurfaceElevated,
                        unfocusedContainerColor = SurfaceElevated,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (viewModel.playFromInput()) {
                                hideKeyboard()
                                showAddSheet = false
                            } else {
                                showMessage("Enter a valid YouTube link")
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = YouTubeRed),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = ClipPlayIcons.Play,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Play", fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (viewModel.addCurrentInputToQueue()) {
                                hideKeyboard()
                                showAddSheet = false
                                showMessage("Added to queue")
                            } else {
                                showMessage("Enter a valid YouTube link")
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        border = null,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceElevated,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Queue", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    // Playback Speed Bottom Sheet
    if (showSpeedSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSpeedSheet = false },
            sheetState = sheetState,
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Playback Speed",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
                PlaybackSpeed.entries.forEach { speed ->
                    val selected = speed == uiState.playbackSpeed
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showSpeedSheet = false
                                playerController.setPlaybackSpeed(speed)
                                viewModel.setPlaybackSpeed(speed)
                            }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (speed == PlaybackSpeed.X1) "Normal (1x)" else speed.label,
                            color = if (selected) TextPrimary else TextSecondary,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = YouTubeRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClipPlayTopBar(
    activeTab: AppTab,
    onAddClick: () -> Unit,
    onPasteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(OledBlack)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (activeTab == AppTab.HOME) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = YouTubeRed,
                    modifier = Modifier.size(width = 28.dp, height = 20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = ClipPlayIcons.Play,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Text(
                    text = "ClipPlay",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
            }
        } else {
            val title = when (activeTab) {
                AppTab.QUEUE -> "Up Next"
                AppTab.HISTORY -> "History"
                AppTab.YOU -> "You"
                AppTab.HOME -> "ClipPlay"
            }
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (activeTab == AppTab.HOME) {
                IconButton(onClick = onPasteClick) {
                    Icon(
                        imageVector = Icons.Rounded.ContentPaste,
                        contentDescription = "Paste & Play",
                        tint = TextPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            IconButton(onClick = onAddClick) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add link",
                    tint = TextPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun ClipPlayBottomBar(
    activeTab: AppTab,
    queueCount: Int,
    onTabSelected: (AppTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(OledBlack)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = DividerDark, thickness = 0.6.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = "Home",
                icon = if (activeTab == AppTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                selected = activeTab == AppTab.HOME,
                badgeCount = 0,
                onClick = { onTabSelected(AppTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                label = "Queue",
                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                selected = activeTab == AppTab.QUEUE,
                badgeCount = queueCount,
                onClick = { onTabSelected(AppTab.QUEUE) },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                label = "History",
                icon = Icons.Rounded.History,
                selected = activeTab == AppTab.HISTORY,
                badgeCount = 0,
                onClick = { onTabSelected(AppTab.HISTORY) },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                label = "You",
                icon = if (activeTab == AppTab.YOU) Icons.Rounded.Person else Icons.Outlined.Person,
                selected = activeTab == AppTab.YOU,
                badgeCount = 0,
                onClick = { onTabSelected(AppTab.YOU) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) TextPrimary else TextMuted
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(YouTubeRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun HomeTabContent(
    uiState: ClipPlayUiState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onUrlChange: (String) -> Unit,
    onPlayInput: () -> Unit,
    onQueueInput: () -> Unit,
    onPasteClick: () -> Unit,
    onFilterSelected: (HomeFilter) -> Unit,
    onPlayVideo: (VideoEntry) -> Unit,
    onQueueVideo: (VideoEntry) -> Unit,
    onShareVideo: (VideoEntry) -> Unit,
    onDismissError: () -> Unit
) {
    val feedItems = when (uiState.homeFilter) {
        HomeFilter.ALL -> {
            val recent = uiState.history.take(6)
            val recentIds = recent.map { it.id }.toSet()
            recent + FeaturedVideos.samples.filterNot { it.id in recentIds }
        }
        HomeFilter.FEATURED -> FeaturedVideos.samples
        HomeFilter.RECENT -> uiState.history
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sleek pill URL input bar
        item {
            PillLinkBar(
                value = uiState.urlInput,
                onValueChange = onUrlChange,
                onPlay = onPlayInput,
                onQueue = onQueueInput,
                onPaste = onPasteClick
            )
        }

        // Error banner (only when an error exists)
        uiState.errorMessage?.let { err ->
            item {
                ErrorBanner(message = err, onDismiss = onDismissError)
            }
        }

        // YouTube-style filter pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeFilter.entries.forEach { filter ->
                    val selected = filter == uiState.homeFilter
                    Surface(
                        onClick = { onFilterSelected(filter) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) TextPrimary else SurfaceElevated
                    ) {
                        Text(
                            text = filter.label,
                            color = if (selected) OledBlack else TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        if (feedItems.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No recent videos",
                    subtitle = "Paste a YouTube link above to start watching."
                )
            }
        } else {
            items(feedItems, key = { "${uiState.homeFilter.name}_${it.uid}" }) { entry ->
                FeedVideoCard(
                    entry = entry,
                    onPlay = { onPlayVideo(entry) },
                    onQueue = { onQueueVideo(entry) },
                    onShare = { onShareVideo(entry) }
                )
            }
        }
    }
}

@Composable
private fun PillLinkBar(
    value: String,
    onValueChange: (String) -> Unit,
    onPlay: () -> Unit,
    onQueue: () -> Unit,
    onPaste: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = SurfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Link,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = "Paste YouTube link...",
                        color = TextMuted,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(YouTubeRed),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { onPlay() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (value.isNotBlank()) {
                IconButton(onClick = { onValueChange("") }, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = "Clear",
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onQueue, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = "Add to queue",
                        tint = TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Surface(
                    onClick = onPlay,
                    shape = CircleShape,
                    color = YouTubeRed,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = ClipPlayIcons.Play,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                Surface(
                    onClick = onPaste,
                    shape = RoundedCornerShape(999.dp),
                    color = SurfaceElevated
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = "Paste",
                            tint = TextPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Paste",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

/**
 * YouTube-inspired dark card feed item (full-bleed 16:9 thumbnail + translucent badge pill +
 * circular channel avatar + bold title + clean icon actions, zero cluttered boxes).
 */
@Composable
private fun FeedVideoCard(
    entry: VideoEntry,
    onPlay: () -> Unit,
    onQueue: () -> Unit,
    onShare: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(SurfaceElevated)
            ) {
                AsyncImage(
                    model = entry.thumbnailUrl,
                    contentDescription = entry.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                val badge = entry.durationLabel.ifBlank { entry.timestampLabel }
                if (badge.isNotBlank()) {
                    Text(
                        text = badge,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .background(SurfaceOverlay, RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 10.dp)
            ) {
                Text(
                    text = entry.title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val avatarLabel = entry.authorName.firstOrNull()?.uppercaseChar()?.toString() ?: "Y"
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(SurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = avatarLabel,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val subtitleTop = entry.authorName.ifBlank { "YouTube" }
                        val subtitleBottom = listOf(entry.format, entry.timestampLabel)
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                        Text(
                            text = subtitleTop,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitleBottom.isNotBlank()) {
                            Text(
                                text = subtitleBottom,
                                color = TextMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(onClick = onQueue) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            contentDescription = "Add to queue",
                            tint = TextSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share link",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueTabContent(
    queue: List<VideoEntry>,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onAddLinkClick: () -> Unit,
    onPlayItem: (VideoEntry) -> Unit,
    onMoveUp: (VideoEntry) -> Unit,
    onRemove: (VideoEntry) -> Unit,
    onClearAll: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (queue.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Queue is empty",
                    subtitle = "Tap + to line up videos to play next.",
                    actionLabel = "Add link",
                    onAction = onAddLinkClick
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${queue.size} video${if (queue.size == 1) "" else "s"}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    TextButton(onClick = onClearAll) {
                        Text("Clear", color = YouTubeRed, fontSize = 13.sp)
                    }
                }
            }

            itemsIndexed(queue, key = { _, item -> item.uid }) { index, entry ->
                CompactVideoCard(
                    entry = entry,
                    badgeText = "#${index + 1}",
                    onPlay = { onPlayItem(entry) },
                    secondaryIcon = if (index > 0) Icons.Rounded.ArrowUpward else null,
                    secondaryContentDescription = "Move up",
                    onSecondaryAction = if (index > 0) ({ onMoveUp(entry) }) else null,
                    trailingIcon = Icons.Rounded.Close,
                    trailingContentDescription = "Remove from queue",
                    onTrailingAction = { onRemove(entry) }
                )
            }
        }
    }
}

@Composable
private fun HistoryTabContent(
    history: List<VideoEntry>,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onPlayItem: (VideoEntry) -> Unit,
    onAddToQueue: (VideoEntry) -> Unit,
    onRemoveItem: (VideoEntry) -> Unit,
    onClearAll: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (history.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No watch history yet",
                    subtitle = "Videos you play appear here for quick replay."
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    TextButton(onClick = onClearAll) {
                        Text("Clear all", color = YouTubeRed, fontSize = 13.sp)
                    }
                }
            }

            items(history, key = { it.uid }) { entry ->
                CompactVideoCard(
                    entry = entry,
                    badgeText = entry.durationLabel,
                    onPlay = { onPlayItem(entry) },
                    secondaryIcon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    secondaryContentDescription = "Add to queue",
                    onSecondaryAction = { onAddToQueue(entry) },
                    trailingIcon = Icons.Rounded.DeleteOutline,
                    trailingContentDescription = "Remove from history",
                    onTrailingAction = { onRemoveItem(entry) }
                )
            }
        }
    }
}

@Composable
private fun YouTabContent(
    uiState: ClipPlayUiState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onToggleAutoPlay: () -> Unit,
    onToggleDefaultLoop: () -> Unit,
    onToggleDefaultMute: () -> Unit,
    onOpenSpeedSheet: () -> Unit,
    onClearQueue: () -> Unit,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Minimal stats strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile("Watched", uiState.history.size.toString(), Modifier.weight(1f))
            StatTile("Queue", uiState.queue.size.toString(), Modifier.weight(1f))
            StatTile("Speed", uiState.playbackSpeed.label, Modifier.weight(1f))
        }

        // Preferences group
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceCard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                SettingsToggleRow(
                    title = "Auto-Play on Paste",
                    subtitle = "Start playing as soon as you paste a link",
                    checked = uiState.instantPaste,
                    onCheckedChange = { onToggleAutoPlay() }
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsToggleRow(
                    title = "Loop by Default",
                    subtitle = "Replay videos automatically when they finish",
                    checked = uiState.defaultLoop,
                    onCheckedChange = { onToggleDefaultLoop() }
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsToggleRow(
                    title = "Start Muted",
                    subtitle = "Mute new videos when the app launches",
                    checked = uiState.defaultMute,
                    onCheckedChange = { onToggleDefaultMute() }
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenSpeedSheet)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Default Speed", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("Applied to every video you play", color = TextMuted, fontSize = 12.sp)
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SurfaceElevated
                    ) {
                        Text(
                            text = uiState.playbackSpeed.label,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Share-to-Play hint
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceCard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Share to ClipPlay", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap Share in the YouTube app or any browser and pick ClipPlay to play instantly.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        // Data management
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceCard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                SettingsActionRow(
                    title = "Clear Watch History",
                    enabled = uiState.history.isNotEmpty(),
                    onClick = onClearHistory
                )
                HorizontalDivider(color = DividerDark, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsActionRow(
                    title = "Clear Up Next Queue",
                    enabled = uiState.queue.isNotEmpty(),
                    onClick = onClearQueue
                )
            }
        }

        Text(
            text = "ClipPlay v1.1.0",
            color = TextMuted,
            fontSize = 11.sp,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 4.dp)
        )
    }
}

@Composable
private fun CompactVideoCard(
    entry: VideoEntry,
    badgeText: String,
    onPlay: () -> Unit,
    secondaryIcon: ImageVector? = null,
    secondaryContentDescription: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    trailingIcon: ImageVector,
    trailingContentDescription: String,
    onTrailingAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceElevated)
            ) {
                AsyncImage(
                    model = entry.compactThumbnailUrl,
                    contentDescription = entry.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (badgeText.isNotBlank()) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .background(SurfaceOverlay, RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                val meta = listOf(entry.authorName, entry.timestampLabel)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                    .ifBlank { entry.format }
                Text(
                    text = meta,
                    color = TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (secondaryIcon != null && onSecondaryAction != null) {
                IconButton(onClick = onSecondaryAction, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = secondaryIcon,
                        contentDescription = secondaryContentDescription,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            IconButton(onClick = onTrailingAction, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = trailingContentDescription,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(text = label, color = TextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(text = subtitle, color = TextMuted, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = YouTubeRed,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = SurfaceElevated,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = if (enabled) YouTubeRed else TextMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun EmptyStateCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(text = subtitle, color = TextMuted, fontSize = 12.sp)
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = YouTubeRed)
                ) {
                    Text(actionLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = YouTubeRed.copy(alpha = 0.14f),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                color = Color(0xFFFFB4B4),
                fontSize = 12.sp,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Clear,
                    contentDescription = "Dismiss",
                    tint = Color(0xFFFFB4B4),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
