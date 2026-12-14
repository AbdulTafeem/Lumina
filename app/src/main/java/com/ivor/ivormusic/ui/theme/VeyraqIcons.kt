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
 * Custom high-craft vector iconography for Veyraq Music.
 * Built on a 24dp optical grid with crisp geometry, multi-layered depth,
 * and balanced stroke weights for navigation and playback controls.
 */
object VeyraqIcons {

    // Architectural Home (Filled): Chamfered pitched roof + solid body + carved acoustic doorway arch
    val HomeFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqHomeFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd
            ) {
                // Outer house silhouette with gently flared eaves
                moveTo(11.12f, 2.68f)
                curveTo(11.64f, 2.26f, 12.36f, 2.26f, 12.88f, 2.68f)
                lineTo(20.92f, 9.18f)
                curveTo(21.48f, 9.63f, 21.62f, 10.44f, 21.24f, 11.05f)
                curveTo(20.98f, 11.46f, 20.52f, 11.68f, 20.04f, 11.65f)
                lineTo(19.5f, 11.62f)
                lineTo(19.5f, 18.6f)
                curveTo(19.5f, 20.04f, 18.34f, 21.2f, 16.9f, 21.2f)
                lineTo(7.1f, 21.2f)
                curveTo(5.66f, 21.2f, 4.5f, 20.04f, 4.5f, 18.6f)
                lineTo(4.5f, 11.62f)
                lineTo(3.96f, 11.65f)
                curveTo(3.48f, 11.68f, 3.02f, 11.46f, 2.76f, 11.05f)
                curveTo(2.38f, 10.44f, 2.52f, 9.63f, 3.08f, 9.18f)
                close()
                // Carved rounded doorway cutout (EvenOdd)
                moveTo(9.8f, 21.2f)
                lineTo(9.8f, 15.2f)
                curveTo(9.8f, 13.98f, 10.78f, 13.0f, 12.0f, 13.0f)
                curveTo(13.22f, 13.0f, 14.2f, 13.98f, 14.2f, 15.2f)
                lineTo(14.2f, 21.2f)
                close()
            }
        }.build()
    }

    // Architectural Home (Outlined): Precision 1.85dp continuous stroke + inner arch detail
    val HomeOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqHomeOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.2f, 10.2f)
                lineTo(11.15f, 3.65f)
                curveTo(11.65f, 3.24f, 12.35f, 3.24f, 12.85f, 3.65f)
                lineTo(20.8f, 10.2f)
                moveTo(5.3f, 9.2f)
                lineTo(5.3f, 18.4f)
                curveTo(5.3f, 19.62f, 6.28f, 20.6f, 7.5f, 20.6f)
                lineTo(16.5f, 20.6f)
                curveTo(17.72f, 20.6f, 18.7f, 19.62f, 18.7f, 18.4f)
                lineTo(18.7f, 9.2f)
                moveTo(9.8f, 20.6f)
                lineTo(9.8f, 15.3f)
                curveTo(9.8f, 14.08f, 10.78f, 13.1f, 12.0f, 13.1f)
                curveTo(13.22f, 13.1f, 14.2f, 14.08f, 14.2f, 15.3f)
                lineTo(14.2f, 20.6f)
            }
        }.build()
    }

    // Library (Filled): Layered vinyl-sleeve stack with carved treble clef / music emblem
    val LibraryFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqLibraryFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Back stacked card rail
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.0f, 7.5f)
                lineTo(4.0f, 17.5f)
                curveTo(4.0f, 19.16f, 5.34f, 20.5f, 7.0f, 20.5f)
                lineTo(17.0f, 20.5f)
            }
            // Front solid album sleeve with carved eighth-note cutout
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(9.2f, 3.2f)
                lineTo(18.3f, 3.2f)
                curveTo(19.79f, 3.2f, 21.0f, 4.41f, 21.0f, 5.9f)
                lineTo(21.0f, 15.0f)
                curveTo(21.0f, 16.49f, 19.79f, 17.7f, 18.3f, 17.7f)
                lineTo(9.2f, 17.7f)
                curveTo(7.71f, 17.7f, 6.5f, 16.49f, 6.5f, 15.0f)
                lineTo(6.5f, 5.9f)
                curveTo(6.5f, 4.41f, 7.71f, 3.2f, 9.2f, 3.2f)
                close()
                // Cutout note stem + flag + notehead
                moveTo(14.3f, 6.4f)
                lineTo(14.3f, 12.15f)
                curveTo(13.95f, 11.92f, 13.52f, 11.8f, 13.05f, 11.8f)
                curveTo(11.86f, 11.8f, 10.9f, 12.68f, 10.9f, 13.75f)
                curveTo(10.9f, 14.82f, 11.86f, 15.7f, 13.05f, 15.7f)
                curveTo(14.24f, 15.7f, 15.2f, 14.82f, 15.2f, 13.75f)
                lineTo(15.2f, 8.7f)
                lineTo(17.3f, 9.35f)
                lineTo(17.3f, 7.35f)
                close()
            }
        }.build()
    }

    // Library (Outlined): Dual layered sleeves with crisp music note
    val LibraryOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqLibraryOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Back rail
                moveTo(4.0f, 7.5f)
                lineTo(4.0f, 17.5f)
                curveTo(4.0f, 19.16f, 5.34f, 20.5f, 7.0f, 20.5f)
                lineTo(17.0f, 20.5f)
                // Front rounded frame
                moveTo(9.2f, 3.4f)
                lineTo(18.3f, 3.4f)
                curveTo(19.68f, 3.4f, 20.8f, 4.52f, 20.8f, 5.9f)
                lineTo(20.8f, 15.0f)
                curveTo(20.8f, 16.38f, 19.68f, 17.5f, 18.3f, 17.5f)
                lineTo(9.2f, 17.5f)
                curveTo(7.82f, 17.5f, 6.7f, 16.38f, 6.7f, 15.0f)
                lineTo(6.7f, 5.9f)
                curveTo(6.7f, 4.52f, 7.82f, 3.4f, 9.2f, 3.4f)
                close()
                // Inner note
                moveTo(14.5f, 13.3f)
                lineTo(14.5f, 7.1f)
                lineTo(17.0f, 7.9f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(13.0f, 11.7f)
                curveTo(14.1f, 11.7f, 15.0f, 12.5f, 15.0f, 13.5f)
                curveTo(15.0f, 14.5f, 14.1f, 15.3f, 13.0f, 15.3f)
                curveTo(11.9f, 15.3f, 11.0f, 14.5f, 11.0f, 13.5f)
                curveTo(11.0f, 12.5f, 11.9f, 11.7f, 13.0f, 11.7f)
                close()
            }
        }.build()
    }

    // Search (Filled): Bold optical ring + inner specular glint + tapered handle
    val SearchFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqSearchFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.45f,
                strokeLineCap = StrokeCap.Round
            ) {
                // Optical lens circle (cx=10.8, cy=10.8, r=6.8)
                moveTo(10.8f, 4.0f)
                curveTo(14.56f, 4.0f, 17.6f, 7.04f, 17.6f, 10.8f)
                curveTo(17.6f, 14.56f, 14.56f, 17.6f, 10.8f, 17.6f)
                curveTo(7.04f, 17.6f, 4.0f, 14.56f, 4.0f, 10.8f)
                curveTo(4.0f, 7.04f, 7.04f, 4.0f, 10.8f, 4.0f)
                close()
                // Tapered handle
                moveTo(16.0f, 16.0f)
                lineTo(20.3f, 20.3f)
            }
            // Inner specular lens arc
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(7.8f, 8.6f)
                curveTo(8.5f, 7.5f, 9.7f, 6.9f, 11.0f, 6.9f)
            }
        }.build()
    }

    // Search (Outlined): Refined 1.9dp optical lens + specular highlight arc
    val SearchOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqSearchOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(10.8f, 4.1f)
                curveTo(14.5f, 4.1f, 17.5f, 7.1f, 17.5f, 10.8f)
                curveTo(17.5f, 14.5f, 14.5f, 17.5f, 10.8f, 17.5f)
                curveTo(7.1f, 17.5f, 4.1f, 14.5f, 4.1f, 10.8f)
                curveTo(4.1f, 7.1f, 7.1f, 4.1f, 10.8f, 4.1f)
                close()
                moveTo(15.8f, 15.8f)
                lineTo(20.2f, 20.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.25f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(7.9f, 8.7f)
                curveTo(8.55f, 7.65f, 9.7f, 7.05f, 10.95f, 7.05f)
            }
        }.build()
    }

    // Sculpted Play Icon: Soft-cornered equilateral acoustic triangle
    val Play: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqPlay",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(8.2f, 5.45f)
                curveTo(8.2f, 4.42f, 9.33f, 3.79f, 10.21f, 4.33f)
                lineTo(18.85f, 9.68f)
                curveTo(19.68f, 10.19f, 19.68f, 11.41f, 18.85f, 11.92f)
                lineTo(10.21f, 17.27f)
                curveTo(9.33f, 17.81f, 8.2f, 17.18f, 8.2f, 16.15f)
                close()
            }
        }.build()
    }

    // Sculpted Pause Icon: Dual stadium-rounded vertical capsules
    val Pause: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqPause",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                // Left capsule
                moveTo(7.4f, 5.0f)
                curveTo(8.39f, 5.0f, 9.2f, 5.81f, 9.2f, 6.8f)
                lineTo(9.2f, 17.2f)
                curveTo(9.2f, 18.19f, 8.39f, 19.0f, 7.4f, 19.0f)
                curveTo(6.41f, 19.0f, 5.6f, 18.19f, 5.6f, 17.2f)
                lineTo(5.6f, 6.8f)
                curveTo(5.6f, 5.81f, 6.41f, 5.0f, 7.4f, 5.0f)
                close()
                // Right capsule
                moveTo(16.6f, 5.0f)
                curveTo(17.59f, 5.0f, 18.4f, 5.81f, 18.4f, 6.8f)
                lineTo(18.4f, 17.2f)
                curveTo(18.4f, 18.19f, 17.59f, 19.0f, 16.6f, 19.0f)
                curveTo(15.61f, 19.0f, 14.8f, 18.19f, 14.8f, 17.2f)
                lineTo(14.8f, 6.8f)
                curveTo(14.8f, 5.81f, 15.61f, 5.0f, 16.6f, 5.0f)
                close()
            }
        }.build()
    }

    // Sculpted Skip Next Icon: Soft-vertex forward triangle + rounded bar
    val SkipNext: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqSkipNext",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.2f, 6.4f)
                curveTo(6.2f, 5.52f, 7.18f, 4.99f, 7.92f, 5.47f)
                lineTo(14.85f, 9.97f)
                curveTo(15.53f, 10.41f, 15.53f, 11.39f, 14.85f, 11.83f)
                lineTo(7.92f, 16.33f)
                curveTo(7.18f, 16.81f, 6.2f, 16.28f, 6.2f, 15.4f)
                close()
                // Rounded end stop bar
                moveTo(17.3f, 5.5f)
                curveTo(17.96f, 5.5f, 18.5f, 6.04f, 18.5f, 6.7f)
                lineTo(18.5f, 15.1f)
                curveTo(18.5f, 15.76f, 17.96f, 16.3f, 17.3f, 16.3f)
                curveTo(16.64f, 16.3f, 16.1f, 15.76f, 16.1f, 15.1f)
                lineTo(16.1f, 6.7f)
                curveTo(16.1f, 6.04f, 16.64f, 5.5f, 17.3f, 5.5f)
                close()
            }
        }.build()
    }

    // Sculpted Skip Previous Icon: Rounded bar + soft-vertex backward triangle
    val SkipPrevious: ImageVector by lazy {
        ImageVector.Builder(
            name = "VeyraqSkipPrevious",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.7f, 5.5f)
                curveTo(7.36f, 5.5f, 7.9f, 6.04f, 7.9f, 6.7f)
                lineTo(7.9f, 15.1f)
                curveTo(7.9f, 15.76f, 7.36f, 16.3f, 6.7f, 16.3f)
                curveTo(6.04f, 16.3f, 5.5f, 15.76f, 5.5f, 15.1f)
                lineTo(5.5f, 6.7f)
                curveTo(5.5f, 6.04f, 6.04f, 5.5f, 6.7f, 5.5f)
                close()
                moveTo(17.8f, 6.4f)
                curveTo(17.8f, 5.52f, 16.82f, 4.99f, 16.08f, 5.47f)
                lineTo(9.15f, 9.97f)
                curveTo(8.47f, 10.41f, 8.47f, 11.39f, 9.15f, 11.83f)
                lineTo(16.08f, 16.33f)
                curveTo(16.82f, 16.81f, 17.8f, 16.28f, 17.8f, 15.4f)
                close()
            }
        }.build()
    }
}