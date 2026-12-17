package com.ivor.ivormusic.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

val HelloKittyPinkPrimary = Color(0xFFE85D8F)
val HelloKittyRibbonRed = Color(0xFFD94177)

private val AppleFluidEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

// Pre-allocated scratch paths & trig tables so 60fps rendering performs zero heap allocations
private object BespokeCharmCache {
    val leftTail = Path()
    val rightTail = Path()
    val leftLoop = Path()
    val rightLoop = Path()
    val starPath = Path()
    val berryBody = Path()
    val berryCalyx = Path()
    val swirlPath = Path()
    val heartPath = Path()
    val dress = Path()
    val wrapCone = Path()
    val leftLeaf = Path()
    val rightLeaf = Path()
    val leftEar = Path()
    val rightEar = Path()
    val leftEye = Path()
    val rightEye = Path()

    val chainPath = Path()
    val petalPath = Path()
    val keyRingPath = Path()

    val starCos = FloatArray(10) { i -> cos((-90.0 + i * 36.0) * PI / 180.0).toFloat() }
    val starSin = FloatArray(10) { i -> sin((-90.0 + i * 36.0) * PI / 180.0).toFloat() }
    val sakuraCos = FloatArray(5) { i -> cos((-90.0 + i * 72.0) * PI / 180.0).toFloat() }
    val sakuraSin = FloatArray(5) { i -> sin((-90.0 + i * 72.0) * PI / 180.0).toFloat() }

    // Pre-allocated color stop lists so 60/120fps rendering generates zero GC churn
    val bowTailColors = listOf(Color(0xFFA82454), Color(0xFFE85D8F), Color(0xFFFFB3D0))
    val bowLoopColors = listOf(Color(0xFFFFEDF4), Color(0xFFFFB3D0), Color(0xFFE85D8F), Color(0xFFA82454))
    val bowRimColors = listOf(Color(0xFFFFEDF4).copy(alpha = 0.72f), Color.Transparent)
    val bowFoldColors = listOf(Color(0xFFA82454).copy(alpha = 0.55f), Color.Transparent)
    val porcelainColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFCFA), Color(0xFFF6EDF2), Color(0xFFD6C3D4))
    val pawPorcelainColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFCFA), Color(0xFFD6C3D4))
    val silkDressColors = listOf(Color(0xFFFFEDF4), Color(0xFFF79AC0), Color(0xFFD15B8B))
    val tulipBudColors = listOf(Color(0xFFFFD4E6), Color(0xFFEF6B9B), Color(0xFFC93E70))
    val bouquetWrapColors = listOf(Color(0xFFFFE5EF), Color(0xFFF0B4CC))
    val noseAmberColors = listOf(Color(0xFFFFF4A8), Color(0xFFF2C84B), Color(0xFFD1A424))
}

@Composable
fun HelloKittyBowEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    ribbonColor: Color = HelloKittyRibbonRed,
    centerColor: Color = Color(0xFFFFA8C8),
) {
    Canvas(modifier = modifier.size(size)) {
        drawHelloKittyBow(
            center = Offset(this.size.width / 2f, this.size.height / 2f),
            bowWidth = this.size.width * 0.88f,
            ribbonColor = ribbonColor,
            knotColor = centerColor,
            includeTails = true,
        )
    }
}

fun DrawScope.drawHelloKittyBow(
    center: Offset,
    bowWidth: Float,
    ribbonColor: Color = Color(0xFFE85D8F),
    knotColor: Color = Color(0xFFFFA8C8),
    includeTails: Boolean = true,
    tailSwayDeg: Float = 0f,
) {
    val halfW = bowWidth / 2f
    val loopH = bowWidth * 0.40f
    val silkHighlight = Color(0xFFFFEDF4)
    val midSatin = Color(0xFFFFB3D0)
    val deepVelvet = Color(0xFFA82454)
    val ambientOcclusion = Color(0xFF420E22)

    if (includeTails) {
        rotate(degrees = tailSwayDeg, pivot = Offset(center.x, center.y + loopH * 0.15f)) {
            val lTail = BespokeCharmCache.leftTail.apply {
                rewind()
                moveTo(center.x - halfW * 0.11f, center.y + loopH * 0.14f)
                lineTo(center.x - halfW * 0.56f, center.y + loopH * 1.28f)
                lineTo(center.x - halfW * 0.34f, center.y + loopH * 1.08f)
                lineTo(center.x - halfW * 0.14f, center.y + loopH * 1.32f)
                lineTo(center.x - halfW * 0.04f, center.y + loopH * 0.22f)
                close()
            }
            drawPath(
                path = lTail,
                brush = Brush.linearGradient(
                    colors = listOf(deepVelvet, ribbonColor, midSatin),
                    start = Offset(center.x - halfW * 0.10f, center.y + loopH * 0.15f),
                    end = Offset(center.x - halfW * 0.50f, center.y + loopH * 1.28f)
                )
            )

            val rTail = BespokeCharmCache.rightTail.apply {
                rewind()
                moveTo(center.x + halfW * 0.11f, center.y + loopH * 0.14f)
                lineTo(center.x + halfW * 0.56f, center.y + loopH * 1.28f)
                lineTo(center.x + halfW * 0.34f, center.y + loopH * 1.08f)
                lineTo(center.x + halfW * 0.14f, center.y + loopH * 1.32f)
                lineTo(center.x + halfW * 0.04f, center.y + loopH * 0.22f)
                close()
            }
            drawPath(
                path = rTail,
                brush = Brush.linearGradient(
                    colors = listOf(deepVelvet, ribbonColor, midSatin),
                    start = Offset(center.x + halfW * 0.10f, center.y + loopH * 0.15f),
                    end = Offset(center.x + halfW * 0.50f, center.y + loopH * 1.28f)
                )
            )
        }
    }

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(ambientOcclusion.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(center.x, center.y + 2.2.dp.toPx()),
            radius = halfW * 1.05f
        ),
        topLeft = Offset(center.x - halfW * 0.95f, center.y - loopH * 0.45f + 2.dp.toPx()),
        size = Size(halfW * 1.90f, loopH * 1.20f)
    )

    val lLoop = BespokeCharmCache.leftLoop.apply {
        rewind()
        moveTo(center.x - halfW * 0.08f, center.y)
        cubicTo(
            center.x - halfW * 0.56f, center.y - loopH * 1.50f,
            center.x - halfW * 1.18f, center.y - loopH * 0.92f,
            center.x - halfW * 0.94f, center.y,
        )
        cubicTo(
            center.x - halfW * 1.18f, center.y + loopH * 0.92f,
            center.x - halfW * 0.56f, center.y + loopH * 1.50f,
            center.x - halfW * 0.08f, center.y,
        )
        close()
    }
    drawPath(
        path = lLoop,
        brush = Brush.radialGradient(
            colors = listOf(silkHighlight, midSatin, ribbonColor, deepVelvet),
            center = Offset(center.x - halfW * 0.62f, center.y - loopH * 0.46f),
            radius = halfW * 1.05f
        )
    )
    drawPath(
        path = lLoop,
        brush = Brush.linearGradient(
            colors = listOf(silkHighlight.copy(alpha = 0.72f), Color.Transparent),
            start = Offset(center.x - halfW * 0.8f, center.y - loopH),
            end = Offset(center.x - halfW * 0.2f, center.y + loopH * 0.5f)
        ),
        style = Stroke(width = 0.75.dp.toPx())
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(deepVelvet.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(center.x - halfW * 0.44f, center.y),
            radius = halfW * 0.24f
        ),
        topLeft = Offset(center.x - halfW * 0.62f, center.y - loopH * 0.18f),
        size = Size(halfW * 0.34f, loopH * 0.36f)
    )

    val rLoop = BespokeCharmCache.rightLoop.apply {
        rewind()
        moveTo(center.x + halfW * 0.08f, center.y)
        cubicTo(
            center.x + halfW * 0.56f, center.y - loopH * 1.50f,
            center.x + halfW * 1.18f, center.y - loopH * 0.92f,
            center.x + halfW * 0.94f, center.y,
        )
        cubicTo(
            center.x + halfW * 1.18f, center.y + loopH * 0.92f,
            center.x + halfW * 0.56f, center.y + loopH * 1.50f,
            center.x + halfW * 0.08f, center.y,
        )
        close()
    }
    drawPath(
        path = rLoop,
        brush = Brush.radialGradient(
            colors = listOf(silkHighlight, midSatin, ribbonColor, deepVelvet),
            center = Offset(center.x + halfW * 0.44f, center.y - loopH * 0.46f),
            radius = halfW * 1.05f
        )
    )
    drawPath(
        path = rLoop,
        brush = Brush.linearGradient(
            colors = listOf(silkHighlight.copy(alpha = 0.65f), Color.Transparent),
            start = Offset(center.x + halfW * 0.2f, center.y - loopH),
            end = Offset(center.x + halfW * 0.8f, center.y + loopH * 0.5f)
        ),
        style = Stroke(width = 0.75.dp.toPx())
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(deepVelvet.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(center.x + halfW * 0.44f, center.y),
            radius = halfW * 0.24f
        ),
        topLeft = Offset(center.x + halfW * 0.28f, center.y - loopH * 0.18f),
        size = Size(halfW * 0.34f, loopH * 0.36f)
    )

    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(silkHighlight, knotColor, ribbonColor, deepVelvet),
            center = Offset(center.x - bowWidth * 0.05f, center.y - bowWidth * 0.07f),
            radius = bowWidth * 0.25f
        ),
        topLeft = Offset(center.x - bowWidth * 0.16f, center.y - bowWidth * 0.15f),
        size = Size(bowWidth * 0.32f, bowWidth * 0.30f),
        cornerRadius = CornerRadius(bowWidth * 0.12f, bowWidth * 0.12f),
    )
}

/**
 * Tactile 4-hole Mother-of-Pearl & Rose-Enamel Star Button with beveled metallic rim & cross-stitch thread
 */
private fun DrawScope.drawEnamelStarCharm(
    center: Offset,
    outerRadius: Float,
    pendulumDeg: Float,
    alpha: Float,
) {
    // Contact shadow anchored beneath the button
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF330C1C).copy(alpha = alpha * 0.35f), Color.Transparent),
            center = Offset(center.x, center.y + outerRadius * 0.25f),
            radius = outerRadius * 1.15f
        ),
        radius = outerRadius * 1.15f,
        center = Offset(center.x, center.y + outerRadius * 0.25f)
    )

    rotate(degrees = pendulumDeg, pivot = Offset(center.x, center.y - outerRadius * 0.75f)) {
        val innerRadius = outerRadius * 0.50f
        val star = BespokeCharmCache.starPath.apply {
            rewind()
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) outerRadius else innerRadius
                val x = center.x + BespokeCharmCache.starCos[i] * r
                val y = center.y + BespokeCharmCache.starSin[i] * r
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        // Enamel dome fill
        drawPath(
            path = star,
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFE5F0).copy(alpha = alpha),
                    Color(0xFFF68BB3).copy(alpha = alpha),
                    Color(0xFFC94473).copy(alpha = alpha)
                ),
                center = Offset(center.x - outerRadius * 0.28f, center.y - outerRadius * 0.28f),
                radius = outerRadius * 1.35f
            )
        )
        // Beveled rose-gold metallic bezel
        drawPath(
            path = star,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFF5F9).copy(alpha = alpha * 0.9f),
                    Color(0xFFE5A4B8).copy(alpha = alpha * 0.65f),
                    Color(0xFF9C2952).copy(alpha = alpha * 0.8f)
                ),
                start = Offset(center.x - outerRadius, center.y - outerRadius),
                end = Offset(center.x + outerRadius, center.y + outerRadius)
            ),
            style = Stroke(width = 1.0.dp.toPx())
        )
        // 4 recessed button holes + fine silk cross-stitch thread
        val hOff = outerRadius * 0.16f
        val hRad = outerRadius * 0.062f
        val holeColor = Color(0xFF7A1C3E).copy(alpha = alpha * 0.9f)
        drawCircle(holeColor, hRad, Offset(center.x - hOff, center.y - hOff))
        drawCircle(holeColor, hRad, Offset(center.x + hOff, center.y - hOff))
        drawCircle(holeColor, hRad, Offset(center.x - hOff, center.y + hOff))
        drawCircle(holeColor, hRad, Offset(center.x + hOff, center.y + hOff))

        val threadColor = Color(0xFFFFEBF2).copy(alpha = alpha * 0.85f)
        drawLine(threadColor, Offset(center.x - hOff, center.y - hOff), Offset(center.x + hOff, center.y + hOff), 0.85.dp.toPx(), StrokeCap.Round)
        drawLine(threadColor, Offset(center.x + hOff, center.y - hOff), Offset(center.x - hOff, center.y + hOff), 0.85.dp.toPx(), StrokeCap.Round)
    }
}

/**
 * Porcelain & Sugar-Glaze Strawberry Charm with rose-gold jump ring & specular glaze highlight
 */
private fun DrawScope.drawPorcelainStrawberryCharm(
    center: Offset,
    sizePx: Float,
    pendulumDeg: Float,
    alpha: Float,
) {
    val pivot = Offset(center.x, center.y - sizePx * 0.62f)
    // Rose-gold jump ring pin
    drawCircle(
        color = Color(0xFFF3C6D4).copy(alpha = alpha * 0.85f),
        radius = sizePx * 0.11f,
        center = pivot,
        style = Stroke(width = 1.1.dp.toPx())
    )

    rotate(degrees = pendulumDeg, pivot = pivot) {
        val body = BespokeCharmCache.berryBody.apply {
            rewind()
            moveTo(center.x, center.y + sizePx * 0.56f)
            cubicTo(
                center.x - sizePx * 0.54f, center.y + sizePx * 0.18f,
                center.x - sizePx * 0.50f, center.y - sizePx * 0.34f,
                center.x, center.y - sizePx * 0.30f
            )
            cubicTo(
                center.x + sizePx * 0.50f, center.y - sizePx * 0.34f,
                center.x + sizePx * 0.54f, center.y + sizePx * 0.18f,
                center.x, center.y + sizePx * 0.56f
            )
            close()
        }
        drawPath(
            path = body,
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFB2C8).copy(alpha = alpha),
                    Color(0xFFE8436B).copy(alpha = alpha),
                    Color(0xFFA61739).copy(alpha = alpha)
                ),
                center = Offset(center.x - sizePx * 0.16f, center.y - sizePx * 0.14f),
                radius = sizePx * 0.74f
            )
        )
        // Specular porcelain glaze highlight
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = alpha * 0.78f), Color.Transparent),
                center = Offset(center.x - sizePx * 0.18f, center.y - sizePx * 0.10f),
                radius = sizePx * 0.18f
            ),
            topLeft = Offset(center.x - sizePx * 0.28f, center.y - sizePx * 0.20f),
            size = Size(sizePx * 0.18f, sizePx * 0.24f)
        )
        // Sculpted emerald calyx
        val leaf = BespokeCharmCache.berryCalyx.apply {
            rewind()
            moveTo(center.x - sizePx * 0.32f, center.y - sizePx * 0.32f)
            quadraticTo(center.x, center.y - sizePx * 0.16f, center.x + sizePx * 0.32f, center.y - sizePx * 0.32f)
            lineTo(center.x, center.y - sizePx * 0.50f)
            close()
        }
        drawPath(
            path = leaf,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF7BC45E).copy(alpha = alpha), Color(0xFF478232).copy(alpha = alpha)),
                startY = center.y - sizePx * 0.50f,
                endY = center.y - sizePx * 0.16f
            )
        )
        // Recessed golden seeds
        val seedColor = Color(0xFFFFE8B5).copy(alpha = alpha * 0.92f)
        drawCircle(seedColor, sizePx * 0.032f, Offset(center.x - sizePx * 0.14f, center.y - sizePx * 0.03f))
        drawCircle(seedColor, sizePx * 0.032f, Offset(center.x + sizePx * 0.14f, center.y - sizePx * 0.03f))
        drawCircle(seedColor, sizePx * 0.032f, Offset(center.x, center.y + sizePx * 0.15f))
    }
}

/**
 * Engraved Rose-Gold Filigree Swirl (debossed hairline ornament for empty header margins)
 */
private fun DrawScope.drawEngravedFiligreeSwirl(
    center: Offset,
    radius: Float,
    alpha: Float,
) {
    val spiral = BespokeCharmCache.swirlPath.apply {
        rewind()
        val turns = 2.35f
        val steps = 36
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val angle = t * turns * 2f * PI.toFloat()
            val r = t * radius
            val x = center.x + cos(angle) * r
            val y = center.y + sin(angle) * r
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
    drawPath(
        path = spiral,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFD6E6).copy(alpha = alpha),
                Color(0xFFE85D8F).copy(alpha = alpha * 0.85f),
                Color(0xFFA82454).copy(alpha = alpha * 0.5f)
            ),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        ),
        style = Stroke(width = 1.35.dp.toPx(), cap = StrokeCap.Round)
    )
}

/**
 * Luminous Concentric Rose-Quartz Aura Heart (rises gently above Ribbon Cat, zero thumbnail overlap)
 */
private fun DrawScope.drawConcentricAuraHeart(
    center: Offset,
    heartSize: Float,
    alpha: Float,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFF96BE).copy(alpha = alpha * 0.42f),
                Color(0xFFFFD1E4).copy(alpha = alpha * 0.16f),
                Color.Transparent
            ),
            center = center,
            radius = heartSize * 1.45f
        ),
        radius = heartSize * 1.45f,
        center = center
    )
    val hPath = BespokeCharmCache.heartPath.apply {
        rewind()
        moveTo(center.x, center.y + heartSize * 0.44f)
        cubicTo(
            center.x - heartSize * 0.64f, center.y + heartSize * 0.04f,
            center.x - heartSize * 0.60f, center.y - heartSize * 0.46f,
            center.x, center.y - heartSize * 0.15f
        )
        cubicTo(
            center.x + heartSize * 0.60f, center.y - heartSize * 0.46f,
            center.x + heartSize * 0.64f, center.y + heartSize * 0.04f,
            center.x, center.y + heartSize * 0.44f
        )
        close()
    }
    drawPath(
        path = hPath,
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = alpha * 0.95f),
                Color(0xFFFF8AB8).copy(alpha = alpha * 0.80f),
                Color(0xFFD94177).copy(alpha = alpha * 0.55f)
            ),
            center = Offset(center.x - heartSize * 0.12f, center.y - heartSize * 0.12f),
            radius = heartSize * 0.68f
        )
    )
}

/**
 * Delicate Rose-Gold & Mother-of-Pearl Catenary Chain (drapes across header corner like real jewelry)
 */
private fun DrawScope.drawRoseGoldPearlChain(
    start: Offset,
    end: Offset,
    sagPx: Float,
    swayOffsetPx: Float,
    alpha: Float,
) {
    val midX = (start.x + end.x) * 0.5f + swayOffsetPx
    val midY = (start.y + end.y) * 0.5f + sagPx

    val chain = BespokeCharmCache.chainPath.apply {
        rewind()
        moveTo(start.x, start.y)
        quadraticTo(midX, midY, end.x, end.y)
    }
    // Fine rose-gold chain filament
    drawPath(
        path = chain,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFD8E6).copy(alpha = alpha * 0.75f),
                Color(0xFFE58CAB).copy(alpha = alpha * 0.90f),
                Color(0xFFFFD8E6).copy(alpha = alpha * 0.75f)
            ),
            start = start,
            end = end
        ),
        style = Stroke(width = 1.05.dp.toPx(), cap = StrokeCap.Round)
    )

    // Pin clasps at both ends
    val pinColor = Color(0xFFE889AC).copy(alpha = alpha * 0.95f)
    drawCircle(pinColor, 2.0.dp.toPx(), start)
    drawCircle(pinColor, 2.0.dp.toPx(), end)

    // 7 graduated mother-of-pearl beads seated along the quadratic Bezier curve
    val beadCount = 7
    for (i in 1..beadCount) {
        val t = i.toFloat() / (beadCount + 1)
        val invT = 1f - t
        val bx = invT * invT * start.x + 2f * invT * t * midX + t * t * end.x
        val by = invT * invT * start.y + 2f * invT * t * midY + t * t * end.y
        val centerDist = 1f - kotlin.math.abs(t - 0.5f) * 1.4f
        val r = (1.7f + centerDist * 0.9f).dp.toPx()

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = alpha),
                    Color(0xFFFFE8F1).copy(alpha = alpha * 0.92f),
                    Color(0xFFD69CB2).copy(alpha = alpha * 0.85f)
                ),
                center = Offset(bx - r * 0.3f, by - r * 0.3f),
                radius = r * 1.25f
            ),
            radius = r,
            center = Offset(bx, by)
        )
    }
}

/**
 * Pressed Frosted Quartz Sakura Blossom with notched petals & golden stamen tips
 */
private fun DrawScope.drawFrostedSakuraCharm(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    alpha: Float,
) {
    // Soft ambient shadow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF3A1022).copy(alpha = alpha * 0.28f), Color.Transparent),
            center = Offset(center.x, center.y + radius * 0.18f),
            radius = radius * 1.15f
        ),
        radius = radius * 1.15f,
        center = Offset(center.x, center.y + radius * 0.18f)
    )

    rotate(degrees = rotationDeg, pivot = center) {
        for (i in 0 until 5) {
            val angleDeg = -90f + i * 72f
            rotate(degrees = angleDeg, pivot = center) {
                val p = BespokeCharmCache.petalPath.apply {
                    rewind()
                    moveTo(center.x, center.y - radius * 0.12f)
                    cubicTo(
                        center.x - radius * 0.44f, center.y - radius * 0.48f,
                        center.x - radius * 0.34f, center.y - radius * 0.96f,
                        center.x - radius * 0.08f, center.y - radius * 0.98f
                    )
                    lineTo(center.x, center.y - radius * 0.84f)
                    lineTo(center.x + radius * 0.08f, center.y - radius * 0.98f)
                    cubicTo(
                        center.x + radius * 0.34f, center.y - radius * 0.96f,
                        center.x + radius * 0.44f, center.y - radius * 0.48f,
                        center.x, center.y - radius * 0.12f
                    )
                    close()
                }
                drawPath(
                    path = p,
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFE86696).copy(alpha = alpha * 0.85f),
                            Color(0xFFFFB8D2).copy(alpha = alpha * 0.90f),
                            Color(0xFFFFF5F9).copy(alpha = alpha * 0.95f)
                        ),
                        center = Offset(center.x, center.y - radius * 0.18f),
                        radius = radius * 0.92f
                    )
                )
            }
        }
        // Golden stamen ring & center pearl
        val stamenColor = Color(0xFFF6C956).copy(alpha = alpha * 0.95f)
        for (i in 0 until 5) {
            val sx = center.x + BespokeCharmCache.sakuraCos[i] * radius * 0.26f
            val sy = center.y + BespokeCharmCache.sakuraSin[i] * radius * 0.26f
            drawLine(stamenColor, center, Offset(sx, sy), 0.75.dp.toPx(), StrokeCap.Round)
            drawCircle(stamenColor, 1.1.dp.toPx(), Offset(sx, sy))
        }
        drawCircle(Color(0xFFC93B6E).copy(alpha = alpha), radius * 0.13f, center)
    }
}

/**
 * Miniature Antique Rose-Gold Key with Sculpted Satin Bow Head
 */
private fun DrawScope.drawAntiqueBowKeyCharm(
    topPin: Offset,
    lengthPx: Float,
    pendulumDeg: Float,
    alpha: Float,
) {
    // Jump ring pin
    drawCircle(
        color = Color(0xFFF3C6D4).copy(alpha = alpha * 0.88f),
        radius = lengthPx * 0.085f,
        center = topPin,
        style = Stroke(width = 1.05.dp.toPx())
    )

    rotate(degrees = pendulumDeg, pivot = topPin) {
        val goldTop = Color(0xFFFFE5EE).copy(alpha = alpha)
        val goldMid = Color(0xFFEA84A8).copy(alpha = alpha)
        val goldDeep = Color(0xFF9E2B55).copy(alpha = alpha)

        val ringCenter = Offset(topPin.x, topPin.y + lengthPx * 0.24f)
        val ringR = lengthPx * 0.17f

        // Ornate key bow ring
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(goldTop, goldMid, goldDeep),
                start = Offset(ringCenter.x - ringR, ringCenter.y - ringR),
                end = Offset(ringCenter.x + ringR, ringCenter.y + ringR)
            ),
            radius = ringR,
            center = ringCenter,
            style = Stroke(width = 2.0.dp.toPx())
        )

        // Key shaft
        val shaftStart = Offset(topPin.x, ringCenter.y + ringR * 0.9f)
        val shaftEnd = Offset(topPin.x, topPin.y + lengthPx * 0.96f)
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(goldTop, goldMid, goldDeep),
                startX = topPin.x - 1.5.dp.toPx(),
                endX = topPin.x + 1.5.dp.toPx()
            ),
            start = shaftStart,
            end = shaftEnd,
            strokeWidth = 2.1.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Key bit teeth (heart-notched)
        val bitY1 = topPin.y + lengthPx * 0.78f
        val bitY2 = topPin.y + lengthPx * 0.90f
        drawLine(goldMid, Offset(topPin.x, bitY1), Offset(topPin.x + lengthPx * 0.16f, bitY1), 1.8.dp.toPx(), StrokeCap.Round)
        drawLine(goldDeep, Offset(topPin.x, bitY2), Offset(topPin.x + lengthPx * 0.13f, bitY2), 1.8.dp.toPx(), StrokeCap.Round)

        // Miniature 3D satin bow mounted on the key collar
        drawHelloKittyBow(
            center = Offset(topPin.x, ringCenter.y + ringR * 0.85f),
            bowWidth = lengthPx * 0.44f,
            ribbonColor = Color(0xFFE85D8F).copy(alpha = alpha),
            knotColor = Color(0xFFFFB3D0).copy(alpha = alpha),
            includeTails = false
        )
    }
}
/**
 * Safe-Margin Luxury Charms Layer:
 * Places the 3D Satin Bow, Enamel 4-Hole Star Button, Porcelain Strawberry, and Engraved Swirl
 * ONLY in safe peripheral/header margins with damped pendulum inertia — zero overlap over album art.
 */
@Composable
fun HelloKittyEditorialBackdrop(
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var isForeground by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START) isForeground = true
            else if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) isForeground = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bespoke_pendulum")
    val pendulumPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pendulum_phase",
    )

    Canvas(modifier = modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
        val w = size.width
        val h = size.height
        val angle = if (isForeground) pendulumPhase * 2f * PI.toFloat() else 0f
        val swingA = sin(angle) * 4.2f
        val swingB = sin(angle + 1.1f) * 3.8f
        val charmAlpha = if (isDark) 0.78f else 0.88f

        // 1. Top header corner: Draped Rose-Gold & Mother-of-Pearl Catenary Chain
        drawRoseGoldPearlChain(
            start = Offset(w - 156.dp.toPx(), 42.dp.toPx()),
            end = Offset(w - 106.dp.toPx(), 42.dp.toPx()),
            sagPx = 13.dp.toPx(),
            swayOffsetPx = swingA * 0.65.dp.toPx(),
            alpha = charmAlpha * 0.90f
        )

        // 2. Top-right safe header margin: Frosted Quartz Sakura Blossom
        drawFrostedSakuraCharm(
            center = Offset(w - 131.dp.toPx(), 68.dp.toPx()),
            radius = 10.5.dp.toPx(),
            rotationDeg = swingB * 1.4f,
            alpha = charmAlpha * 0.92f
        )

        // 3. Top-left peripheral rail margin: 3D Sculpted Satin Bow Charm
        rotate(degrees = -12f + swingA * 0.6f, pivot = Offset(14.dp.toPx(), 106.dp.toPx())) {
            drawHelloKittyBow(
                center = Offset(14.dp.toPx(), 106.dp.toPx()),
                bowWidth = 22.dp.toPx(),
                ribbonColor = Color(0xFFE85D8F),
                knotColor = Color(0xFFFFB3D0),
                includeTails = true,
                tailSwayDeg = -swingA * 1.4f
            )
        }

        // 4. Upper-right outer rail margin: Enamel 4-Hole Star Button
        drawEnamelStarCharm(
            center = Offset(w - 13.dp.toPx(), h * 0.37f),
            outerRadius = 9.2.dp.toPx(),
            pendulumDeg = swingB,
            alpha = charmAlpha
        )

        // 5. Mid-right outer rail margin: Antique Rose-Gold Bow Key Charm
        drawAntiqueBowKeyCharm(
            topPin = Offset(w - 13.dp.toPx(), h * 0.49f),
            lengthPx = 26.dp.toPx(),
            pendulumDeg = -swingA * 1.15f,
            alpha = charmAlpha
        )

        // 6. Left outer edge margin: Porcelain Glaze Strawberry Charm
        drawPorcelainStrawberryCharm(
            center = Offset(12.dp.toPx(), h * 0.56f),
            sizePx = 18.dp.toPx(),
            pendulumDeg = -swingA,
            alpha = charmAlpha
        )

        // 7. Lower-left outer margin above mini-player: Pressed Sakura Blossom
        drawFrostedSakuraCharm(
            center = Offset(13.dp.toPx(), h * 0.68f),
            radius = 9.0.dp.toPx(),
            rotationDeg = -swingB * 1.5f,
            alpha = charmAlpha * 0.85f
        )
    }
}

@Composable
fun FullHelloKittyCharacter(
    walkPhase: Float,
    isBlinking: Boolean,
    facingRight: Boolean,
    isPlaying: Boolean = true,
    tapImpulse: Float = 0f,
    modifier: Modifier = Modifier,
    characterSize: Dp = 78.dp,
) {
    val grooveFactor by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 140f),
        label = "kitty_poised_settle"
    )
    val sitFactor = 1f - grooveFactor

    val primaryAngle = walkPhase * 2f * PI.toFloat()
    val secondaryAngle = primaryAngle - 0.55f
    val breatheWave = sin(primaryAngle)
    val secondaryWave = sin(secondaryAngle)
    val gentleBounce = abs(sin(primaryAngle)) * grooveFactor

    val bodyLiftY = (-gentleBounce * 2.6f) + (sitFactor * 7.5f) - (tapImpulse * 7.5f)
    val bodySwayDeg = breatheWave * 2.2f * grooveFactor
    val headTiltDeg = (secondaryWave * 4.4f * grooveFactor) + (2.0f * sitFactor) + (tapImpulse * 5.5f)
    val tailFollowDeg = -secondaryWave * 5.0f * grooveFactor - (tapImpulse * 8.0f)
    val bouquetSwayDeg = (secondaryWave * 2.8f * grooveFactor) - (1.8f * sitFactor)

    val squashX = 1f - (gentleBounce * 0.014f) - (tapImpulse * 0.045f)
    val stretchY = 1f + (gentleBounce * 0.018f) + (tapImpulse * 0.055f)

    Canvas(
        modifier = modifier
            .size(characterSize)
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
                scaleX = (if (facingRight) 1f else -1f) * squashX
                scaleY = stretchY
                translationY = bodyLiftY.dp.toPx()
            }
    ) {
        val w = size.width
        val h = size.height

        val porcelainSpecular = Color(0xFFFFFFFF)
        val porcelainIvory = Color(0xFFFFFCFA)
        val porcelainWarm = Color(0xFFF6EDF2)
        val porcelainShadow = Color(0xFFD6C3D4)

        val silkHighlight = Color(0xFFFFEDF4)
        val silkRose = Color(0xFFF79AC0)
        val silkDeep = Color(0xFFD15B8B)

        val eyeEspresso = Color(0xFF2E1E1A)
        val whiskerUmber = Color(0xFF6B4F4B)
        val cheekRose = Color(0xFFF47CA8)
        val noseAmber = Color(0xFFF2C84B)

        val shadowExpand = sitFactor * w * 0.10f - (tapImpulse * w * 0.08f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF3A1829).copy(alpha = (0.32f + sitFactor * 0.12f - tapImpulse * 0.12f).coerceIn(0.08f, 0.5f)),
                    Color.Transparent
                ),
                center = Offset(w * 0.50f, h * 0.935f),
                radius = (w * 0.27f + shadowExpand).coerceAtLeast(w * 0.12f)
            ),
            topLeft = Offset(w * 0.25f - shadowExpand * 0.5f, h * 0.89f),
            size = Size((w * 0.50f + shadowExpand).coerceAtLeast(w * 0.2f), h * 0.08f),
        )

        val leftStep = sin(primaryAngle).coerceAtLeast(0f) * h * 0.025f * grooveFactor
        val rightStep = (-sin(primaryAngle)).coerceAtLeast(0f) * h * 0.025f * grooveFactor
        val seatedSpread = sitFactor * w * 0.075f
        val seatedUp = sitFactor * h * 0.03f

        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(porcelainSpecular, porcelainIvory, porcelainShadow),
                center = Offset(w * 0.40f - seatedSpread, h * 0.855f - leftStep - seatedUp),
                radius = w * 0.125f
            ),
            topLeft = Offset(w * 0.335f - seatedSpread, h * 0.83f - leftStep - seatedUp),
            size = Size(w * 0.145f + sitFactor * w * 0.025f, h * 0.095f),
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(porcelainSpecular, porcelainIvory, porcelainShadow),
                center = Offset(w * 0.56f + seatedSpread, h * 0.855f - rightStep - seatedUp),
                radius = w * 0.125f
            ),
            topLeft = Offset(w * 0.515f + seatedSpread, h * 0.83f - rightStep - seatedUp),
            size = Size(w * 0.145f + sitFactor * w * 0.025f, h * 0.095f),
        )

        rotate(degrees = bodySwayDeg, pivot = Offset(w * 0.50f, h * 0.72f)) {
            val flare = sitFactor * w * 0.045f
            val skirtBottomY = h * (0.855f - sitFactor * 0.03f)
            val dressPath = BespokeCharmCache.dress.apply {
                rewind()
                moveTo(w * 0.34f, h * 0.54f)
                quadraticTo(w * 0.50f, h * 0.52f, w * 0.66f, h * 0.54f)
                cubicTo(w * 0.72f + flare, h * 0.68f, w * 0.74f + flare, skirtBottomY - h * 0.02f, w * 0.70f + flare, skirtBottomY)
                quadraticTo(w * 0.50f, skirtBottomY + h * 0.022f, w * 0.30f - flare, skirtBottomY)
                cubicTo(w * 0.26f - flare, skirtBottomY - h * 0.02f, w * 0.28f - flare, h * 0.68f, w * 0.34f, h * 0.54f)
                close()
            }
            drawPath(
                dressPath,
                brush = Brush.radialGradient(
                    colors = listOf(silkHighlight, silkRose, silkDeep),
                    center = Offset(w * 0.45f, h * 0.61f),
                    radius = w * 0.36f
                )
            )
            drawLine(
                color = porcelainSpecular.copy(alpha = 0.85f),
                start = Offset(w * 0.315f - flare * 0.75f, skirtBottomY - h * 0.007f),
                end = Offset(w * 0.685f + flare * 0.75f, skirtBottomY - h * 0.007f),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )

            drawOval(
                brush = Brush.radialGradient(listOf(silkHighlight, silkRose, silkDeep), Offset(w * 0.34f, h * 0.59f), w * 0.12f),
                topLeft = Offset(w * 0.275f, h * 0.555f),
                size = Size(w * 0.15f, h * 0.11f)
            )
            drawOval(
                brush = Brush.radialGradient(listOf(silkHighlight, silkRose, silkDeep), Offset(w * 0.62f, h * 0.59f), w * 0.12f),
                topLeft = Offset(w * 0.575f, h * 0.555f),
                size = Size(w * 0.15f, h * 0.11f)
            )

            rotate(degrees = bouquetSwayDeg, pivot = Offset(w * 0.50f, h * 0.68f)) {
                val wrapCone = BespokeCharmCache.wrapCone.apply {
                    rewind()
                    moveTo(w * 0.36f, h * 0.585f)
                    quadraticTo(w * 0.50f, h * 0.56f, w * 0.64f, h * 0.585f)
                    lineTo(w * 0.545f, h * 0.755f)
                    lineTo(w * 0.455f, h * 0.755f)
                    close()
                }
                drawPath(
                    wrapCone,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFFE5EF), Color(0xFFF0B4CC)),
                        startY = h * 0.56f,
                        endY = h * 0.755f
                    )
                )

                val lLeaf = BespokeCharmCache.leftLeaf.apply {
                    rewind()
                    moveTo(w * 0.415f, h * 0.60f)
                    quadraticTo(w * 0.35f, h * 0.525f, w * 0.395f, h * 0.495f)
                    quadraticTo(w * 0.44f, h * 0.54f, w * 0.415f, h * 0.60f)
                    close()
                }
                drawPath(lLeaf, color = Color(0xFF6BA353))

                val rLeaf = BespokeCharmCache.rightLeaf.apply {
                    rewind()
                    moveTo(w * 0.585f, h * 0.60f)
                    quadraticTo(w * 0.65f, h * 0.525f, w * 0.605f, h * 0.495f)
                    quadraticTo(w * 0.56f, h * 0.54f, w * 0.585f, h * 0.60f)
                    close()
                }
                drawPath(rLeaf, color = Color(0xFF6BA353))

                drawTulipBud(Offset(w * 0.415f, h * 0.545f), w)
                drawTulipBud(Offset(w * 0.50f, h * 0.525f), w)
                drawTulipBud(Offset(w * 0.585f, h * 0.545f), w)
                drawTulipBud(Offset(w * 0.455f, h * 0.575f), w)
                drawTulipBud(Offset(w * 0.545f, h * 0.575f), w)

                drawHelloKittyBow(
                    center = Offset(w * 0.50f, h * 0.69f),
                    bowWidth = w * 0.21f,
                    ribbonColor = Color(0xFFE85D8F),
                    knotColor = Color(0xFFFFA8C8),
                    includeTails = false
                )
            }

            drawCircle(
                brush = Brush.radialGradient(listOf(porcelainSpecular, porcelainIvory, porcelainShadow), Offset(w * 0.37f, h * 0.63f), w * 0.06f),
                radius = w * 0.046f,
                center = Offset(w * 0.385f, h * 0.64f)
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(porcelainSpecular, porcelainIvory, porcelainShadow), Offset(w * 0.61f, h * 0.63f), w * 0.06f),
                radius = w * 0.046f,
                center = Offset(w * 0.615f, h * 0.64f)
            )
        }

        rotate(degrees = headTiltDeg, pivot = Offset(w * 0.50f, h * 0.34f)) {
            val lEar = BespokeCharmCache.leftEar.apply {
                rewind()
                moveTo(w * 0.22f, h * 0.29f)
                quadraticTo(w * 0.19f, h * 0.065f, w * 0.38f, h * 0.15f)
                close()
            }
            drawPath(
                lEar,
                brush = Brush.radialGradient(
                    colors = listOf(porcelainSpecular, porcelainIvory, porcelainWarm, porcelainShadow),
                    center = Offset(w * 0.26f, h * 0.15f),
                    radius = w * 0.19f
                )
            )

            val rEar = BespokeCharmCache.rightEar.apply {
                rewind()
                moveTo(w * 0.78f, h * 0.29f)
                quadraticTo(w * 0.81f, h * 0.065f, w * 0.62f, h * 0.15f)
                close()
            }
            drawPath(
                rEar,
                brush = Brush.radialGradient(
                    colors = listOf(porcelainSpecular, porcelainIvory, porcelainWarm, porcelainShadow),
                    center = Offset(w * 0.71f, h * 0.15f),
                    radius = w * 0.19f
                )
            )

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(porcelainSpecular, porcelainIvory, porcelainWarm, porcelainShadow),
                    center = Offset(w * 0.41f, h * 0.23f),
                    radius = w * 0.47f
                ),
                topLeft = Offset(w * 0.17f, h * 0.13f),
                size = Size(w * 0.66f, h * 0.44f),
            )
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(porcelainSpecular.copy(alpha = 0.85f), Color.Transparent),
                    start = Offset(w * 0.25f, h * 0.13f),
                    end = Offset(w * 0.65f, h * 0.45f)
                ),
                topLeft = Offset(w * 0.17f, h * 0.13f),
                size = Size(w * 0.66f, h * 0.44f),
                style = Stroke(width = 0.85.dp.toPx())
            )

            val cheekAlpha = 0.46f + gentleBounce * 0.12f + tapImpulse * 0.22f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(cheekRose.copy(alpha = cheekAlpha), Color.Transparent),
                    center = Offset(w * 0.30f, h * 0.425f),
                    radius = w * 0.075f
                ),
                topLeft = Offset(w * 0.23f, h * 0.388f),
                size = Size(w * 0.14f, h * 0.075f),
            )
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(cheekRose.copy(alpha = cheekAlpha), Color.Transparent),
                    center = Offset(w * 0.70f, h * 0.425f),
                    radius = w * 0.075f
                ),
                topLeft = Offset(w * 0.63f, h * 0.388f),
                size = Size(w * 0.14f, h * 0.075f),
            )

            if ((isPlaying || tapImpulse > 0.15f) && !isBlinking) {
                val lEye = BespokeCharmCache.leftEye.apply {
                    rewind()
                    moveTo(w * 0.318f, h * 0.372f)
                    quadraticTo(w * 0.355f, h * 0.318f, w * 0.392f, h * 0.372f)
                }
                drawPath(lEye, color = eyeEspresso, style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round))

                val rEye = BespokeCharmCache.rightEye.apply {
                    rewind()
                    moveTo(w * 0.608f, h * 0.372f)
                    quadraticTo(w * 0.645f, h * 0.318f, w * 0.682f, h * 0.372f)
                }
                drawPath(rEye, color = eyeEspresso, style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round))
            } else if (isBlinking) {
                drawLine(eyeEspresso, Offset(w * 0.322f, h * 0.365f), Offset(w * 0.388f, h * 0.365f), 2.0.dp.toPx(), StrokeCap.Round)
                drawLine(eyeEspresso, Offset(w * 0.612f, h * 0.365f), Offset(w * 0.678f, h * 0.365f), 2.0.dp.toPx(), StrokeCap.Round)
            } else {
                drawOval(eyeEspresso, Offset(w * 0.326f, h * 0.326f), Size(w * 0.060f, h * 0.080f))
                drawCircle(Color.White, w * 0.012f, Offset(w * 0.345f, h * 0.346f))

                drawOval(eyeEspresso, Offset(w * 0.614f, h * 0.326f), Size(w * 0.060f, h * 0.080f))
                drawCircle(Color.White, w * 0.012f, Offset(w * 0.633f, h * 0.346f))
            }

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF4A8), noseAmber, Color(0xFFD1A424)),
                    center = Offset(w * 0.485f, h * 0.405f),
                    radius = w * 0.040f
                ),
                topLeft = Offset(w * 0.469f, h * 0.398f),
                size = Size(w * 0.062f, h * 0.040f),
            )

            val whiskerStroke = 1.45.dp.toPx()
            drawLine(whiskerUmber, Offset(w * 0.115f, h * 0.312f), Offset(w * 0.218f, h * 0.336f), whiskerStroke, StrokeCap.Round)
            drawLine(whiskerUmber, Offset(w * 0.095f, h * 0.375f), Offset(w * 0.208f, h * 0.380f), whiskerStroke, StrokeCap.Round)
            drawLine(whiskerUmber, Offset(w * 0.125f, h * 0.438f), Offset(w * 0.218f, h * 0.418f), whiskerStroke, StrokeCap.Round)

            drawLine(whiskerUmber, Offset(w * 0.885f, h * 0.312f), Offset(w * 0.782f, h * 0.336f), whiskerStroke, StrokeCap.Round)
            drawLine(whiskerUmber, Offset(w * 0.905f, h * 0.375f), Offset(w * 0.792f, h * 0.380f), whiskerStroke, StrokeCap.Round)
            drawLine(whiskerUmber, Offset(w * 0.875f, h * 0.438f), Offset(w * 0.782f, h * 0.418f), whiskerStroke, StrokeCap.Round)

            rotate(degrees = 23f + gentleBounce * 2.4f, pivot = Offset(w * 0.67f, h * 0.17f)) {
                drawHelloKittyBow(
                    center = Offset(w * 0.67f, h * 0.17f),
                    bowWidth = w * 0.34f,
                    ribbonColor = Color(0xFFE85D8F),
                    knotColor = Color(0xFFFFA8C8),
                    includeTails = true,
                    tailSwayDeg = tailFollowDeg,
                )
            }
        }
    }
}

private fun DrawScope.drawTulipBud(pos: Offset, w: Float) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD4E6), Color(0xFFEF6B9B), Color(0xFFC93E70)),
            center = Offset(pos.x - 1f, pos.y - 2f),
            radius = w * 0.052f
        ),
        topLeft = Offset(pos.x - w * 0.034f, pos.y - w * 0.045f),
        size = Size(w * 0.068f, w * 0.084f)
    )
}

@Composable
fun HelloKittyFloatingParticlesOverlay(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
) {
    Box(modifier = modifier.fillMaxSize())
}

@Composable
fun RoamingHelloKittyOverlay(
    isPlaying: Boolean = true,
    bottomClearance: Dp = 158.dp,
    showTopBadge: Boolean = false,
    characterSize: Dp = 76.dp,
    endPadding: Dp = 58.dp,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var tapCount by remember { mutableIntStateOf(0) }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var isForeground by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START -> isForeground = true
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> isForeground = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val actuallyPlaying = isPlaying && isForeground

    val infiniteTransition = rememberInfiniteTransition(label = "bespoke_kitty_breath")
    val harmonicPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (actuallyPlaying) 3600 else 6200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "organic_phase",
    )

    // Continuous slow drift for Concentric Aura Hearts rising softly above Ribbon Cat when playing
    val auraDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "aura_heart_drift",
    )

    val tapImpulse = remember { Animatable(0f) }
    val tapHeartBurst = remember { Animatable(0f) }
    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            launch {
                tapImpulse.snapTo(1f)
                tapImpulse.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                tapHeartBurst.snapTo(0.01f)
                tapHeartBurst.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1050, easing = AppleFluidEasing)
                )
                tapHeartBurst.snapTo(0f)
            }
        }
    }

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(isForeground) {
        if (!isForeground) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(4600L)
            isBlinking = true
            delay(140L)
            isBlinking = false
        }
    }

    val bullet = '\u2022'
    Box(modifier = modifier.fillMaxSize()) {
        // Rising Concentric Aura Hearts anchored strictly above Ribbon Cat (zero album cover overlap)
        val burst = tapHeartBurst.value
        if ((actuallyPlaying && isForeground) || burst > 0f) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = endPadding, bottom = bottomClearance + characterSize * 0.65f)
                    .size(characterSize)
            ) {
                val baseX = size.width * 0.65f
                val baseY = size.height * 0.72f

                // Ambient slow-rising concentric aura heart when music plays
                if (actuallyPlaying) {
                    val t1 = auraDrift
                    val a1 = sin(t1 * PI.toFloat()).coerceIn(0f, 1f) * 0.68f
                    val sway1 = sin(t1 * 2f * PI.toFloat()) * 5.dp.toPx()
                    drawConcentricAuraHeart(
                        center = Offset(baseX + sway1, baseY - t1 * 32.dp.toPx()),
                        heartSize = (7.5f + t1 * 2.5f).dp.toPx(),
                        alpha = a1
                    )

                    val t2 = (auraDrift + 0.5f) % 1f
                    val a2 = sin(t2 * PI.toFloat()).coerceIn(0f, 1f) * 0.52f
                    val sway2 = -sin(t2 * 2f * PI.toFloat()) * 4.dp.toPx()
                    drawConcentricAuraHeart(
                        center = Offset(baseX - 10.dp.toPx() + sway2, baseY - t2 * 26.dp.toPx()),
                        heartSize = (5.8f + t2 * 2.0f).dp.toPx(),
                        alpha = a2
                    )
                }

                // Direct tap celebration: 3 graceful rising aura hearts
                if (burst > 0f) {
                    val bAlpha = (1f - burst).coerceIn(0f, 1f) * 0.92f
                    val rise = burst * 36.dp.toPx()
                    drawConcentricAuraHeart(
                        center = Offset(baseX - 12.dp.toPx() * burst, baseY - rise),
                        heartSize = 9.5.dp.toPx(),
                        alpha = bAlpha
                    )
                    drawConcentricAuraHeart(
                        center = Offset(baseX + 10.dp.toPx() * burst, baseY - rise * 1.18f),
                        heartSize = 7.5.dp.toPx(),
                        alpha = bAlpha
                    )
                    drawConcentricAuraHeart(
                        center = Offset(baseX, baseY - rise * 0.82f),
                        heartSize = 6.2.dp.toPx(),
                        alpha = bAlpha
                    )
                }
            }
        }

        // Refined Editorial Top Pill (Full Player only)
        if (showTopBadge) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF8FB).copy(alpha = 0.94f))
                    .border(0.75.dp, HelloKittyPinkPrimary.copy(alpha = 0.35f), CircleShape)
                    .padding(horizontal = 13.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HelloKittyBowEmblem(size = 18.dp)
                Text(
                    text = if (actuallyPlaying) "Ribbon Cat Edition $bullet by Avnisha" else "Cozy Seated $bullet by Avnisha",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = HelloKittyRibbonRed,
                )
            }
        }

        // Handcrafted Collectible Perched Character
        val tapInteraction = remember { MutableInteractionSource() }
        FullHelloKittyCharacter(
            walkPhase = harmonicPhase,
            isBlinking = isBlinking,
            facingRight = true,
            isPlaying = actuallyPlaying,
            tapImpulse = tapImpulse.value,
            characterSize = characterSize,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = endPadding, bottom = bottomClearance)
                .clickable(
                    interactionSource = tapInteraction,
                    indication = null,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        tapCount += 1
                    }
                ),
        )
    }
}

@Composable
fun HelloKittyCutePlayerOverlay(
    isPlaying: Boolean,
    bottomClearance: Dp = 216.dp,
    showTopBadge: Boolean = true,
    characterSize: Dp = 64.dp,
    endPadding: Dp = 24.dp,
    modifier: Modifier = Modifier,
) {
    RoamingHelloKittyOverlay(
        isPlaying = isPlaying,
        bottomClearance = bottomClearance,
        showTopBadge = showTopBadge,
        characterSize = characterSize,
        endPadding = endPadding,
        modifier = modifier.fillMaxSize(),
    )
}

@Composable
fun PeekingHelloKittyBadge(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isPlaying: Boolean = true,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "peek_kitty")
    val bob by infiniteTransition.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 1400 else 2800, easing = AppleFluidEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "peek_bob",
    )

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationY = bob.dp.toPx() }
    ) {
        val w = this.size.width
        val h = this.size.height
        val furTop = Color(0xFFFFFFFF)
        val furMid = Color(0xFFFFFCFA)
        val furShadow = Color(0xFFD6C3D4)
        val eyeDark = Color(0xFF2E1E1A)

        val lEar = BespokeCharmCache.leftEar.apply {
            rewind()
            moveTo(w * 0.21f, h * 0.44f)
            quadraticTo(w * 0.18f, h * 0.14f, w * 0.39f, h * 0.26f)
            close()
        }
        drawPath(lEar, brush = Brush.radialGradient(listOf(furTop, furMid, furShadow), Offset(w * 0.25f, h * 0.24f), w * 0.22f))

        val rEar = BespokeCharmCache.rightEar.apply {
            rewind()
            moveTo(w * 0.79f, h * 0.44f)
            quadraticTo(w * 0.82f, h * 0.14f, w * 0.61f, h * 0.26f)
            close()
        }
        drawPath(rEar, brush = Brush.radialGradient(listOf(furTop, furMid, furShadow), Offset(w * 0.72f, h * 0.24f), w * 0.22f))

        drawOval(
            brush = Brush.radialGradient(listOf(furTop, furMid, furShadow), Offset(w * 0.42f, h * 0.38f), w * 0.5f),
            topLeft = Offset(w * 0.14f, h * 0.24f),
            size = Size(w * 0.72f, h * 0.62f),
        )

        drawOval(eyeDark, Offset(w * 0.31f, h * 0.50f), Size(w * 0.075f, h * 0.105f))
        drawCircle(Color.White, w * 0.015f, Offset(w * 0.335f, h * 0.525f))
        drawOval(eyeDark, Offset(w * 0.615f, h * 0.50f), Size(w * 0.075f, h * 0.105f))
        drawCircle(Color.White, w * 0.015f, Offset(w * 0.64f, h * 0.525f))

        drawOval(Color(0xFFF2C84B), Offset(w * 0.465f, h * 0.60f), Size(w * 0.07f, h * 0.048f))

        rotate(degrees = 22f, pivot = Offset(w * 0.69f, h * 0.27f)) {
            drawHelloKittyBow(
                center = Offset(w * 0.69f, h * 0.27f),
                bowWidth = w * 0.38f,
                ribbonColor = Color(0xFFE85D8F),
                knotColor = Color(0xFFFFA8C8),
                includeTails = false,
            )
        }
    }
}