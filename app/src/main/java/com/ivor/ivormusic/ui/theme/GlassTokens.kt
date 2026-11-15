package com.ivor.ivormusic.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class GlassQuality(val storageValue: Int) {
    FULL(0),
    LIGHT(1),
    OFF(2);

    companion object {
        fun fromValue(value: Int): GlassQuality =
            entries.firstOrNull { it.storageValue == value } ?: FULL
    }
}

@Immutable
data class GlassTokens(
    val tintColor: Color,
    val rimHighlight: Color,
    val rimShadow: Color,
    val innerGlow: Color,
    val scrimColor: Color,
    val outerRadius: Dp = 24.dp,
    val innerRadius: Dp = 16.dp,
    val blurRadius: Dp = 20.dp
)

fun ColorScheme.toGlassTokens(
    accentOverride: Color? = null,
    isLight: Boolean = false
): GlassTokens {
    val base = accentOverride ?: surfaceContainerHigh
    return GlassTokens(
        tintColor = base.copy(alpha = if (isLight) 0.55f else 0.42f),
        rimHighlight = onSurface.copy(alpha = if (isLight) 0.45f else 0.28f),
        rimShadow = scrim.copy(alpha = if (isLight) 0.12f else 0.35f),
        innerGlow = primary.copy(alpha = 0.14f),
        scrimColor = surface.copy(alpha = 0.65f)
    )
}

val LocalGlassQuality = staticCompositionLocalOf { GlassQuality.FULL }
val LocalGlassTokens = staticCompositionLocalOf<GlassTokens?> { null }