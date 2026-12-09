package com.ivor.ivormusic.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom SF-Symbols-inspired soft-sculpted glyphs for Veyraq's Liquid Glass UI.
 */
object VeyraqIcons {
    val Play: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqPlay",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(7.4f, 4.65f)
                curveTo(6.55f, 4.14f, 5.5f, 4.75f, 5.5f, 5.74f)
                verticalLineTo(18.26f)
                curveTo(5.5f, 19.25f, 6.55f, 19.86f, 7.4f, 19.35f)
                lineTo(18.15f, 13.09f)
                curveTo(19.0f, 12.6f, 19.0f, 11.4f, 18.15f, 10.91f)
                close()
            }
        }.build()
    }

    val Pause: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqPause",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.5f, 5.5f)
                curveTo(6.5f, 4.67f, 7.17f, 4.0f, 8.0f, 4.0f)
                horizontalLineTo(9.2f)
                curveTo(10.03f, 4.0f, 10.7f, 4.67f, 10.7f, 5.5f)
                verticalLineTo(18.5f)
                curveTo(10.7f, 19.33f, 10.03f, 20.0f, 9.2f, 20.0f)
                horizontalLineTo(8.0f)
                curveTo(7.17f, 20.0f, 6.5f, 19.33f, 6.5f, 18.5f)
                close()
                moveTo(13.3f, 5.5f)
                curveTo(13.3f, 4.67f, 13.97f, 4.0f, 14.8f, 4.0f)
                horizontalLineTo(16.0f)
                curveTo(16.83f, 4.0f, 17.5f, 4.67f, 17.5f, 5.5f)
                verticalLineTo(18.5f)
                curveTo(17.5f, 19.33f, 16.83f, 20.0f, 16.0f, 20.0f)
                horizontalLineTo(14.8f)
                curveTo(13.97f, 20.0f, 13.3f, 19.33f, 13.3f, 18.5f)
                close()
            }
        }.build()
    }

    val SkipNext: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqSkipNext",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5.8f, 5.45f)
                curveTo(5.05f, 4.98f, 4.1f, 5.52f, 4.1f, 6.4f)
                verticalLineTo(17.6f)
                curveTo(4.1f, 18.48f, 5.05f, 19.02f, 5.8f, 18.55f)
                lineTo(14.65f, 12.95f)
                curveTo(15.35f, 12.51f, 15.35f, 11.49f, 14.65f, 11.05f)
                close()
                moveTo(17.2f, 5.2f)
                curveTo(16.54f, 5.2f, 16.0f, 5.74f, 16.0f, 6.4f)
                verticalLineTo(17.6f)
                curveTo(16.0f, 18.26f, 16.54f, 18.8f, 17.2f, 18.8f)
                horizontalLineTo(18.3f)
                curveTo(18.96f, 18.8f, 19.5f, 18.26f, 19.5f, 17.6f)
                verticalLineTo(6.4f)
                curveTo(19.5f, 5.74f, 18.96f, 5.2f, 18.3f, 5.2f)
                close()
            }
        }.build()
    }

    val SkipPrevious: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqSkipPrevious",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18.2f, 5.45f)
                curveTo(18.95f, 4.98f, 19.9f, 5.52f, 19.9f, 6.4f)
                verticalLineTo(17.6f)
                curveTo(19.9f, 18.48f, 18.95f, 19.02f, 18.2f, 18.55f)
                lineTo(9.35f, 12.95f)
                curveTo(8.65f, 12.51f, 8.65f, 11.49f, 9.35f, 11.05f)
                close()
                moveTo(6.8f, 5.2f)
                curveTo(7.46f, 5.2f, 8.0f, 5.74f, 8.0f, 6.4f)
                verticalLineTo(17.6f)
                curveTo(8.0f, 18.26f, 7.46f, 18.8f, 6.8f, 18.8f)
                horizontalLineTo(5.7f)
                curveTo(5.04f, 18.8f, 4.5f, 18.26f, 4.5f, 17.6f)
                verticalLineTo(6.4f)
                curveTo(4.5f, 5.74f, 5.04f, 5.2f, 5.7f, 5.2f)
                close()
            }
        }.build()
    }

    val ChevronDown: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqChevronDown",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.2f, 9.5f)
                lineTo(12.0f, 15.2f)
                lineTo(17.8f, 9.5f)
            }
        }.build()
    }
}