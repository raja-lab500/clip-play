package com.clipplay.app

import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.clipplay.app.model.AppTab
import com.clipplay.app.ui.ClipPlayScreen
import com.clipplay.app.ui.theme.ClipPlayTheme
import com.clipplay.app.viewmodel.PlayerViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: PlayerViewModel by viewModels()

    private var fullscreenView by mutableStateOf<View?>(null)
    private var exitFullscreenCallback: (() -> Unit)? = null

    private val backPressedCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            val state = viewModel.uiState.value
            when {
                fullscreenView != null -> {
                    exitFullscreenCallback?.invoke() ?: clearFullscreenState()
                }
                state.currentVideo != null && state.isPlayerExpanded -> {
                    viewModel.minimizePlayer()
                }
                state.activeTab != AppTab.HOME -> {
                    viewModel.selectTab(AppTab.HOME)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            handleShareIntent(intent)
        }

        onBackPressedDispatcher.addCallback(this, backPressedCallback)

        setContent {
            ClipPlayTheme {
                val uiState by viewModel.uiState.collectAsState()
                val shouldInterceptBack = fullscreenView != null ||
                    (uiState.currentVideo != null && uiState.isPlayerExpanded) ||
                    uiState.activeTab != AppTab.HOME

                SideEffect {
                    backPressedCallback.isEnabled = shouldInterceptBack
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    ClipPlayScreen(
                        viewModel = viewModel,
                        onEnterFullscreen = { view, exitCallback ->
                            fullscreenView = view
                            exitFullscreenCallback = exitCallback
                            backPressedCallback.isEnabled = true
                            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                            hideSystemBars()
                        },
                        onExitFullscreen = {
                            clearFullscreenState()
                        }
                    )

                    fullscreenView?.let { fsView ->
                        key(fsView) {
                            AndroidView(
                                factory = { ctx ->
                                    FrameLayout(ctx).apply {
                                        setBackgroundColor(Color.BLACK)
                                        (fsView.parent as? ViewGroup)?.removeView(fsView)
                                        addView(
                                            fsView,
                                            FrameLayout.LayoutParams(
                                                ViewGroup.LayoutParams.MATCH_PARENT,
                                                ViewGroup.LayoutParams.MATCH_PARENT
                                            )
                                        )
                                    }
                                },
                                onRelease = { container ->
                                    container.removeAllViews()
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
    }

    override fun onDestroy() {
        fullscreenView = null
        exitFullscreenCallback = null
        backPressedCallback.isEnabled = false
        super.onDestroy()
    }

    private fun clearFullscreenState() {
        fullscreenView = null
        exitFullscreenCallback = null
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        showSystemBars()
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val type = intent.type
        if (type != null && !type.startsWith("text/", ignoreCase = true)) return

        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()
            ?: return
        viewModel.handleIncomingShareText(sharedText)
    }

    private fun hideSystemBars() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun showSystemBars() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.show(WindowInsetsCompat.Type.systemBars())
    }
}
