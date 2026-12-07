package com.ivor.ivormusic.ui.theme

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
) {
    val halfW = bowWidth / 2f
    val loopH = bowWidth * 0.40f
    val silkHighlight = Color(0xFFFFD0E3)
    val deepVelvet = Color(0xFFC93B6E)

    drawOval(
        color = Color(0xFF6B2242).copy(alpha = 0.22f),
        topLeft = Offset(center.x - halfW * 0.92f, center.y - loopH * 0.55f + 2.dp.toPx()),
        size = Size(halfW * 1.84f, loopH * 1.25f)
    )

    val leftLoop = Path().apply {
        moveTo(center.x - halfW * 0.10f, center.y)
        cubicTo(
            center.x - halfW * 0.58f, center.y - loopH * 1.52f,
            center.x - halfW * 1.20f, center.y - loopH * 0.94f,
            center.x - halfW * 0.95f, center.y,
        )
        cubicTo(
            center.x - halfW * 1.20f, center.y + loopH * 0.94f,
            center.x - halfW * 0.58f, center.y + loopH * 1.52f,
            center.x - halfW * 0.10f, center.y,
        )
        close()
    }
    drawPath(
        path = leftLoop,
        brush = Brush.radialGradient(
            colors = listOf(silkHighlight, ribbonColor, deepVelvet),
            center = Offset(center.x - halfW * 0.56f, center.y - loopH * 0.38f),
            radius = halfW * 0.98f
        )
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(deepVelvet.copy(alpha = 0.48f), Color.Transparent),
            center = Offset(center.x - halfW * 0.48f, center.y),
            radius = halfW * 0.24f
        ),
        topLeft = Offset(center.x - halfW * 0.66f, center.y - loopH * 0.22f),
        size = Size(halfW * 0.34f, loopH * 0.44f)
    )

    val rightLoop = Path().apply {
        moveTo(center.x + halfW * 0.10f, center.y)
        cubicTo(
            center.x + halfW * 0.58f, center.y - loopH * 1.52f,
            center.x + halfW * 1.20f, center.y - loopH * 0.94f,
            center.x + halfW * 0.95f, center.y,
        )
        cubicTo(
            center.x + halfW * 1.20f, center.y + loopH * 0.94f,
            center.x + halfW * 0.58f, center.y + loopH * 1.52f,
            center.x + halfW * 0.10f, center.y,
        )
        close()
    }
    drawPath(
        path = rightLoop,
        brush = Brush.radialGradient(
            colors = listOf(silkHighlight, ribbonColor, deepVelvet),
            center = Offset(center.x + halfW * 0.46f, center.y - loopH * 0.38f),
            radius = halfW * 0.98f
        )
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(deepVelvet.copy(alpha = 0.48f), Color.Transparent),
            center = Offset(center.x + halfW * 0.48f, center.y),
            radius = halfW * 0.24f
        ),
        topLeft = Offset(center.x + halfW * 0.32f, center.y - loopH * 0.22f),
        size = Size(halfW * 0.34f, loopH * 0.44f)
    )

    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(silkHighlight, knotColor, deepVelvet),
            center = Offset(center.x - bowWidth * 0.05f, center.y - bowWidth * 0.06f),
            radius = bowWidth * 0.24f
        ),
        topLeft = Offset(center.x - bowWidth * 0.17f, center.y - bowWidth * 0.15f),
        size = Size(bowWidth * 0.34f, bowWidth * 0.30f),
        cornerRadius = CornerRadius(bowWidth * 0.13f, bowWidth * 0.13f),
    )
}

/**
 * Soft editorial background aesthetic inspired by Sanrio collage art:
 * - Oversized subtle Hello Kitty watermark silhouette on right edge
 * - Soft watercolor hibiscus blossoms in top-left corner
 * - Flowing silk satin ribbon curve
 * Zero text interference, 100% Offscreen hardware cached.
 */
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
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var systemAudioActive by remember { mutableStateOf(isPlaying) }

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

    val harmonicPhase = if (actuallyPlaying) {
        val transition = rememberInfiniteTransition(label = "apple_kitty_beat")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1960, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "kitty_beat_phase",
        )
        phase
    } else {
        0f
    }

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4200L)
            isBlinking = true
            delay(150L)
            isBlinking = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (showTopBadge) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF4F9).copy(alpha = 0.90f))
                    .border(0.75.dp, HelloKittyPinkPrimary.copy(alpha = 0.38f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HelloKittyBowEmblem(size = 18.dp)
                Text(
                    text = if (actuallyPlaying) "Kitty Mode • Designed by Avnisha" else "Cozy Seated • by Avnisha",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HelloKittyRibbonRed,
                )
            }
        }

        FullHelloKittyCharacter(
            walkPhase = harmonicPhase,
            isBlinking = isBlinking,
            facingRight = true,
            isPlaying = actuallyPlaying,
            characterSize = characterSize,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = bottomClearance),
        )
    }
}

@Composable
fun HelloKittyCutePlayerOverlay(
    isPlaying: Boolean,
    bottomClearance: Dp = 196.dp,
    showTopBadge: Boolean = false,
    characterSize: Dp = 78.dp,
    modifier: Modifier = Modifier,
) {
    RoamingHelloKittyOverlay(
        isPlaying = isPlaying,
        bottomClearance = bottomClearance,
        showTopBadge = showTopBadge,
        characterSize = characterSize,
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