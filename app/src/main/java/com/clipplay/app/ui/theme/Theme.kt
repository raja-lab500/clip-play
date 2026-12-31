package com.clipplay.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val OledBlack = Color(0xFF000000)
val SurfaceCard = Color(0xFF121214)
val SurfaceElevated = Color(0xFF1C1C20)
val SurfaceOverlay = Color(0xCC000000)
val DividerDark = Color(0xFF1F1F23)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFA1A1AA)
val TextMuted = Color(0xFF71717A)

val YouTubeRed = Color(0xFFFF0033)
val Crimson600 = Color(0xFFE11D48)
val Crimson500 = Color(0xFFEF4444)
val Emerald400 = Color(0xFF34D399)
val Amber400 = Color(0xFFFBBF24)

private val ClipPlayDarkScheme = darkColorScheme(
    primary = YouTubeRed,
    onPrimary = Color.White,
    secondary = SurfaceElevated,
    onSecondary = TextPrimary,
    background = OledBlack,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = DividerDark
)

@Composable
fun ClipPlayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClipPlayDarkScheme,
        content = content
    )
}
