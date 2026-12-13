package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight, bespoke SF-Symbol-inspired vector icons.
 * Eliminates the ~15 MB material-icons-extended artifact so the APK remains well under 20 MB.
 */
object LiquidIcons {

    val Recents: ImageVector by lazy {
        icon("Recents") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, true, 3f, 12f)
                arcTo(9f, 9f, 0f, false, true, 12f, 3f)
                moveTo(12f, 7.5f)
                verticalLineTo(12f)
                lineTo(15.2f, 14f)
            }
        }
    }

    val Contacts: ImageVector by lazy {
        icon("Contacts") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Head
                moveTo(12f, 5.5f)
                arcTo(3.5f, 3.5f, 0f, true, true, 8.5f, 9f)
                arcTo(3.5f, 3.5f, 0f, false, true, 12f, 5.5f)
                // Shoulders
                moveTo(5.5f, 19.5f)
                curveTo(5.5f, 16.2f, 8.4f, 14.5f, 12f, 14.5f)
                curveTo(15.6f, 14.5f, 18.5f, 16.2f, 18.5f, 19.5f)
            }
        }
    }

    val Dialpad: ImageVector by lazy {
        icon("Dialpad") {
            val cols = listOf(6.5f, 12f, 17.5f)
            val rows = listOf(5.5f, 10.5f, 15.5f)
            for (r in rows) {
                for (c in cols) {
                    dot(c, r, 1.7f)
                }
            }
            dot(12f, 20.2f, 1.7f)
        }
    }

    val Messages: ImageVector by lazy {
        icon("Messages") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f)
                curveTo(16.97f, 4f, 21f, 7.36f, 21f, 11.5f)
                curveTo(21f, 15.64f, 16.97f, 19f, 12f, 19f)
                curveTo(10.6f, 19f, 9.28f, 18.73f, 8.1f, 18.25f)
                lineTo(4f, 20f)
                lineTo(5.2f, 16.4f)
                curveTo(3.82f, 15.05f, 3f, 13.35f, 3f, 11.5f)
                curveTo(3f, 7.36f, 7.03f, 4f, 12f, 4f)
                close()
            }
        }
    }

    val PhoneFilled: ImageVector by lazy {
        icon("PhoneFilled") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.62f, 10.79f)
                curveTo(8.06f, 13.62f, 10.38f, 15.94f, 13.21f, 17.38f)
                lineTo(15.41f, 15.18f)
                curveTo(15.68f, 14.91f, 16.08f, 14.82f, 16.43f, 14.94f)
                curveTo(17.55f, 15.31f, 18.76f, 15.51f, 20f, 15.51f)
                curveTo(20.55f, 15.51f, 21f, 15.96f, 21f, 16.51f)
                verticalLineTo(20f)
                curveTo(21f, 20.55f, 20.55f, 21f, 20f, 21f)
                curveTo(10.61f, 21f, 3f, 13.39f, 3f, 4f)
                curveTo(3f, 3.45f, 3.45f, 3f, 4f, 3f)
                horizontalLineTo(7.5f)
                curveTo(8.05f, 3f, 8.5f, 3.45f, 8.5f, 4f)
                curveTo(8.5f, 5.25f, 8.7f, 6.45f, 9.07f, 7.57f)
                curveTo(9.18f, 7.92f, 9.1f, 8.31f, 8.82f, 8.59f)
                lineTo(6.62f, 10.79f)
                close()
            }
        }
    }

    val PhoneEnd: ImageVector by lazy {
        icon("PhoneEnd") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(22.5f, 14.5f)
                curveTo(20.5f, 12.6f, 16.5f, 11.2f, 12f, 11.2f)
                curveTo(7.5f, 11.2f, 3.5f, 12.6f, 1.5f, 14.5f)
                curveTo(1.1f, 14.9f, 1.1f, 15.5f, 1.5f, 15.9f)
                lineTo(3.4f, 17.8f)
                curveTo(3.8f, 18.2f, 4.4f, 18.2f, 4.8f, 17.8f)
                lineTo(7.1f, 15.9f)
                curveTo(7.4f, 15.6f, 7.5f, 15.2f, 7.5f, 14.8f)
                verticalLineTo(13.8f)
                curveTo(8.9f, 13.4f, 10.4f, 13.2f, 12f, 13.2f)
                curveTo(13.6f, 13.2f, 15.1f, 13.4f, 16.5f, 13.8f)
                verticalLineTo(14.8f)
                curveTo(16.5f, 15.2f, 16.6f, 15.6f, 16.9f, 15.9f)
                lineTo(19.2f, 17.8f)
                curveTo(19.6f, 18.2f, 20.2f, 18.2f, 20.6f, 17.8f)
                lineTo(22.5f, 15.9f)
                curveTo(22.9f, 15.5f, 22.9f, 14.9f, 22.5f, 14.5f)
                close()
            }
        }
    }

    val CallOutgoing: ImageVector by lazy {
        icon("CallOutgoing") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 17f)
                lineTo(17f, 7f)
                moveTo(10f, 7f)
                horizontalLineTo(17f)
                verticalLineTo(14f)
            }
        }
    }

    val CallIncoming: ImageVector by lazy {
        icon("CallIncoming") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17f, 7f)
                lineTo(7f, 17f)
                moveTo(14f, 17f)
                horizontalLineTo(7f)
                verticalLineTo(10f)
            }
        }
    }

    val CallMissed: ImageVector by lazy {
        icon("CallMissed") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 9f)
                lineTo(12f, 16f)
                lineTo(19f, 9f)
                moveTo(14f, 9f)
                horizontalLineTo(19f)
                verticalLineTo(14f)
            }
        }
    }

    val Video: ImageVector by lazy {
        icon("Video") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7.5f)
                horizontalLineTo(14f)
                curveTo(15.1f, 7.5f, 16f, 8.4f, 16f, 9.5f)
                verticalLineTo(14.5f)
                curveTo(16f, 15.6f, 15.1f, 16.5f, 14f, 16.5f)
                horizontalLineTo(4f)
                curveTo(2.9f, 16.5f, 2f, 15.6f, 2f, 14.5f)
                verticalLineTo(9.5f)
                curveTo(2f, 8.4f, 2.9f, 7.5f, 4f, 7.5f)
                close()
                moveTo(16f, 10.5f)
                lineTo(21.5f, 7.5f)
                verticalLineTo(16.5f)
                lineTo(16f, 13.5f)
            }
        }
    }

    val Backspace: ImageVector by lazy {
        icon("Backspace") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 6f)
                horizontalLineTo(19.5f)
                curveTo(20.6f, 6f, 21.5f, 6.9f, 21.5f, 8f)
                verticalLineTo(16f)
                curveTo(21.5f, 17.1f, 20.6f, 18f, 19.5f, 18f)
                horizontalLineTo(9f)
                lineTo(3f, 12f)
                close()
                moveTo(12f, 9.5f)
                lineTo(17f, 14.5f)
                moveTo(17f, 9.5f)
                lineTo(12f, 14.5f)
            }
        }
    }

    val Palette: ImageVector by lazy {
        icon("Palette") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
                curveTo(13.3f, 21f, 14.2f, 20.1f, 14.2f, 18.9f)
                curveTo(14.2f, 18.3f, 14f, 17.8f, 13.7f, 17.4f)
                curveTo(13.4f, 17f, 13.3f, 16.5f, 13.6f, 16f)
                curveTo(13.9f, 15.5f, 14.4f, 15.3f, 15f, 15.3f)
                horizontalLineTo(17f)
                curveTo(19.2f, 15.3f, 21f, 13.5f, 21f, 11.3f)
                curveTo(21f, 6.6f, 16.97f, 3f, 12f, 3f)
                close()
            }
            dot(8f, 11f, 1.1f)
            dot(10.5f, 7.8f, 1.1f)
            dot(14.5f, 7.8f, 1.1f)
            dot(16.8f, 10.8f, 1.1f)
        }
    }

    val StarFilled: ImageVector by lazy {
        icon("StarFilled") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2.8f)
                lineTo(14.8f, 8.5f)
                lineTo(21.1f, 9.4f)
                lineTo(16.5f, 13.9f)
                lineTo(17.6f, 20.2f)
                lineTo(12f, 17.2f)
                lineTo(6.4f, 20.2f)
                lineTo(7.5f, 13.9f)
                lineTo(2.9f, 9.4f)
                lineTo(9.2f, 8.5f)
                close()
            }
        }
    }

    val StarOutline: ImageVector by lazy {
        icon("StarOutline") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.2f)
                lineTo(14.7f, 8.7f)
                lineTo(20.8f, 9.6f)
                lineTo(16.4f, 13.9f)
                lineTo(17.4f, 20f)
                lineTo(12f, 17.1f)
                lineTo(6.6f, 20f)
                lineTo(7.6f, 13.9f)
                lineTo(3.2f, 9.6f)
                lineTo(9.3f, 8.7f)
                close()
            }
        }
    }

    val InfoCircle: ImageVector by lazy {
        icon("InfoCircle") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, true, 3f, 12f)
                arcTo(9f, 9f, 0f, false, true, 12f, 3f)
                moveTo(12f, 11f)
                verticalLineTo(16.2f)
            }
            dot(12f, 8f, 1.0f)
        }
    }

    val SendUp: ImageVector by lazy {
        icon("SendUp") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.3f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 19f)
                verticalLineTo(5f)
                moveTo(6.5f, 10.5f)
                lineTo(12f, 5f)
                lineTo(17.5f, 10.5f)
            }
        }
    }

    val Photo: ImageVector by lazy {
        icon("Photo") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 4.5f)
                horizontalLineTo(19f)
                curveTo(20.1f, 4.5f, 21f, 5.4f, 21f, 6.5f)
                verticalLineTo(17.5f)
                curveTo(21f, 18.6f, 20.1f, 19.5f, 19f, 19.5f)
                horizontalLineTo(5f)
                curveTo(3.9f, 19.5f, 3f, 18.6f, 3f, 17.5f)
                verticalLineTo(6.5f)
                curveTo(3f, 5.4f, 3.9f, 4.5f, 5f, 4.5f)
                close()
                moveTo(4f, 16.5f)
                lineTo(9.2f, 11.5f)
                lineTo(13.5f, 15.5f)
                lineTo(16.2f, 12.8f)
                lineTo(20f, 16.5f)
            }
            dot(15.5f, 8.8f, 1.3f)
        }
    }

    val MicMuted: ImageVector by lazy {
        icon("MicMuted") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 6f)
                curveTo(9f, 4.34f, 10.34f, 3f, 12f, 3f)
                curveTo(13.66f, 3f, 15f, 4.34f, 15f, 6f)
                verticalLineTo(11f)
                curveTo(15f, 12.66f, 13.66f, 14f, 12f, 14f)
                curveTo(10.34f, 14f, 9f, 12.66f, 9f, 11f)
                close()
                moveTo(6f, 11f)
                curveTo(6f, 14.31f, 8.69f, 17f, 12f, 17f)
                curveTo(15.31f, 17f, 18f, 14.31f, 18f, 11f)
                moveTo(12f, 17f)
                verticalLineTo(21f)
                moveTo(4f, 4f)
                lineTo(20f, 20f)
            }
        }
    }

    val MicOn: ImageVector by lazy {
        icon("MicOn") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 6f)
                curveTo(9f, 4.34f, 10.34f, 3f, 12f, 3f)
                curveTo(13.66f, 3f, 15f, 4.34f, 15f, 6f)
                verticalLineTo(11f)
                curveTo(15f, 12.66f, 13.66f, 14f, 12f, 14f)
                curveTo(10.34f, 14f, 9f, 12.66f, 9f, 11f)
                close()
                moveTo(6f, 11f)
                curveTo(6f, 14.31f, 8.69f, 17f, 12f, 17f)
                curveTo(15.31f, 17f, 18f, 14.31f, 18f, 11f)
                moveTo(12f, 17f)
                verticalLineTo(21f)
            }
        }
    }

    val Speaker: ImageVector by lazy {
        icon("Speaker") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 9.5f)
                horizontalLineTo(8f)
                lineTo(13f, 5.5f)
                verticalLineTo(18.5f)
                lineTo(8f, 14.5f)
                horizontalLineTo(4f)
                close()
                moveTo(16.5f, 9f)
                curveTo(17.8f, 10.3f, 17.8f, 13.7f, 16.5f, 15f)
                moveTo(19f, 6.8f)
                curveTo(21.4f, 9.3f, 21.4f, 14.7f, 19f, 17.2f)
            }
        }
    }

    val Mail: ImageVector by lazy {
        icon("Mail") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6f)
                horizontalLineTo(20f)
                curveTo(21.1f, 6f, 22f, 6.9f, 22f, 8f)
                verticalLineTo(16f)
                curveTo(22f, 17.1f, 21.1f, 18f, 20f, 18f)
                horizontalLineTo(4f)
                curveTo(2.9f, 18f, 2f, 17.1f, 2f, 16f)
                verticalLineTo(8f)
                curveTo(2f, 6.9f, 2.9f, 6f, 4f, 6f)
                close()
                moveTo(3f, 7.5f)
                lineTo(12f, 13f)
                lineTo(21f, 7.5f)
            }
        }
    }

    val ComposeEdit: ImageVector by lazy {
        icon("ComposeEdit") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5f)
                horizontalLineTo(6f)
                curveTo(4.9f, 5f, 4f, 5.9f, 4f, 7f)
                verticalLineTo(18f)
                curveTo(4f, 19.1f, 4.9f, 20f, 6f, 20f)
                horizontalLineTo(17f)
                curveTo(18.1f, 20f, 19f, 19.1f, 19f, 18f)
                verticalLineTo(12f)
                moveTo(18.5f, 3.5f)
                lineTo(20.5f, 5.5f)
                lineTo(11.5f, 14.5f)
                lineTo(9f, 15f)
                lineTo(9.5f, 12.5f)
                close()
            }
        }
    }

    val Trash: ImageVector by lazy {
        icon("Trash") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6.5f)
                horizontalLineTo(20f)
                moveTo(9f, 6.5f)
                verticalLineTo(4.5f)
                horizontalLineTo(15f)
                verticalLineTo(6.5f)
                moveTo(6.5f, 6.5f)
                lineTo(7.5f, 19.5f)
                horizontalLineTo(16.5f)
                lineTo(17.5f, 6.5f)
                moveTo(10f, 10.5f)
                verticalLineTo(16f)
                moveTo(14f, 10.5f)
                verticalLineTo(16f)
            }
        }
    }

    val ExternalOpen: ImageVector by lazy {
        icon("ExternalOpen") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14f, 4f)
                horizontalLineTo(20f)
                verticalLineTo(10f)
                moveTo(10f, 14f)
                lineTo(20f, 4f)
                moveTo(18f, 13.5f)
                verticalLineTo(18.5f)
                curveTo(18f, 19.3f, 17.3f, 20f, 16.5f, 20f)
                horizontalLineTo(5.5f)
                curveTo(4.7f, 20f, 4f, 19.3f, 4f, 18.5f)
                verticalLineTo(7.5f)
                curveTo(4f, 6.7f, 4.7f, 6f, 5.5f, 6f)
                horizontalLineTo(10.5f)
            }
        }
    }

    val Sun: ImageVector by lazy {
        icon("Sun") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 8f)
                arcTo(4f, 4f, 0f, true, true, 8f, 12f)
                arcTo(4f, 4f, 0f, false, true, 12f, 8f)
                moveTo(12f, 3f)
                verticalLineTo(5f)
                moveTo(12f, 19f)
                verticalLineTo(21f)
                moveTo(3f, 12f)
                horizontalLineTo(5f)
                moveTo(19f, 12f)
                horizontalLineTo(21f)
                moveTo(5.6f, 5.6f)
                lineTo(7f, 7f)
                moveTo(17f, 17f)
                lineTo(18.4f, 18.4f)
                moveTo(18.4f, 5.6f)
                lineTo(17f, 7f)
                moveTo(7f, 17f)
                lineTo(5.6f, 18.4f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        icon("Moon") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 14.5f)
                arcTo(8f, 8f, 0f, true, true, 9.5f, 4f)
                arcTo(6.5f, 6.5f, 0f, false, false, 20f, 14.5f)
                close()
            }
        }
    }

    val HoldPause: ImageVector by lazy {
        icon("HoldPause") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(9f, 5.5f)
                verticalLineTo(18.5f)
                moveTo(15f, 5.5f)
                verticalLineTo(18.5f)
            }
        }
    }

    val RecordWave: ImageVector by lazy {
        icon("RecordWave") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4f, 10f)
                verticalLineTo(14f)
                moveTo(8f, 7f)
                verticalLineTo(17f)
                moveTo(12f, 4.5f)
                verticalLineTo(19.5f)
                moveTo(16f, 7f)
                verticalLineTo(17f)
                moveTo(20f, 10f)
                verticalLineTo(14f)
            }
        }
    }

    val SpamShield: ImageVector by lazy {
        icon("SpamShield") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(19.5f, 6f)
                verticalLineTo(11.5f)
                curveTo(19.5f, 16.2f, 16.3f, 19.8f, 12f, 21.2f)
                curveTo(7.7f, 19.8f, 4.5f, 16.2f, 4.5f, 11.5f)
                verticalLineTo(6f)
                close()
                moveTo(9.2f, 9.2f)
                lineTo(14.8f, 14.8f)
                moveTo(14.8f, 9.2f)
                lineTo(9.2f, 14.8f)
            }
        }
    }

    val IncomingRing: ImageVector by lazy {
        icon("IncomingRing") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 10.5f)
                curveTo(6.5f, 7.2f, 8.9f, 4.8f, 12f, 4.8f)
                curveTo(15.1f, 4.8f, 17.5f, 7.2f, 17.5f, 10.5f)
                verticalLineTo(15.2f)
                lineTo(19.5f, 17.5f)
                horizontalLineTo(4.5f)
                lineTo(6.5f, 15.2f)
                close()
                moveTo(9.8f, 18.2f)
                curveTo(10.3f, 19.5f, 11.1f, 20.2f, 12f, 20.2f)
                curveTo(12.9f, 20.2f, 13.7f, 19.5f, 14.2f, 18.2f)
            }
        }
    }

    val PlayTriangle: ImageVector by lazy {
        icon("PlayTriangle") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.5f, 5.5f)
                lineTo(19f, 12f)
                lineTo(7.5f, 18.5f)
                close()
            }
        }
    }

    val StopSquare: ImageVector by lazy {
        icon("StopSquare") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.5f, 6.5f)
                horizontalLineTo(17.5f)
                verticalLineTo(17.5f)
                horizontalLineTo(6.5f)
                close()
            }
        }
    }

    val CameraFlip: ImageVector by lazy {
        icon("CameraFlip") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 7.5f)
                horizontalLineTo(17f)
                curveTo(18.7f, 7.5f, 20f, 8.8f, 20f, 10.5f)
                verticalLineTo(15.5f)
                curveTo(20f, 17.2f, 18.7f, 18.5f, 17f, 18.5f)
                horizontalLineTo(7f)
                curveTo(5.3f, 18.5f, 4f, 17.2f, 4f, 15.5f)
                verticalLineTo(10.5f)
                curveTo(4f, 8.8f, 5.3f, 7.5f, 7f, 7.5f)
                close()
                moveTo(9f, 7.5f)
                lineTo(10.2f, 5.5f)
                horizontalLineTo(13.8f)
                lineTo(15f, 7.5f)
                moveTo(12f, 10.5f)
                arcTo(2.5f, 2.5f, 0f, true, true, 9.5f, 13f)
                arcTo(2.5f, 2.5f, 0f, false, true, 12f, 10.5f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        icon("Settings") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Center ring
                moveTo(12f, 8.8f)
                arcTo(3.2f, 3.2f, 0f, true, true, 8.8f, 12f)
                arcTo(3.2f, 3.2f, 0f, false, true, 12f, 8.8f)
                // Outer gear silhouette (8 clean teeth)
                moveTo(12f, 3f)
                verticalLineTo(5.2f)
                moveTo(12f, 18.8f)
                verticalLineTo(21f)
                moveTo(3f, 12f)
                horizontalLineTo(5.2f)
                moveTo(18.8f, 12f)
                horizontalLineTo(21f)
                moveTo(5.6f, 5.6f)
                lineTo(7.2f, 7.2f)
                moveTo(16.8f, 16.8f)
                lineTo(18.4f, 18.4f)
                moveTo(18.4f, 5.6f)
                lineTo(16.8f, 7.2f)
                moveTo(7.2f, 16.8f)
                lineTo(5.6f, 18.4f)
                // Gear body circle
                moveTo(12f, 5.4f)
                arcTo(6.6f, 6.6f, 0f, true, true, 5.4f, 12f)
                arcTo(6.6f, 6.6f, 0f, false, true, 12f, 5.4f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        icon("Copy") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Front rounded document
                moveTo(9.5f, 8.5f)
                horizontalLineTo(18f)
                curveTo(19.1f, 8.5f, 20f, 9.4f, 20f, 10.5f)
                verticalLineTo(19f)
                curveTo(20f, 20.1f, 19.1f, 21f, 18f, 21f)
                horizontalLineTo(9.5f)
                curveTo(8.4f, 21f, 7.5f, 20.1f, 7.5f, 19f)
                verticalLineTo(10.5f)
                curveTo(7.5f, 9.4f, 8.4f, 8.5f, 9.5f, 8.5f)
                close()
                // Back overlapping card
                moveTo(5.5f, 15.5f)
                horizontalLineTo(5f)
                curveTo(3.9f, 15.5f, 3f, 14.6f, 3f, 13.5f)
                verticalLineTo(5f)
                curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f)
                horizontalLineTo(13.5f)
                curveTo(14.6f, 3f, 15.5f, 3.9f, 15.5f, 5f)
                verticalLineTo(5.5f)
            }
        }
    }

    val AddContact: ImageVector by lazy {
        icon("AddContact") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Head
                moveTo(9.5f, 5.5f)
                arcTo(3.3f, 3.3f, 0f, true, true, 6.2f, 8.8f)
                arcTo(3.3f, 3.3f, 0f, false, true, 9.5f, 5.5f)
                // Shoulders
                moveTo(3.5f, 19.2f)
                curveTo(3.5f, 16.0f, 6.2f, 14.2f, 9.5f, 14.2f)
                curveTo(12.8f, 14.2f, 15.5f, 16.0f, 15.5f, 19.2f)
                // Plus sign
                moveTo(18.5f, 8.5f)
                verticalLineTo(14.5f)
                moveTo(15.5f, 11.5f)
                horizontalLineTo(21.5f)
            }
        }
    }

    private fun ImageVector.Builder.dot(cx: Float, cy: Float, r: Float) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(cx, cy - r)
            arcTo(r, r, 0f, true, true, cx - 0.01f, cy - r)
            close()
        }
    }

    private fun icon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }
}
