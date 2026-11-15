package com.ivor.ivormusic.ui.theme

import android.graphics.RenderEffect
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    cornerRadius: Dp? = null,
    tokens: GlassTokens? = null,
    qualityOverride: GlassQuality? = null,
    touchOffset: Offset = Offset.Zero,
    enableTextScrim: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val activeTokens = tokens ?: LocalGlassTokens.current ?: MaterialTheme.colorScheme.toGlassTokens()
    val quality = qualityOverride ?: LocalGlassQuality.current
    val resolvedRadius = cornerRadius ?: activeTokens.outerRadius
    val resolvedShape = shape ?: RoundedCornerShape(resolvedRadius)
    val radiusPx = with(LocalDensity.current) { resolvedRadius.toPx() }
    val rimBrush = remember(activeTokens) {
        Brush.linearGradient(
            listOf(activeTokens.rimHighlight, activeTokens.innerGlow, activeTokens.rimShadow)
        )
    }
    val shader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) createLiquidGlassShader() else null
    }

    val tierModifier = when {
        quality == GlassQuality.FULL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null -> {
            Modifier.graphicsLayer {
                shader.setFloatUniform("resolution", size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))
                shader.setFloatUniform("touchPoint", touchOffset.x, touchOffset.y)
                shader.setFloatUniform("cornerRadius", radiusPx)
                shader.setFloatUniform("refractionStrength", 14f)
                shader.setFloatUniform("tintColor", activeTokens.tintColor.red, activeTokens.tintColor.green, activeTokens.tintColor.blue, activeTokens.tintColor.alpha)
                shader.setFloatUniform("rimColor", activeTokens.rimHighlight.red, activeTokens.rimHighlight.green, activeTokens.rimHighlight.blue, activeTokens.rimHighlight.alpha)
                renderEffect = RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
            }
        }
        quality != GlassQuality.OFF && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            Modifier
                .blur(activeTokens.blurRadius)
                .background(activeTokens.tintColor, resolvedShape)
                .border(BorderStroke(1.dp, rimBrush), resolvedShape)
        }
        else -> {
            Modifier
                .background(activeTokens.tintColor.copy(alpha = 0.85f), resolvedShape)
                .border(BorderStroke(1.dp, rimBrush), resolvedShape)
        }
    }

    Box(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = resolvedShape, clip = false)
            .clip(resolvedShape)
    ) {
        Box(modifier = Modifier.matchParentSize().then(tierModifier))
        if (enableTextScrim) {
            Box(modifier = Modifier.matchParentSize().background(activeTokens.scrimColor))
        }
        content()
    }
}