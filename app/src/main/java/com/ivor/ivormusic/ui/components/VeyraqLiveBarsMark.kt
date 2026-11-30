package com.ivor.ivormusic.ui.components

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.sin

private val BaseBarRatios = floatArrayOf(0.48f, 0.84f, 0.64f)
private val BarWaveOffsets = floatArrayOf(0f, 1.15f, 2.3f)
private val BarBodyColors = listOf(
    Color(0xFF2B2F3A),
    Color(0xFF101218),
    Color(0xFF07080C)
)

@Composable
fun VeyraqLiveBarsMark(
    isPlaying: Boolean,
    backFlowTrigger: Int = 0,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    coralAccent: Color = Color(0xFFFF5436),
    cobaltAccent: Color = Color(0xFF25529B),
) {
    val playFactor by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "veyraq_play_factor"
    )

    val surgeAnim = remember { Animatable(0f) }
    LaunchedEffect(backFlowTrigger) {
        if (backFlowTrigger > 0) {
            surgeAnim.snapTo(0.24f)
            surgeAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val phase: Float = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "veyraq_live_bars")
        val animatedPhase by transition.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "veyraq_beat_phase"
        )
        animatedPhase
    } else {
        0f
    }

    val rimColors = remember(coralAccent, cobaltAccent) {
        arrayOf(
            coralAccent.copy(alpha = 0.78f),
            Color.White.copy(alpha = 0.85f),
            cobaltAccent.copy(alpha = 0.85f)
        )
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val barWidth = w * 0.20f
        val gap = w * 0.11f
        val totalWidth = (barWidth * 3f) + (gap * 2f)
        val startX = (w - totalWidth) / 2f
        val strokeWidth = (w * 0.032f).coerceAtLeast(1.1f)
        val activeSurge = surgeAnim.value * (if (isPlaying) 1f else 0.45f)

        val bodyBrush = Brush.verticalGradient(
            colors = BarBodyColors,
            startY = 0f,
            endY = h
        )

        for (i in 0..2) {
            val wave = ((sin((phase + BarWaveOffsets[i]).toDouble()) + 1.0) * 0.5).toFloat()
            val dynamicDelta = (wave - 0.5f) * 0.36f * playFactor
            val surgeDelta = activeSurge * (if (i == 1) 0.20f else 0.12f)
            val heightRatio = (BaseBarRatios[i] + dynamicDelta + surgeDelta).coerceIn(0.28f, 0.96f)

            val barHeight = h * heightRatio
            val x = startX + i * (barWidth + gap)
            val y = ((h - barHeight) / 2f) + (surgeDelta * h * (if (i % 2 == 0) -0.14f else 0.14f))
            val radius = CornerRadius(barWidth * 0.5f, barWidth * 0.5f)

            drawRoundRect(
                brush = bodyBrush,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = radius
            )

            drawRoundRect(
                color = rimColors[i],
                topLeft = Offset(x + 0.6f, y + 0.6f),
                size = Size((barWidth - 1.2f).coerceAtLeast(1f), (barHeight - 1.2f).coerceAtLeast(1f)),
                cornerRadius = radius,
                style = Stroke(width = strokeWidth)
            )
        }
    }
}
