package com.clipplay.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Minimal thick-rounded white-on-black icon set matching the user's reference style.
 */
object ClipPlayIcons {

    val Play: ImageVector by lazy {
        ImageVector.Builder("Play", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 5.2f)
                lineTo(18.8f, 12f)
                lineTo(7.5f, 18.8f)
                close()
            }
        }.build()
    }

    val Pause: ImageVector by lazy {
        ImageVector.Builder("Pause", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(6.5f, 5f)
                horizontalLineTo(10.2f)
                arcTo(1.2f, 1.2f, 0f, false, true, 11.4f, 6.2f)
                verticalLineTo(17.8f)
                arcTo(1.2f, 1.2f, 0f, false, true, 10.2f, 19f)
                horizontalLineTo(6.5f)
                arcTo(1.2f, 1.2f, 0f, false, true, 5.3f, 17.8f)
                verticalLineTo(6.2f)
                arcTo(1.2f, 1.2f, 0f, false, true, 6.5f, 5f)
                close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(13.8f, 5f)
                horizontalLineTo(17.5f)
                arcTo(1.2f, 1.2f, 0f, false, true, 18.7f, 6.2f)
                verticalLineTo(17.8f)
                arcTo(1.2f, 1.2f, 0f, false, true, 17.5f, 19f)
                horizontalLineTo(13.8f)
                arcTo(1.2f, 1.2f, 0f, false, true, 12.6f, 17.8f)
                verticalLineTo(6.2f)
                arcTo(1.2f, 1.2f, 0f, false, true, 13.8f, 5f)
                close()
            }
        }.build()
    }

    val FastForward: ImageVector by lazy {
        ImageVector.Builder("FastForward", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.2f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f)
                lineTo(11.5f, 12f)
                lineTo(4f, 17f)
                close()
            }
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.2f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.5f, 7f)
                lineTo(20f, 12f)
                lineTo(12.5f, 17f)
                close()
            }
        }.build()
    }

    val Rewind: ImageVector by lazy {
        ImageVector.Builder("Rewind", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.2f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11.5f, 7f)
                lineTo(4f, 12f)
                lineTo(11.5f, 17f)
                close()
            }
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.2f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 7f)
                lineTo(12.5f, 12f)
                lineTo(20f, 17f)
                close()
            }
        }.build()
    }

    val SkipNext: ImageVector by lazy {
        ImageVector.Builder("SkipNext", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.3f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 6.2f)
                lineTo(14.5f, 12f)
                lineTo(6f, 17.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(18f, 6.5f)
                verticalLineTo(17.5f)
            }
        }.build()
    }

    val VolumeOn: ImageVector by lazy {
        ImageVector.Builder("VolumeOn", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 9.5f)
                horizontalLineTo(7.5f)
                lineTo(12f, 5.8f)
                verticalLineTo(18.2f)
                lineTo(7.5f, 14.5f)
                horizontalLineTo(4f)
                close()
            }
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(15.6f, 8.8f)
                curveTo(17.1f, 10.6f, 17.1f, 13.4f, 15.6f, 15.2f)
            }
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(18.5f, 6.2f)
                curveTo(21.2f, 9.4f, 21.2f, 14.6f, 18.5f, 17.8f)
            }
        }.build()
    }

    val VolumeMute: ImageVector by lazy {
        ImageVector.Builder("VolumeMute", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 9.5f)
                horizontalLineTo(7.5f)
                lineTo(12f, 5.8f)
                verticalLineTo(18.2f)
                lineTo(7.5f, 14.5f)
                horizontalLineTo(4f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(16f, 9.5f)
                lineTo(20.5f, 14.5f)
                moveTo(20.5f, 9.5f)
                lineTo(16f, 14.5f)
            }
        }.build()
    }

    val Loop: ImageVector by lazy {
        ImageVector.Builder("Loop", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17f, 2.8f)
                lineTo(20.5f, 6.2f)
                lineTo(17f, 9.6f)
            }
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 11.5f)
                verticalLineTo(10f)
                arcTo(3.8f, 3.8f, 0f, false, true, 7.8f, 6.2f)
                horizontalLineTo(20f)
            }
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 21.2f)
                lineTo(3.5f, 17.8f)
                lineTo(7f, 14.4f)
            }
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 12.5f)
                verticalLineTo(14f)
                arcTo(3.8f, 3.8f, 0f, false, true, 16.2f, 17.8f)
                horizontalLineTo(4f)
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder("Lock", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 10.5f)
                horizontalLineTo(17.5f)
                arcTo(2f, 2f, 0f, false, true, 19.5f, 12.5f)
                verticalLineTo(18f)
                arcTo(2f, 2f, 0f, false, true, 17.5f, 20f)
                horizontalLineTo(6.5f)
                arcTo(2f, 2f, 0f, false, true, 4.5f, 18f)
                verticalLineTo(12.5f)
                arcTo(2f, 2f, 0f, false, true, 6.5f, 10.5f)
                close()
            }
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(8f, 10.5f)
                verticalLineTo(7.8f)
                arcTo(4f, 4f, 0f, false, true, 16f, 7.8f)
                verticalLineTo(10.5f)
            }
        }.build()
    }

    val Unlock: ImageVector by lazy {
        ImageVector.Builder("Unlock", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 10.5f)
                horizontalLineTo(17.5f)
                arcTo(2f, 2f, 0f, false, true, 19.5f, 12.5f)
                verticalLineTo(18f)
                arcTo(2f, 2f, 0f, false, true, 17.5f, 20f)
                horizontalLineTo(6.5f)
                arcTo(2f, 2f, 0f, false, true, 4.5f, 18f)
                verticalLineTo(12.5f)
                arcTo(2f, 2f, 0f, false, true, 6.5f, 10.5f)
                close()
            }
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(8f, 10.5f)
                verticalLineTo(7.8f)
                arcTo(4f, 4f, 0f, false, true, 15.8f, 6.2f)
            }
        }.build()
    }

    val FullscreenCorners: ImageVector by lazy {
        ImageVector.Builder("FullscreenCorners", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 9f)
                verticalLineTo(6.5f)
                arcTo(2f, 2f, 0f, false, true, 6.5f, 4.5f)
                horizontalLineTo(9f)
                moveTo(15f, 4.5f)
                horizontalLineTo(17.5f)
                arcTo(2f, 2f, 0f, false, true, 19.5f, 6.5f)
                verticalLineTo(9f)
                moveTo(19.5f, 15f)
                verticalLineTo(17.5f)
                arcTo(2f, 2f, 0f, false, true, 17.5f, 19.5f)
                horizontalLineTo(15f)
                moveTo(9f, 19.5f)
                horizontalLineTo(6.5f)
                arcTo(2f, 2f, 0f, false, true, 4.5f, 17.5f)
                verticalLineTo(15f)
            }
        }.build()
    }
}
