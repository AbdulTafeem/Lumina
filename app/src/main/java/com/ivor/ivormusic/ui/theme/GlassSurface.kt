package com.ivor.ivormusic.ui.theme

import android.graphics.RenderEffect
import android.graphics.Shader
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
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
    val density = LocalDensity.current
    val radiusPx = with(density) { resolvedRadius.toPx() }
    val blurPx = with(density) { activeTokens.blurRadius.toPx().coerceAtLeast(1f) }

    // 3D iOS Glass diagonal specular bezel (top-left bright highlight -> inner caustic -> bottom-right edge)
    val specularBezelBrush = remember(activeTokens) {
        Brush.linearGradient(
            0.0f to activeTokens.rimHighlight,
            0.35f to activeTokens.rimHighlight.copy(alpha = activeTokens.rimHighlight.alpha * 0.45f),
            0.70f to activeTokens.innerGlow,
            1.0f to activeTokens.rimShadow
        )
    }

    // Internal liquid crystal surface sheen (top light reflection + bottom caustic bounce)
    val surfaceSheenBrush = remember(activeTokens) {
        Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = 0.14f),
            0.38f to activeTokens.tintColor,
            0.82f to activeTokens.tintColor.copy(alpha = (activeTokens.tintColor.alpha * 1.15f).coerceAtMost(0.92f)),
            1.0f to activeTokens.innerGlow.copy(alpha = 0.24f)
        )
    }

    val shader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) createLiquidGlassShader() else null
    }

    val backdropModifier = when {
        quality == GlassQuality.FULL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null -> {
            Modifier
                .background(surfaceSheenBrush, resolvedShape)
                .graphicsLayer {
                    shader.setFloatUniform("resolution", size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))
                    shader.setFloatUniform("touchPoint", touchOffset.x, touchOffset.y)
                    shader.setFloatUniform("cornerRadius", radiusPx)
                    shader.setFloatUniform("refractionStrength", 18f)
                    shader.setFloatUniform(
                        "tintColor",
                        activeTokens.tintColor.red,
                        activeTokens.tintColor.green,
                        activeTokens.tintColor.blue,
                        activeTokens.tintColor.alpha
                    )
                    shader.setFloatUniform(
                        "rimColor",
                        activeTokens.rimHighlight.red,
                        activeTokens.rimHighlight.green,
                        activeTokens.rimHighlight.blue,
                        activeTokens.rimHighlight.alpha
                    )
                    val blurEffect = RenderEffect.createBlurEffect(blurPx * 0.65f, blurPx * 0.65f, Shader.TileMode.CLAMP)
                    val shaderEffect = RenderEffect.createRuntimeShaderEffect(shader, "content")
                    renderEffect = RenderEffect.createChainEffect(shaderEffect, blurEffect).asComposeRenderEffect()
                }
        }
        quality != GlassQuality.OFF && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            Modifier
                .background(surfaceSheenBrush, resolvedShape)
                .blur(activeTokens.blurRadius)
        }
        else -> {
            Modifier
                .background(activeTokens.tintColor.copy(alpha = 0.88f), resolvedShape)
        }
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = resolvedShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.28f),
                spotColor = Color.Black.copy(alpha = 0.36f)
            )
            .clip(resolvedShape)
    ) {
        // Layer 1: Chained Gaussian Blur + AGSL Curved Lens Refraction Backdrop
        Box(modifier = Modifier.matchParentSize().then(backdropModifier))

        // Layer 2: Optional high-contrast reading scrim (e.g. lyrics/sheets)
        if (enableTextScrim) {
            Box(modifier = Modifier.matchParentSize().background(activeTokens.scrimColor))
        }

        // Layer 3: Crisp 1.25dp iOS 26 Specular Bezel + Inner Top-Edge Glass Glint
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(BorderStroke(1.25.dp, specularBezelBrush), resolvedShape)
                .drawWithContent {
                    drawContent()
                    // Subtle inner top-edge glass thickness highlight
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        ),
                        start = Offset(size.width * 0.14f, 1.5.dp.toPx()),
                        end = Offset(size.width * 0.86f, 1.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
        )

        // Layer 4: Foreground UI content (stays 100% razor-sharp above glass)
        content()
    }
}