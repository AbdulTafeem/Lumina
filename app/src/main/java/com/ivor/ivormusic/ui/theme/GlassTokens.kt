package com.ivor.ivormusic.ui.theme

import androidx.compose.material3.ColorScheme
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
    val outerRadius: Dp = 26.dp,
    val innerRadius: Dp = 18.dp,
    val blurRadius: Dp = 24.dp
)

fun ColorScheme.toGlassTokens(
    accentOverride: Color? = null,
    isLight: Boolean = false
): GlassTokens {
    val base = accentOverride ?: surfaceContainerHigh
    return GlassTokens(
        tintColor = base.copy(alpha = if (isLight) 0.92f else 0.86f),
        rimHighlight = if (isLight) Color.White.copy(alpha = 0.98f) else Color.White.copy(alpha = 0.52f),
        rimShadow = if (isLight) outline.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.52f),
        innerGlow = (accentOverride ?: primary).copy(alpha = if (isLight) 0.14f else 0.20f),
        scrimColor = surface.copy(alpha = if (isLight) 0.94f else 0.90f)
    )
}

val LocalGlassQuality = staticCompositionLocalOf { GlassQuality.FULL }
val LocalGlassTokens = staticCompositionLocalOf<GlassTokens?> { null }