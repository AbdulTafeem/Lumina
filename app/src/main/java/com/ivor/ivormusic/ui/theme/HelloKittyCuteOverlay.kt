package com.ivor.ivormusic.ui.theme

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding

import android.content.Context
import android.media.AudioManager
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

val HelloKittyPinkPrimary = Color(0xFFFF6B9D)
val HelloKittyRibbonRed = Color(0xFFF25287)

private val AppleFluidEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

// Pre-computed trig tables & scratch paths to eliminate per-frame allocations at 60fps
private object RibbonCatGeometryCache {
    val scratchPath1 = Path()
    val scratchPath2 = Path()
    val scratchPath3 = Path()
    val starCos = FloatArray(10) { i -> cos((-90.0 + i * 36.0) * PI / 180.0).toFloat() }
    val starSin = FloatArray(10) { i -> sin((-90.0 + i * 36.0) * PI / 180.0).toFloat() }
    val burstCos = FloatArray(6) { i -> cos((i * 60.0 - 150.0) * PI / 180.0).toFloat() }
    val burstSin = FloatArray(6) { i -> sin((i * 60.0 - 150.0) * PI / 180.0).toFloat() }
}

@Composable
fun HelloKittyBowEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    ribbonColor: Color = HelloKittyRibbonRed,
    centerColor: Color = Color(0xFFFF9EC2),
) {
    Canvas(modifier = modifier.size(size)) {
        drawHelloKittyBow(
            center = Offset(this.size.width / 2f, this.size.height / 2f),
            bowWidth = this.size.width * 0.90f,
            ribbonColor = ribbonColor,
            knotColor = centerColor,
        )
    }
}

fun DrawScope.drawHelloKittyBow(
    center: Offset,
    bowWidth: Float,
    ribbonColor: Color = Color(0xFFF66D9B),
    knotColor: Color = Color(0xFFFF8FB6),
    includeAuraAndTails: Boolean = true,
) {
    val halfW = bowWidth / 2f
    val loopH = bowWidth * 0.42f
    val silkHighlight = Color(0xFFFFE2EE)
    val softSatin = Color(0xFFFFA8CA)
    val deepVelvet = Color(0xFFC93B6E)

    if (includeAuraAndTails) {
        // Soft radial rose aura halo (matching 3D bow aesthetic)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF7AA8).copy(alpha = 0.28f),
                    Color(0xFFFFB5D0).copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = center,
                radius = bowWidth * 0.92f
            ),
            radius = bowWidth * 0.92f,
            center = center
        )

        // Left notched swallowtail ribbon tail
        val leftTail = Path().apply {
            moveTo(center.x - halfW * 0.12f, center.y + loopH * 0.15f)
            lineTo(center.x - halfW * 0.62f, center.y + loopH * 1.38f)
            lineTo(center.x - halfW * 0.36f, center.y + loopH * 1.15f)
            lineTo(center.x - halfW * 0.14f, center.y + loopH * 1.42f)
            lineTo(center.x - halfW * 0.04f, center.y + loopH * 0.25f)
            close()
        }
        drawPath(
            path = leftTail,
            brush = Brush.linearGradient(
                colors = listOf(deepVelvet, ribbonColor, silkHighlight),
                start = Offset(center.x - halfW * 0.12f, center.y + loopH * 0.15f),
                end = Offset(center.x - halfW * 0.55f, center.y + loopH * 1.38f)
            )
        )

        // Right notched swallowtail ribbon tail
        val rightTail = Path().apply {
            moveTo(center.x + halfW * 0.12f, center.y + loopH * 0.15f)
            lineTo(center.x + halfW * 0.62f, center.y + loopH * 1.38f)
            lineTo(center.x + halfW * 0.36f, center.y + loopH * 1.15f)
            lineTo(center.x + halfW * 0.14f, center.y + loopH * 1.42f)
            lineTo(center.x + halfW * 0.04f, center.y + loopH * 0.25f)
            close()
        }
        drawPath(
            path = rightTail,
            brush = Brush.linearGradient(
                colors = listOf(deepVelvet, ribbonColor, silkHighlight),
                start = Offset(center.x + halfW * 0.12f, center.y + loopH * 0.15f),
                end = Offset(center.x + halfW * 0.55f, center.y + loopH * 1.38f)
            )
        )
    }

    // Soft ambient drop shadow
    drawOval(
        color = Color(0xFF6B2242).copy(alpha = 0.20f),
        topLeft = Offset(center.x - halfW * 0.92f, center.y - loopH * 0.52f + 2.dp.toPx()),
        size = Size(halfW * 1.84f, loopH * 1.24f)
    )

    // Left 3D satin bow loop
    val leftLoop = Path().apply {
        moveTo(center.x - halfW * 0.09f, center.y)
        cubicTo(
            center.x - halfW * 0.58f, center.y - loopH * 1.56f,
            center.x - halfW * 1.22f, center.y - loopH * 0.96f,
            center.x - halfW * 0.96f, center.y,
        )
        cubicTo(
            center.x - halfW * 1.22f, center.y + loopH * 0.96f,
            center.x - halfW * 0.58f, center.y + loopH * 1.56f,
            center.x - halfW * 0.09f, center.y,
        )
        close()
    }
    drawPath(
        path = leftLoop,
        brush = Brush.radialGradient(
            colors = listOf(silkHighlight, softSatin, ribbonColor, deepVelvet),
            center = Offset(center.x - halfW * 0.58f, center.y - loopH * 0.42f),
            radius = halfW * 1.02f
        )
    )
    // Pleated inner crease shadow
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(deepVelvet.copy(alpha = 0.52f), Color.Transparent),
            center = Offset(center.x - halfW * 0.46f, center.y),
            radius = halfW * 0.26f
        ),
        topLeft = Offset(center.x - halfW * 0.66f, center.y - loopH * 0.22f),
        size = Size(halfW * 0.36f, loopH * 0.44f)
    )

    // Right 3D satin bow loop
    val rightLoop = Path().apply {
        moveTo(center.x + halfW * 0.09f, center.y)
        cubicTo(
            center.x + halfW * 0.58f, center.y - loopH * 1.56f,
            center.x + halfW * 1.22f, center.y - loopH * 0.96f,
            center.x + halfW * 0.96f, center.y,
        )
        cubicTo(
            center.x + halfW * 1.22f, center.y + loopH * 0.96f,
            center.x + halfW * 0.58f, center.y + loopH * 1.56f,
            center.x + halfW * 0.09f, center.y,
        )
        close()
    }
    drawPath(
        path = rightLoop,
        brush = Brush.radialGradient(
            colors = listOf(silkHighlight, softSatin, ribbonColor, deepVelvet),
            center = Offset(center.x + halfW * 0.48f, center.y - loopH * 0.42f),
            radius = halfW * 1.02f
        )
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(deepVelvet.copy(alpha = 0.52f), Color.Transparent),
            center = Offset(center.x + halfW * 0.46f, center.y),
            radius = halfW * 0.26f
        ),
        topLeft = Offset(center.x + halfW * 0.30f, center.y - loopH * 0.22f),
        size = Size(halfW * 0.36f, loopH * 0.44f)
    )

    // Sculpted 3D center satin knot
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(silkHighlight, knotColor, ribbonColor, deepVelvet),
            center = Offset(center.x - bowWidth * 0.05f, center.y - bowWidth * 0.07f),
            radius = bowWidth * 0.26f
        ),
        topLeft = Offset(center.x - bowWidth * 0.17f, center.y - bowWidth * 0.16f),
        size = Size(bowWidth * 0.34f, bowWidth * 0.32f),
        cornerRadius = CornerRadius(bowWidth * 0.13f, bowWidth * 0.13f),
    )

    if (includeAuraAndTails) {
        // Twinkling 4-point sparkles beside the bow
        drawFourPointSparkle(
            center = Offset(center.x - halfW * 1.12f, center.y - loopH * 0.65f),
            radius = bowWidth * 0.13f,
            color = Color.White.copy(alpha = 0.92f)
        )
        drawFourPointSparkle(
            center = Offset(center.x + halfW * 1.15f, center.y + loopH * 0.55f),
            radius = bowWidth * 0.09f,
            color = Color(0xFFFFE5F0).copy(alpha = 0.88f)
        )
    }
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val inner = radius * 0.22f
    val p = RibbonCatGeometryCache.scratchPath1.apply {
        rewind()
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner, center.y - inner, center.x + radius, center.y)
        quadraticTo(center.x + inner, center.y + inner, center.x, center.y + radius)
        quadraticTo(center.x - inner, center.y + inner, center.x - radius, center.y)
        quadraticTo(center.x - inner, center.y - inner, center.x, center.y - radius)
        close()
    }
    drawPath(path = p, color = color)
}

private fun DrawScope.drawCozyStarButton(
    center: Offset,
    outerRadius: Float,
    alpha: Float,
) {
    val innerRadius = outerRadius * 0.48f
    val starPath = RibbonCatGeometryCache.scratchPath1.apply {
        rewind()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val x = center.x + RibbonCatGeometryCache.starCos[i] * r
            val y = center.y + RibbonCatGeometryCache.starSin[i] * r
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(
        path = starPath,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFC1D9).copy(alpha = alpha),
                Color(0xFFF06D9B).copy(alpha = alpha),
                Color(0xFFC94473).copy(alpha = alpha)
            ),
            center = Offset(center.x - outerRadius * 0.25f, center.y - outerRadius * 0.25f),
            radius = outerRadius * 1.3f
        )
    )
    val holeOffset = outerRadius * 0.16f
    val holeRadius = outerRadius * 0.065f
    val holeColor = Color(0xFF9C2952).copy(alpha = alpha * 0.85f)
    drawCircle(holeColor, holeRadius, Offset(center.x - holeOffset, center.y - holeOffset))
    drawCircle(holeColor, holeRadius, Offset(center.x + holeOffset, center.y - holeOffset))
    drawCircle(holeColor, holeRadius, Offset(center.x - holeOffset, center.y + holeOffset))
    drawCircle(holeColor, holeRadius, Offset(center.x + holeOffset, center.y + holeOffset))
}

private fun DrawScope.drawCozyStrawberry(
    center: Offset,
    sizePx: Float,
    alpha: Float,
) {
    val body = RibbonCatGeometryCache.scratchPath1.apply {
        rewind()
        moveTo(center.x, center.y + sizePx * 0.56f)
        cubicTo(
            center.x - sizePx * 0.55f, center.y + sizePx * 0.18f,
            center.x - sizePx * 0.52f, center.y - sizePx * 0.36f,
            center.x, center.y - sizePx * 0.32f
        )
        cubicTo(
            center.x + sizePx * 0.52f, center.y - sizePx * 0.36f,
            center.x + sizePx * 0.55f, center.y + sizePx * 0.18f,
            center.x, center.y + sizePx * 0.56f
        )
        close()
    }
    drawPath(
        path = body,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFF8AA8).copy(alpha = alpha),
                Color(0xFFE6355C).copy(alpha = alpha),
                Color(0xFFB31B3E).copy(alpha = alpha)
            ),
            center = Offset(center.x - sizePx * 0.15f, center.y - sizePx * 0.12f),
            radius = sizePx * 0.72f
        )
    )
    val leaf = RibbonCatGeometryCache.scratchPath2.apply {
        rewind()
        moveTo(center.x - sizePx * 0.32f, center.y - sizePx * 0.34f)
        quadraticTo(center.x, center.y - sizePx * 0.18f, center.x + sizePx * 0.32f, center.y - sizePx * 0.34f)
        lineTo(center.x, center.y - sizePx * 0.52f)
        close()
    }
    drawPath(path = leaf, color = Color(0xFF5CA343).copy(alpha = alpha))
    val seedColor = Color(0xFFFFE6B8).copy(alpha = alpha * 0.9f)
    drawCircle(seedColor, sizePx * 0.035f, Offset(center.x - sizePx * 0.14f, center.y - sizePx * 0.04f))
    drawCircle(seedColor, sizePx * 0.035f, Offset(center.x + sizePx * 0.14f, center.y - sizePx * 0.04f))
    drawCircle(seedColor, sizePx * 0.035f, Offset(center.x, center.y + sizePx * 0.14f))
}

private fun DrawScope.drawBlushSpiral(
    center: Offset,
    radius: Float,
    alpha: Float,
) {
    val spiral = RibbonCatGeometryCache.scratchPath1.apply {
        rewind()
        val turns = 2.4f
        val steps = 32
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
        color = Color(0xFFF46D9E).copy(alpha = alpha),
        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawAuraHeart(
    center: Offset,
    heartSize: Float,
    alpha: Float,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFF85B5).copy(alpha = alpha * 0.55f),
                Color(0xFFFFC2DC).copy(alpha = alpha * 0.25f),
                Color.Transparent
            ),
            center = center,
            radius = heartSize * 1.35f
        ),
        radius = heartSize * 1.35f,
        center = center
    )
    val hPath = RibbonCatGeometryCache.scratchPath1.apply {
        rewind()
        moveTo(center.x, center.y + heartSize * 0.45f)
        cubicTo(
            center.x - heartSize * 0.65f, center.y + heartSize * 0.05f,
            center.x - heartSize * 0.62f, center.y - heartSize * 0.48f,
            center.x, center.y - heartSize * 0.16f
        )
        cubicTo(
            center.x + heartSize * 0.62f, center.y - heartSize * 0.48f,
            center.x + heartSize * 0.65f, center.y + heartSize * 0.05f,
            center.x, center.y + heartSize * 0.45f
        )
        close()
    }
    drawPath(
        path = hPath,
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = alpha * 0.95f),
                Color(0xFFFF87B7).copy(alpha = alpha * 0.78f),
                Color(0xFFF25287).copy(alpha = alpha * 0.55f)
            ),
            center = center,
            radius = heartSize * 0.65f
        )
    )
}
@Composable
fun HelloKittyEditorialBackdrop(
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    ) {
        val w = size.width
        val h = size.height
        val watermarkInk = Color(0xFFFF85B3).copy(alpha = 0.075f)
        val hibiscusPetal = Color(0xFFFF9EC4).copy(alpha = 0.14f)
        val hibiscusCore = Color(0xFFF25287).copy(alpha = 0.18f)

        // 1. Oversized Soft Hello Kitty Silhouette Watermark (Right Side)
        val wmCenter = Offset(w * 0.88f, h * 0.46f)
        val wmW = w * 0.68f
        val wmH = wmW * 0.72f
        drawOval(
            color = watermarkInk,
            topLeft = Offset(wmCenter.x - wmW * 0.5f, wmCenter.y - wmH * 0.5f),
            size = Size(wmW, wmH),
            style = Stroke(width = 3.dp.toPx())
        )
        // Oversized Bow Watermark
        rotate(degrees = 22f, pivot = Offset(wmCenter.x - wmW * 0.18f, wmCenter.y - wmH * 0.38f)) {
            drawHelloKittyBow(
                center = Offset(wmCenter.x - wmW * 0.18f, wmCenter.y - wmH * 0.38f),
                bowWidth = wmW * 0.42f,
                ribbonColor = Color(0xFFFF85B3).copy(alpha = 0.11f),
                knotColor = Color(0xFFFFB2D0).copy(alpha = 0.13f)
            )
        }

        // 2. Watercolor Hibiscus Blossom (Top-Left Editorial Accent)
        val flowerCenter = Offset(w * 0.09f, h * 0.11f)
        val petalRadius = w * 0.075f
        for (i in 0 until 5) {
            val angle = (i * 72.0 - 18.0) * PI / 180.0
            val px = flowerCenter.x + (cos(angle) * petalRadius * 0.78f).toFloat()
            val py = flowerCenter.y + (sin(angle) * petalRadius * 0.78f).toFloat()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(hibiscusCore, hibiscusPetal, Color.Transparent),
                    center = Offset(px, py),
                    radius = petalRadius
                ),
                radius = petalRadius,
                center = Offset(px, py)
            )
        }
        drawCircle(color = Color(0xFFFFE082).copy(alpha = 0.32f), radius = 3.dp.toPx(), center = flowerCenter)

        // 3. Flowing Silk Satin Ribbon Swirl (Bottom-Left Subtle Accent)
        val ribbonPath = Path().apply {
            moveTo(w * 0.04f, h * 0.76f)
            cubicTo(w * 0.14f, h * 0.71f, w * 0.22f, h * 0.79f, w * 0.30f, h * 0.74f)
        }
        drawPath(
            path = ribbonPath,
            color = Color(0xFFFF85B3).copy(alpha = 0.16f),
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun FullHelloKittyCharacter(
    walkPhase: Float,
    isBlinking: Boolean,
    facingRight: Boolean,
    isPlaying: Boolean = true,
    modifier: Modifier = Modifier,
    characterSize: Dp = 78.dp,
    endPadding: Dp = 24.dp,
) {
    val danceFactor by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 200f),
        label = "kitty_dance_sit"
    )
    val sitFactor = 1f - danceFactor

    val beatWave = sin(walkPhase * 4f * PI).toFloat()
    val swayWave = sin(walkPhase * 2f * PI).toFloat()
    val beatPulse = abs(beatWave) * danceFactor

    val danceBounceY = -beatPulse * 6.0f
    val sitDropY = sitFactor * 9.5f
    val headTilt = (swayWave * 7.0f * danceFactor) + (2.5f * sitFactor)
    val bodySway = swayWave * 3.5f * danceFactor
    val bouquetSway = (sin(walkPhase * 2f * PI + 0.55f).toFloat() * 5.0f * danceFactor) - (2.5f * sitFactor)
    val breatheScaleY = 1f + (beatPulse * 0.032f)
    val breatheScaleX = 1f - (beatPulse * 0.022f)

    Canvas(
        modifier = modifier
            .size(characterSize)
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
                scaleX = (if (facingRight) 1f else -1f) * breatheScaleX
                scaleY = breatheScaleY
                translationY = (danceBounceY + sitDropY).dp.toPx()
            }
    ) {
        val w = size.width
        val h = size.height

        val furSpecular = Color(0xFFFFFFFF)
        val furPorcelain = Color(0xFFFEF9FC)
        val furMid = Color(0xFFF5EBF3)
        val furAmbientShadow = Color(0xFFDCC9DF)

        val dressHighlight = Color(0xFFFFE8F3)
        val dressPink = Color(0xFFFFB6D5)
        val dressShadow = Color(0xFFE07FA8)

        val eyeChocolate = Color(0xFF3A2722)
        val whiskerBrown = Color(0xFF755752)
        val cheekBlush = Color(0xFFFF96C0)
        val noseGold = Color(0xFFF6D254)

        // Grounded Ambient Contact Shadow
        val shadowExpand = sitFactor * w * 0.12f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF5A2E47).copy(alpha = 0.25f + sitFactor * 0.10f), Color.Transparent),
                center = Offset(w * 0.50f, h * 0.93f),
                radius = w * 0.28f + shadowExpand
            ),
            topLeft = Offset(w * 0.24f - shadowExpand * 0.5f, h * 0.88f),
            size = Size(w * 0.52f + shadowExpand, h * 0.09f),
        )

        // 3D Plush Feet
        val leftFootLift = (sin(walkPhase * 4f * PI).toFloat().coerceAtLeast(0f)) * h * 0.05f * danceFactor
        val rightFootLift = (-sin(walkPhase * 4f * PI).toFloat().coerceAtLeast(0f)) * h * 0.05f * danceFactor
        val seatedFootSpread = sitFactor * w * 0.085f
        val seatedFootUp = sitFactor * h * 0.035f

        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(furSpecular, furPorcelain, furAmbientShadow),
                center = Offset(w * 0.40f - seatedFootSpread, h * 0.855f - leftFootLift - seatedFootUp),
                radius = w * 0.13f
            ),
            topLeft = Offset(w * 0.33f - seatedFootSpread, h * 0.825f - leftFootLift - seatedFootUp),
            size = Size(w * 0.15f + sitFactor * w * 0.03f, h * 0.105f),
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(furSpecular, furPorcelain, furAmbientShadow),
                center = Offset(w * 0.56f + seatedFootSpread, h * 0.855f - rightFootLift - seatedFootUp),
                radius = w * 0.13f
            ),
            topLeft = Offset(w * 0.51f + seatedFootSpread, h * 0.825f - rightFootLift - seatedFootUp),
            size = Size(w * 0.15f + sitFactor * w * 0.03f, h * 0.105f),
        )

        rotate(degrees = bodySway, pivot = Offset(w * 0.50f, h * 0.72f)) {
            // Frilled Pastel-Pink Pleated Dress (inspired by Tulip Bouquet Hello Kitty)
            val flare = sitFactor * w * 0.05f
            val skirtBottomY = h * (0.855f - sitFactor * 0.035f)
            val dressPath = Path().apply {
                moveTo(w * 0.34f, h * 0.54f)
                quadraticTo(w * 0.50f, h * 0.52f, w * 0.66f, h * 0.54f)
                cubicTo(w * 0.73f + flare, h * 0.68f, w * 0.75f + flare, skirtBottomY - h * 0.02f, w * 0.71f + flare, skirtBottomY)
                quadraticTo(w * 0.50f, skirtBottomY + h * 0.025f, w * 0.29f - flare, skirtBottomY)
                cubicTo(w * 0.25f - flare, skirtBottomY - h * 0.02f, w * 0.27f - flare, h * 0.68f, w * 0.34f, h * 0.54f)
                close()
            }
            drawPath(
                dressPath,
                brush = Brush.radialGradient(
                    colors = listOf(dressHighlight, dressPink, dressShadow),
                    center = Offset(w * 0.46f, h * 0.62f),
                    radius = w * 0.38f
                )
            )
            // White Lace Hem Trim
            drawLine(
                color = furSpecular.copy(alpha = 0.88f),
                start = Offset(w * 0.31f - flare * 0.8f, skirtBottomY - h * 0.008f),
                end = Offset(w * 0.69f + flare * 0.8f, skirtBottomY - h * 0.008f),
                strokeWidth = 2.0.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Puff Sleeves
            drawOval(
                brush = Brush.radialGradient(listOf(dressHighlight, dressPink, dressShadow), Offset(w * 0.34f, h * 0.59f), w * 0.13f),
                topLeft = Offset(w * 0.27f, h * 0.55f),
                size = Size(w * 0.16f, h * 0.12f)
            )
            drawOval(
                brush = Brush.radialGradient(listOf(dressHighlight, dressPink, dressShadow), Offset(w * 0.62f, h * 0.59f), w * 0.13f),
                topLeft = Offset(w * 0.57f, h * 0.55f),
                size = Size(w * 0.16f, h * 0.12f)
            )

            // Lush Pink Tulip Bouquet with Blush Wrap & Satin Bow (from reference image_370271.jpg)
            rotate(degrees = bouquetSway, pivot = Offset(w * 0.50f, h * 0.68f)) {
                // Blush Wrapping Paper Cone
                val wrapCone = Path().apply {
                    moveTo(w * 0.35f, h * 0.58f)
                    quadraticTo(w * 0.50f, h * 0.55f, w * 0.65f, h * 0.58f)
                    lineTo(w * 0.55f, h * 0.76f)
                    lineTo(w * 0.45f, h * 0.76f)
                    close()
                }
                drawPath(
                    wrapCone,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFFDCE8), Color(0xFFF5B2CC)),
                        startY = h * 0.56f,
                        endY = h * 0.76f
                    )
                )

                // Green Tulip Leaves
                val leftLeaf = Path().apply {
                    moveTo(w * 0.41f, h * 0.60f)
                    quadraticTo(w * 0.34f, h * 0.52f, w * 0.39f, h * 0.49f)
                    quadraticTo(w * 0.44f, h * 0.54f, w * 0.41f, h * 0.60f)
                    close()
                }
                drawPath(leftLeaf, color = Color(0xFF7CB862))

                val rightLeaf = Path().apply {
                    moveTo(w * 0.59f, h * 0.60f)
                    quadraticTo(w * 0.66f, h * 0.52f, w * 0.61f, h * 0.49f)
                    quadraticTo(w * 0.56f, h * 0.54f, w * 0.59f, h * 0.60f)
                    close()
                }
                drawPath(rightLeaf, color = Color(0xFF7CB862))

                // 5 3D Pink Tulip Buds + White Baby's Breath Dots
                val tulipSpots = listOf(
                    Offset(w * 0.41f, h * 0.54f),
                    Offset(w * 0.50f, h * 0.52f),
                    Offset(w * 0.59f, h * 0.54f),
                    Offset(w * 0.45f, h * 0.57f),
                    Offset(w * 0.55f, h * 0.57f),
                )
                tulipSpots.forEach { tPos ->
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFC8DF), Color(0xFFF46B9C), Color(0xFFD64578)),
                            center = Offset(tPos.x - 1f, tPos.y - 2f),
                            radius = w * 0.055f
                        ),
                        topLeft = Offset(tPos.x - w * 0.036f, tPos.y - w * 0.048f),
                        size = Size(w * 0.072f, w * 0.088f)
                    )
                }
                // Tiny White Baby's-Breath Blossoms
                val breathDots = listOf(
                    Offset(w * 0.38f, h * 0.57f),
                    Offset(w * 0.47f, h * 0.54f),
                    Offset(w * 0.53f, h * 0.54f),
                    Offset(w * 0.62f, h * 0.57f),
                )
                breathDots.forEach { bPos ->
                    drawCircle(color = Color.White, radius = w * 0.013f, center = bPos)
                }

                // Satin Ribbon Bow tied around Bouquet Waist
                drawHelloKittyBow(
                    center = Offset(w * 0.50f, h * 0.69f),
                    bowWidth = w * 0.22f,
                    ribbonColor = Color(0xFFF66D9B),
                    knotColor = Color(0xFFFF9EC2)
                )
            }

            // 3D Plush Paws hugging the Tulip Bouquet
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(furSpecular, furPorcelain, furAmbientShadow),
                    center = Offset(w * 0.37f, h * 0.63f),
                    radius = w * 0.062f
                ),
                radius = w * 0.048f,
                center = Offset(w * 0.38f, h * 0.64f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(furSpecular, furPorcelain, furAmbientShadow),
                    center = Offset(w * 0.61f, h * 0.63f),
                    radius = w * 0.062f
                ),
                radius = w * 0.048f,
                center = Offset(w * 0.62f, h * 0.64f)
            )
        }

        // 3D Sculpted Plush Head Group
        rotate(degrees = headTilt, pivot = Offset(w * 0.50f, h * 0.34f)) {
            val leftEar = Path().apply {
                moveTo(w * 0.22f, h * 0.29f)
                quadraticTo(w * 0.19f, h * 0.06f, w * 0.38f, h * 0.15f)
                close()
            }
            drawPath(
                leftEar,
                brush = Brush.radialGradient(
                    colors = listOf(furSpecular, furPorcelain, furMid, furAmbientShadow),
                    center = Offset(w * 0.26f, h * 0.15f),
                    radius = w * 0.19f
                )
            )

            val rightEar = Path().apply {
                moveTo(w * 0.78f, h * 0.29f)
                quadraticTo(w * 0.81f, h * 0.06f, w * 0.62f, h * 0.15f)
                close()
            }
            drawPath(
                rightEar,
                brush = Brush.radialGradient(
                    colors = listOf(furSpecular, furPorcelain, furMid, furAmbientShadow),
                    center = Offset(w * 0.71f, h * 0.15f),
                    radius = w * 0.19f
                )
            )

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(furSpecular, furPorcelain, furMid, furAmbientShadow),
                    center = Offset(w * 0.42f, h * 0.24f),
                    radius = w * 0.46f
                ),
                topLeft = Offset(w * 0.17f, h * 0.13f),
                size = Size(w * 0.66f, h * 0.44f),
            )

            // Airbrushed Rosy Cheeks
            val cheekAlpha = 0.62f + beatPulse * 0.15f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(cheekBlush.copy(alpha = cheekAlpha), cheekBlush.copy(alpha = 0f)),
                    center = Offset(w * 0.30f, h * 0.425f),
                    radius = w * 0.078f
                ),
                topLeft = Offset(w * 0.23f, h * 0.385f),
                size = Size(w * 0.14f, h * 0.08f),
            )
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(cheekBlush.copy(alpha = cheekAlpha), cheekBlush.copy(alpha = 0f)),
                    center = Offset(w * 0.70f, h * 0.425f),
                    radius = w * 0.078f
                ),
                topLeft = Offset(w * 0.63f, h * 0.385f),
                size = Size(w * 0.14f, h * 0.08f),
            )

            // Happy Smiling Crescent Eyes (^ ^) when Dancing to Music!
            if (isPlaying && !isBlinking) {
                val leftSmileEye = Path().apply {
                    moveTo(w * 0.315f, h * 0.375f)
                    quadraticTo(w * 0.355f, h * 0.315f, w * 0.395f, h * 0.375f)
                }
                drawPath(
                    path = leftSmileEye,
                    color = eyeChocolate,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
                val rightSmileEye = Path().apply {
                    moveTo(w * 0.605f, h * 0.375f)
                    quadraticTo(w * 0.645f, h * 0.315f, w * 0.685f, h * 0.375f)
                }
                drawPath(
                    path = rightSmileEye,
                    color = eyeChocolate,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
            } else if (isBlinking) {
                drawLine(
                    color = eyeChocolate,
                    start = Offset(w * 0.32f, h * 0.365f),
                    end = Offset(w * 0.39f, h * 0.365f),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = eyeChocolate,
                    start = Offset(w * 0.61f, h * 0.365f),
                    end = Offset(w * 0.68f, h * 0.365f),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            } else {
                drawOval(
                    color = eyeChocolate,
                    topLeft = Offset(w * 0.325f, h * 0.325f),
                    size = Size(w * 0.062f, h * 0.082f),
                )
                drawCircle(color = Color.White, radius = w * 0.013f, center = Offset(w * 0.345f, h * 0.346f))
                drawCircle(color = Color.White.copy(alpha = 0.75f), radius = w * 0.006f, center = Offset(w * 0.364f, h * 0.376f))

                drawOval(
                    color = eyeChocolate,
                    topLeft = Offset(w * 0.613f, h * 0.325f),
                    size = Size(w * 0.062f, h * 0.082f),
                )
                drawCircle(color = Color.White, radius = w * 0.013f, center = Offset(w * 0.633f, h * 0.346f))
                drawCircle(color = Color.White.copy(alpha = 0.75f), radius = w * 0.006f, center = Offset(w * 0.652f, h * 0.376f))
            }

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF29C), noseGold, Color(0xFFD9B02B)),
                    center = Offset(w * 0.485f, h * 0.405f),
                    radius = w * 0.042f
                ),
                topLeft = Offset(w * 0.468f, h * 0.398f),
                size = Size(w * 0.064f, h * 0.042f),
            )

            val whiskerStroke = 1.65.dp.toPx()
            drawLine(whiskerBrown, Offset(w * 0.11f, h * 0.31f), Offset(w * 0.22f, h * 0.335f), whiskerStroke, StrokeCap.Round)
            drawLine(whiskerBrown, Offset(w * 0.09f, h * 0.375f), Offset(w * 0.21f, h * 0.38f), whiskerStroke, StrokeCap.Round)
            drawLine(whiskerBrown, Offset(w * 0.12f, h * 0.44f), Offset(w * 0.22f, h * 0.42f), whiskerStroke, StrokeCap.Round)

            drawLine(whiskerBrown, Offset(w * 0.89f, h * 0.31f), Offset(w * 0.78f, h * 0.335f), whiskerStroke, StrokeCap.Round)
            drawLine(whiskerBrown, Offset(w * 0.91f, h * 0.375f), Offset(w * 0.79f, h * 0.38f), whiskerStroke, StrokeCap.Round)
            drawLine(whiskerBrown, Offset(w * 0.88f, h * 0.44f), Offset(w * 0.78f, h * 0.42f), whiskerStroke, StrokeCap.Round)

            rotate(degrees = 24f + beatPulse * 3.8f, pivot = Offset(w * 0.67f, h * 0.17f)) {
                drawHelloKittyBow(
                    center = Offset(w * 0.67f, h * 0.17f),
                    bowWidth = w * 0.33f,
                    ribbonColor = Color(0xFFF66D9B),
                    knotColor = Color(0xFFFF8FB6),
                )
            }
        }

        // Subtle 3D Beat Music Notes floating beside her bow ONLY while dancing
        if (danceFactor > 0.05f) {
            val noteAlpha = danceFactor * (0.55f + 0.35f * sin(walkPhase * 2f * PI).toFloat().coerceAtLeast(0f))
            val noteLift = (walkPhase * 12f) % 12f
            val noteX = w * 0.86f + sin(walkPhase * 4f * PI).toFloat() * 3f
            val noteY = h * 0.16f - noteLift
            drawCircle(
                color = HelloKittyRibbonRed.copy(alpha = noteAlpha),
                radius = w * 0.024f,
                center = Offset(noteX, noteY)
            )
            drawLine(
                color = HelloKittyRibbonRed.copy(alpha = noteAlpha),
                start = Offset(noteX + w * 0.018f, noteY),
                end = Offset(noteX + w * 0.018f, noteY - h * 0.075f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = HelloKittyRibbonRed.copy(alpha = noteAlpha),
                start = Offset(noteX + w * 0.018f, noteY - h * 0.075f),
                end = Offset(noteX + w * 0.052f, noteY - h * 0.062f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun HelloKittyFloatingParticlesOverlay(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
) {
    // Clean zero-overdraw backdrop
}

@Composable
fun RoamingHelloKittyOverlay(
    isPlaying: Boolean = true,
    bottomClearance: Dp = 180.dp,
    showTopBadge: Boolean = false,
    characterSize: Dp = 76.dp,
    endPadding: Dp = 58.dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var systemAudioActive by remember { mutableStateOf(isPlaying) }
    var tapBurstCounter by remember { mutableIntStateOf(0) }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                systemAudioActive = audioManager?.isMusicActive == true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(context, isPlaying) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        while (true) {
            val active = audioManager?.isMusicActive == true
            if (systemAudioActive != active) {
                systemAudioActive = active
            }
            delay(if (active) 350L else 600L)
        }
    }

    val actuallyPlaying = isPlaying

    // Primary beat & ambient charm clock (continuous smooth 60fps phase)
    val infiniteTransition = rememberInfiniteTransition(label = "ribbon_cat_universe")
    val ambientPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambient_charm_phase",
    )
    val harmonicPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (actuallyPlaying) 1960 else 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "kitty_beat_phase",
    )

    // Interactive tap bounce + expanding sparkle/heart burst
    val tapBurstProgress by animateFloatAsState(
        targetValue = if (tapBurstCounter > 0) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 240f),
        label = "kitty_tap_burst"
    )
    var burstActive by remember { mutableStateOf(false) }
    LaunchedEffect(tapBurstCounter) {
        if (tapBurstCounter > 0) {
            burstActive = true
            delay(850L)
            burstActive = false
        }
    }
    val burstAlpha by animateFloatAsState(
        targetValue = if (burstActive) 1f else 0f,
        animationSpec = tween(durationMillis = if (burstActive) 180 else 420),
        label = "kitty_burst_alpha"
    )

    var isBlinking by remember { mutableStateOf(false) }
    var isForeground by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val fgObserver = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START) isForeground = true
            else if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) isForeground = false
        }
        lifecycleOwner.lifecycle.addObserver(fgObserver)
        onDispose { lifecycleOwner.lifecycle.removeObserver(fgObserver) }
    }
    LaunchedEffect(isForeground) {
        if (!isForeground) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(4200L)
            isBlinking = true
            delay(150L)
            isBlinking = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Ambient Floating Cozy Charms Canvas (3D Satin Mini-Bows, Pink Star Button, Strawberry, Blush Swirls & Aura Hearts)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            val w = size.width
            val h = size.height
            val phaseRad = ambientPhase * 2f * PI.toFloat()
            val beatBoost = if (actuallyPlaying) 1f else 0.45f
            val baseAlpha = if (actuallyPlaying) 0.72f else 0.42f

            // Floating 3D Satin Mini-Bow (upper-left cozy accent)
            val bow1X = w * 0.11f + sin(phaseRad) * 8.dp.toPx()
            val bow1Y = h * 0.21f + cos(phaseRad * 1.2f) * 10.dp.toPx()
            rotate(degrees = -14f + sin(phaseRad) * 9f, pivot = Offset(bow1X, bow1Y)) {
                drawHelloKittyBow(
                    center = Offset(bow1X, bow1Y),
                    bowWidth = 24.dp.toPx(),
                    ribbonColor = Color(0xFFF66D9B).copy(alpha = baseAlpha),
                    knotColor = Color(0xFFFFA8CA).copy(alpha = baseAlpha),
                    includeAuraAndTails = true
                )
            }

            // 3D Pink 4-Hole Star Button (right mid-upper margin)
            val starX = w * 0.89f + cos(phaseRad * 1.1f) * 7.dp.toPx()
            val starY = h * 0.28f + sin(phaseRad) * 11.dp.toPx()
            rotate(degrees = 12f + cos(phaseRad) * 14f, pivot = Offset(starX, starY)) {
                drawCozyStarButton(
                    center = Offset(starX, starY),
                    outerRadius = 11.dp.toPx(),
                    alpha = baseAlpha * 0.92f
                )
            }

            // Glossy Strawberry Charm (left lower-mid margin above mini-player)
            val berryX = w * 0.085f + sin(phaseRad * 0.9f + 1.1f) * 6.dp.toPx()
            val berryY = h * 0.56f + cos(phaseRad) * 9.dp.toPx()
            rotate(degrees = -10f + sin(phaseRad) * 8f, pivot = Offset(berryX, berryY)) {
                drawCozyStrawberry(
                    center = Offset(berryX, berryY),
                    sizePx = 18.dp.toPx(),
                    alpha = baseAlpha * 0.90f
                )
            }

            // Blush Swirl Spirals (floating delicately near corners)
            drawBlushSpiral(
                center = Offset(w * 0.87f + sin(phaseRad) * 5.dp.toPx(), h * 0.45f + cos(phaseRad) * 7.dp.toPx()),
                radius = 9.dp.toPx(),
                alpha = baseAlpha * 0.65f
            )
            drawBlushSpiral(
                center = Offset(w * 0.14f + cos(phaseRad) * 5.dp.toPx(), h * 0.39f + sin(phaseRad) * 7.dp.toPx()),
                radius = 7.5.dp.toPx(),
                alpha = baseAlpha * 0.55f
            )

            // Concentric Glowing Aura Hearts (drifting upwards softly)
            val heart1Lift = ((ambientPhase + 0.15f) % 1f) * 44.dp.toPx()
            drawAuraHeart(
                center = Offset(w * 0.83f + sin(phaseRad * 1.5f) * 6.dp.toPx(), h * 0.62f - heart1Lift),
                heartSize = 11.dp.toPx() * (0.92f + 0.12f * beatBoost),
                alpha = baseAlpha * (1f - ((ambientPhase + 0.15f) % 1f)) * 0.95f
            )
            val heart2Lift = ((ambientPhase + 0.62f) % 1f) * 48.dp.toPx()
            drawAuraHeart(
                center = Offset(w * 0.22f + cos(phaseRad * 1.3f) * 7.dp.toPx(), h * 0.29f - heart2Lift),
                heartSize = 9.5.dp.toPx() * (0.92f + 0.12f * beatBoost),
                alpha = baseAlpha * (1f - ((ambientPhase + 0.62f) % 1f)) * 0.85f
            )

            // Twinkling 4-point sparkles scattered across canvas
            val sparkleAlpha = (0.45f + 0.45f * abs(sin(phaseRad * 2f))) * baseAlpha
            drawFourPointSparkle(
                center = Offset(w * 0.26f, h * 0.17f + sin(phaseRad) * 4.dp.toPx()),
                radius = 6.dp.toPx(),
                color = Color(0xFFFF85B5).copy(alpha = sparkleAlpha)
            )
            drawFourPointSparkle(
                center = Offset(w * 0.76f, h * 0.22f + cos(phaseRad) * 4.dp.toPx()),
                radius = 5.dp.toPx(),
                color = Color(0xFFFF85B5).copy(alpha = sparkleAlpha * 0.85f)
            )

            // Interactive Tap Sparkle & Heart Burst around Ribbon Cat
            if (burstAlpha > 0.01f) {
                val kittyCenter = Offset(w - endPadding.toPx() - characterSize.toPx() * 0.5f, h - bottomClearance.toPx() - characterSize.toPx() * 0.55f)
                val spread = (1f - burstAlpha * 0.35f) * 46.dp.toPx()
                for (i in 0 until 6) {
                    val bx = kittyCenter.x + RibbonCatGeometryCache.burstCos[i] * spread
                    val by = kittyCenter.y + RibbonCatGeometryCache.burstSin[i] * spread
                    if (i % 2 == 0) {
                        drawAuraHeart(center = Offset(bx, by), heartSize = 8.dp.toPx(), alpha = burstAlpha * 0.9f)
                    } else {
                        drawFourPointSparkle(center = Offset(bx, by), radius = 6.5.dp.toPx(), color = Color(0xFFF25287).copy(alpha = burstAlpha))
                    }
                }
            }
        }

        // 2. Top Status Badge (tucked cleanly inside status bar safe inset)
        if (showTopBadge) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF4F9).copy(alpha = 0.92f))
                    .border(0.85.dp, HelloKittyPinkPrimary.copy(alpha = 0.42f), CircleShape)
                    .padding(horizontal = 13.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HelloKittyBowEmblem(size = 20.dp)
                Text(
                    text = if (actuallyPlaying) "Ribbon Cat Mode • Designed by Avnisha" else "Cozy Seated • by Avnisha",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HelloKittyRibbonRed,
                )
            }
        }

        // 3. Interactive Perched Ribbon Cat Character
        val tapHopY = if (burstActive) -6f else 0f
        val animatedTapHop by animateFloatAsState(
            targetValue = tapHopY,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = 360f),
            label = "kitty_tap_hop"
        )
        val tapInteraction = remember { MutableInteractionSource() }
        FullHelloKittyCharacter(
            walkPhase = harmonicPhase,
            isBlinking = isBlinking,
            facingRight = true,
            isPlaying = actuallyPlaying,
            characterSize = characterSize,
        endPadding = endPadding,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = endPadding, bottom = bottomClearance)
                .graphicsLayer { translationY = animatedTapHop.dp.toPx() }
                .clickable(
                    interactionSource = tapInteraction,
                    indication = null,
                    onClick = { tapBurstCounter += 1 }
                ),
        )
    }
}
@Composable
fun HelloKittyCutePlayerOverlay(
    isPlaying: Boolean,
    bottomClearance: Dp = 196.dp,
    showTopBadge: Boolean = false,
    characterSize: Dp = 78.dp,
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
    badgeSize: Dp = 46.dp,
) {
    Canvas(modifier = modifier.size(badgeSize)) {
        val w = size.width
        val h = size.height
        val furSpecular = Color(0xFFFFFFFF)
        val furPorcelain = Color(0xFFFEF9FC)
        val furMid = Color(0xFFF5EBF3)
        val furShadow = Color(0xFFDCC9DF)
        val eyeBrown = Color(0xFF3A2722)
        val whiskerBrown = Color(0xFF755752)
        val cheekPink = Color(0xFFFF96C0)
        val noseYellow = Color(0xFFF6D254)

        val leftEar = Path().apply {
            moveTo(w * 0.18f, h * 0.38f)
            quadraticTo(w * 0.15f, h * 0.08f, w * 0.37f, h * 0.20f)
            close()
        }
        drawPath(leftEar, Brush.radialGradient(listOf(furSpecular, furPorcelain, furMid, furShadow), Offset(w * 0.24f, h * 0.20f), w * 0.22f))

        val rightEar = Path().apply {
            moveTo(w * 0.82f, h * 0.38f)
            quadraticTo(w * 0.85f, h * 0.08f, w * 0.63f, h * 0.20f)
            close()
        }
        drawPath(rightEar, Brush.radialGradient(listOf(furSpecular, furPorcelain, furMid, furShadow), Offset(w * 0.76f, h * 0.20f), w * 0.22f))

        drawOval(
            brush = Brush.radialGradient(listOf(furSpecular, furPorcelain, furMid, furShadow), Offset(w * 0.44f, h * 0.34f), w * 0.50f),
            topLeft = Offset(w * 0.12f, h * 0.18f),
            size = Size(w * 0.76f, h * 0.54f),
        )

        drawOval(
            brush = Brush.radialGradient(listOf(cheekPink.copy(alpha = 0.65f), cheekPink.copy(alpha = 0f)), Offset(w * 0.27f, h * 0.54f), w * 0.09f),
            topLeft = Offset(w * 0.19f, h * 0.49f),
            size = Size(w * 0.16f, h * 0.10f),
        )
        drawOval(
            brush = Brush.radialGradient(listOf(cheekPink.copy(alpha = 0.65f), cheekPink.copy(alpha = 0f)), Offset(w * 0.73f, h * 0.54f), w * 0.09f),
            topLeft = Offset(w * 0.65f, h * 0.49f),
            size = Size(w * 0.16f, h * 0.10f),
        )

        drawOval(color = eyeBrown, topLeft = Offset(w * 0.30f, h * 0.42f), size = Size(w * 0.072f, h * 0.095f))
        drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(w * 0.324f, h * 0.448f))
        drawOval(color = eyeBrown, topLeft = Offset(w * 0.628f, h * 0.42f), size = Size(w * 0.072f, h * 0.095f))
        drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(w * 0.652f, h * 0.448f))

        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF29C), noseYellow), Offset(w * 0.49f, h * 0.52f), w * 0.05f),
            topLeft = Offset(w * 0.462f, h * 0.51f),
            size = Size(w * 0.076f, h * 0.050f),
        )

        val ws = 1.6.dp.toPx()
        drawLine(whiskerBrown, Offset(w * 0.06f, h * 0.40f), Offset(w * 0.18f, h * 0.43f), ws, StrokeCap.Round)
        drawLine(whiskerBrown, Offset(w * 0.04f, h * 0.48f), Offset(w * 0.17f, h * 0.49f), ws, StrokeCap.Round)
        drawLine(whiskerBrown, Offset(w * 0.94f, h * 0.40f), Offset(w * 0.82f, h * 0.43f), ws, StrokeCap.Round)
        drawLine(whiskerBrown, Offset(w * 0.96f, h * 0.48f), Offset(w * 0.83f, h * 0.49f), ws, StrokeCap.Round)

        rotate(degrees = 24f, pivot = Offset(w * 0.70f, h * 0.22f)) {
            drawHelloKittyBow(
                center = Offset(w * 0.70f, h * 0.22f),
                bowWidth = w * 0.38f,
                ribbonColor = Color(0xFFF66D9B),
                knotColor = Color(0xFFFF8FB6),
            )
        }

        drawCircle(
            brush = Brush.radialGradient(listOf(furSpecular, furPorcelain, furShadow), Offset(w * 0.35f, h * 0.76f), w * 0.09f),
            radius = w * 0.075f,
            center = Offset(w * 0.36f, h * 0.78f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(furSpecular, furPorcelain, furShadow), Offset(w * 0.63f, h * 0.76f), w * 0.09f),
            radius = w * 0.075f,
            center = Offset(w * 0.64f, h * 0.78f)
        )
    }
}