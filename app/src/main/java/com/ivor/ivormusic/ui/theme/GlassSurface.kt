package com.ivor.ivormusic.ui.theme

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
    val resolvedRadius = cornerRadius ?: activeTokens.outerRadius
    val resolvedShape = shape ?: RoundedCornerShape(resolvedRadius)

    val specularBezelBrush = remember(activeTokens) {
        Brush.linearGradient(
            0.0f to activeTokens.rimHighlight,
            0.45f to activeTokens.rimHighlight.copy(alpha = activeTokens.rimHighlight.alpha * 0.45f),
            1.0f to activeTokens.rimShadow.copy(alpha = 0.28f)
        )
    }

    val liquidGlassBodyBrush = remember(activeTokens) {
        Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = 0.34f),
            0.25f to activeTokens.tintColor.copy(alpha = 0.94f),
            1.0f to activeTokens.tintColor.copy(alpha = 0.98f)
        )
    }

    Box(
        modifier = modifier
            .clip(resolvedShape)
            .background(liquidGlassBodyBrush, resolvedShape)
            .then(
                if (enableTextScrim) {
                    Modifier.background(activeTokens.scrimColor, resolvedShape)
                } else {
                    Modifier
                }
            )
            .border(BorderStroke(0.85.dp, specularBezelBrush), resolvedShape)
    ) {
        content()
    }
}