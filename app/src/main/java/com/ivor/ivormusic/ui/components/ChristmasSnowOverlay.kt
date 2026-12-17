package com.ivor.ivormusic.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * High-performance 60/120fps festive crystalline snowfall overlay.
 */
@Composable
fun ChristmasSnowOverlay(
    visible: Boolean,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    flakeCount: Int = 46
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)),
        exit = fadeOut(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)),
        modifier = modifier.fillMaxSize()
    ) {
        val pool = remember(flakeCount) { SnowParticlePool(flakeCount) }
        var frameTickNanos by remember { mutableLongStateOf(0L) }

        LaunchedEffect(pool) {
            var lastNanos = withFrameNanos { it }
            while (true) {
                val nowNanos = withFrameNanos { it }
                val rawDt = (nowNanos - lastNanos) * 1e-9f
                lastNanos = nowNanos
                val dt = rawDt.coerceIn(0.001f, 0.05f)
                pool.step(dt)
                frameTickNanos = nowNanos
            }
        }

        val coreColor = Color.White
        val rimColor = if (isDarkTheme) Color(0xFFB3E5FC) else Color(0xFF7CB9E8)

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 0.96f }
        ) {
            @Suppress("UNUSED_VARIABLE")
            val tick = frameTickNanos

            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            for (i in 0 until pool.count) {
                val cx = pool.x[i] * w
                val cy = pool.y[i] * h
                val radius = pool.radiusPx[i]
                val alpha = pool.alpha[i]
                val layer = pool.layer[i]
                val rot = pool.rotation[i]

                when (layer) {
                    2 -> {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = alpha * 0.45f),
                                    rimColor.copy(alpha = alpha * 0.18f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = radius * 2.2f
                            ),
                            radius = radius * 2.2f,
                            center = Offset(cx, cy)
                        )
                        if (!isDarkTheme) {
                            drawSnowflakeCrystal(
                                center = Offset(cx, cy + 0.9f),
                                radius = radius * 1.06f,
                                rotationRad = rot,
                                color = rimColor.copy(alpha = alpha * 0.62f),
                                strokeWidth = 2.6f,
                                withBranches = true
                            )
                        }
                        drawSnowflakeCrystal(
                            center = Offset(cx, cy),
                            radius = radius,
                            rotationRad = rot,
                            color = coreColor.copy(alpha = alpha),
                            strokeWidth = 2.0f,
                            withBranches = true
                        )
                    }
                    1 -> {
                        if (!isDarkTheme) {
                            drawSnowflakeCrystal(
                                center = Offset(cx, cy + 0.7f),
                                radius = radius * 1.06f,
                                rotationRad = rot,
                                color = rimColor.copy(alpha = alpha * 0.55f),
                                strokeWidth = 2.1f,
                                withBranches = false
                            )
                        }
                        drawSnowflakeCrystal(
                            center = Offset(cx, cy),
                            radius = radius,
                            rotationRad = rot,
                            color = coreColor.copy(alpha = alpha * 0.94f),
                            strokeWidth = 1.6f,
                            withBranches = false
                        )
                    }
                    else -> {
                        if (!isDarkTheme) {
                            drawCircle(
                                color = rimColor.copy(alpha = alpha * 0.50f),
                                radius = radius * 1.3f,
                                center = Offset(cx, cy)
                            )
                        }
                        drawCircle(
                            color = coreColor.copy(alpha = alpha * 0.88f),
                            radius = radius,
                            center = Offset(cx, cy)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Realistic 3D puffy winter snow accumulation cap + hanging snow drips + falling crystals
 * tailored directly for the Mini Player pill.
 */
@Composable
fun MiniPlayerSnowOverlay(
    visible: Boolean,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)),
        exit = fadeOut(animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)),
        modifier = modifier
    ) {
        val pool = remember { SnowParticlePool(18) }
        var frameTickNanos by remember { mutableLongStateOf(0L) }

        LaunchedEffect(pool) {
            var lastNanos = withFrameNanos { it }
            while (true) {
                val nowNanos = withFrameNanos { it }
                val rawDt = (nowNanos - lastNanos) * 1e-9f
                lastNanos = nowNanos
                val dt = rawDt.coerceIn(0.001f, 0.05f)
                pool.step(dt * 0.85f)
                frameTickNanos = nowNanos
            }
        }

        val icyShadowColor = if (isDarkTheme) Color(0xFF81D4FA).copy(alpha = 0.42f) else Color(0xFF64B5F6).copy(alpha = 0.48f)
        val snowBodyColor = Color.White.copy(alpha = if (isDarkTheme) 0.94f else 0.98f)
        val rimColor = if (isDarkTheme) Color(0xFFB3E5FC) else Color(0xFF64B5F6)

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 1f }
        ) {
            @Suppress("UNUSED_VARIABLE")
            val tick = frameTickNanos

            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // 1. Puffy 3D Snow Mound Cap contoured inside the Mini Player's top rim (clip-safe)
            val startX = w * 0.085f
            val endX = w * 0.915f
            val snowMoundPath = Path().apply {
                moveTo(startX, 3.5f)
                // Smooth top edge following the pill's upper border
                lineTo(endX, 3.5f)
                // Scalloped, puffy snow-drift bottom edge hanging onto the Mini Player
                cubicTo(w * 0.86f, 12f, w * 0.79f, 7.5f, w * 0.72f, 13.5f)
                cubicTo(w * 0.64f, 16.5f, w * 0.56f, 8.5f, w * 0.48f, 12.5f)
                cubicTo(w * 0.39f, 16.5f, w * 0.30f, 8.5f, w * 0.21f, 13.5f)
                cubicTo(w * 0.14f, 15f, w * 0.10f, 9f, startX, 3.5f)
                close()
            }

            // Icy underside shadow for 3D snow thickness
            drawPath(
                path = snowMoundPath,
                color = icyShadowColor,
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
            // Pure white fluffy snow body
            drawPath(
                path = snowMoundPath,
                color = snowBodyColor
            )

            // 2. Delicate icicle / snow drips hanging from the snow cap
            val drips = floatArrayOf(0.22f, 0.39f, 0.64f, 0.83f)
            val dripLengths = floatArrayOf(15f, 19f, 17f, 14f)
            for (d in drips.indices) {
                val dx = w * drips[d]
                val dyEnd = dripLengths[d]
                drawLine(
                    color = icyShadowColor,
                    start = Offset(dx, 9f),
                    end = Offset(dx, dyEnd + 1.5f),
                    strokeWidth = 4.2f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = snowBodyColor,
                    start = Offset(dx, 8f),
                    end = Offset(dx, dyEnd),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )
            }

            // 3. Falling crystalline snowflakes drifting across the Mini Player
            for (i in 0 until pool.count) {
                val cx = pool.x[i] * w
                val cy = pool.y[i] * h
                val r = (pool.radiusPx[i] * 0.82f).coerceIn(2.4f, 7.2f)
                val a = pool.alpha[i]
                val rot = pool.rotation[i]

                if (!isDarkTheme) {
                    drawSnowflakeCrystal(
                        center = Offset(cx, cy + 0.6f),
                        radius = r * 1.08f,
                        rotationRad = rot,
                        color = rimColor.copy(alpha = a * 0.6f),
                        strokeWidth = 2.0f,
                        withBranches = false
                    )
                }
                drawSnowflakeCrystal(
                    center = Offset(cx, cy),
                    radius = r,
                    rotationRad = rot,
                    color = Color.White.copy(alpha = a),
                    strokeWidth = 1.5f,
                    withBranches = false
                )
            }
        }
    }
}

private fun DrawScope.drawSnowflakeCrystal(
    center: Offset,
    radius: Float,
    rotationRad: Float,
    color: Color,
    strokeWidth: Float,
    withBranches: Boolean
) {
    val stepAngle = (PI / 3.0).toFloat()
    for (arm in 0 until 6) {
        val angle = rotationRad + arm * stepAngle
        val cosA = cos(angle)
        val sinA = sin(angle)
        val tipX = center.x + cosA * radius
        val tipY = center.y + sinA * radius

        drawLine(
            color = color,
            start = center,
            end = Offset(tipX, tipY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        if (withBranches && radius >= 5.2f) {
            val branchOriginDist = radius * 0.56f
            val branchLen = radius * 0.36f
            val bx = center.x + cosA * branchOriginDist
            val by = center.y + sinA * branchOriginDist

            val leftAngle = angle - 0.58f
            val rightAngle = angle + 0.58f
            drawLine(
                color = color,
                start = Offset(bx, by),
                end = Offset(bx + cos(leftAngle) * branchLen, by + sin(leftAngle) * branchLen),
                strokeWidth = strokeWidth * 0.84f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(bx, by),
                end = Offset(bx + cos(rightAngle) * branchLen, by + sin(rightAngle) * branchLen),
                strokeWidth = strokeWidth * 0.84f,
                cap = StrokeCap.Round
            )
        }
    }
}

private class SnowParticlePool(val count: Int) {
    val x = FloatArray(count)
    val y = FloatArray(count)
    val speedY = FloatArray(count)
    val driftAmp = FloatArray(count)
    val driftFreq = FloatArray(count)
    val phase = FloatArray(count)
    val radiusPx = FloatArray(count)
    val alpha = FloatArray(count)
    val layer = IntArray(count)
    val rotation = FloatArray(count)
    val rotSpeed = FloatArray(count)
    private var elapsed = 0f

    init {
        val rng = Random(20261225)
        for (i in 0 until count) {
            val depth = when {
                i % 3 == 0 -> 2 // Foreground crystalline snowflakes (~33%)
                i % 2 == 0 -> 1 // Mid star crystals (~33%)
                else -> 0       // Distant snow specks (~33%)
            }
            layer[i] = depth
            x[i] = rng.nextFloat()
            y[i] = rng.nextFloat()
            phase[i] = rng.nextFloat() * (2f * PI.toFloat())
            rotation[i] = rng.nextFloat() * (2f * PI.toFloat())
            rotSpeed[i] = (if (rng.nextBoolean()) 1f else -1f) * (0.35f + rng.nextFloat() * 0.65f)

            when (depth) {
                2 -> {
                    speedY[i] = 0.078f + rng.nextFloat() * 0.042f
                    driftAmp[i] = 0.018f + rng.nextFloat() * 0.014f
                    driftFreq[i] = 0.72f + rng.nextFloat() * 0.42f
                    radiusPx[i] = 8.4f + rng.nextFloat() * 3.8f
                    alpha[i] = 0.80f + rng.nextFloat() * 0.18f
                }
                1 -> {
                    speedY[i] = 0.050f + rng.nextFloat() * 0.030f
                    driftAmp[i] = 0.012f + rng.nextFloat() * 0.010f
                    driftFreq[i] = 0.92f + rng.nextFloat() * 0.50f
                    radiusPx[i] = 5.2f + rng.nextFloat() * 2.2f
                    alpha[i] = 0.68f + rng.nextFloat() * 0.24f
                }
                else -> {
                    speedY[i] = 0.028f + rng.nextFloat() * 0.018f
                    driftAmp[i] = 0.007f + rng.nextFloat() * 0.006f
                    driftFreq[i] = 1.15f + rng.nextFloat() * 0.60f
                    radiusPx[i] = 2.4f + rng.nextFloat() * 1.2f
                    alpha[i] = 0.50f + rng.nextFloat() * 0.25f
                }
            }
        }
    }

    fun step(dt: Float) {
        elapsed += dt
        val wind = sin(elapsed * 0.35f) * 0.006f
        for (i in 0 until count) {
            var ny = y[i] + speedY[i] * dt
            var nx = x[i] + (sin(elapsed * driftFreq[i] + phase[i]) * driftAmp[i] + wind) * dt
            rotation[i] += rotSpeed[i] * dt

            if (ny > 1.03f) {
                ny = -0.03f
                nx = ((nx + 0.37f) % 1f + 1f) % 1f
            }
            if (nx > 1.03f) nx -= 1.06f
            if (nx < -0.03f) nx += 1.06f

            y[i] = ny
            x[i] = nx
        }
    }
}