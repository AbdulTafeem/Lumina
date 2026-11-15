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
        // Crystal-clear iOS Liquid Glass tint (lets underlying colors breathe through)
        tintColor = base.copy(alpha = if (isLight) 0.48f else 0.34f),
        // Crisp white-infused specular rim highlight (top-left light source)
        rimHighlight = if (isLight) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.42f),
        // Deep glass refraction edge shadow (bottom-right)
        rimShadow = if (isLight) outline.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.45f),
        // Subtle chromatic/primary inner caustic bounce
        innerGlow = (accentOverride ?: primary).copy(alpha = if (isLight) 0.16f else 0.22f),
        scrimColor = surface.copy(alpha = if (isLight) 0.58f else 0.52f)
    )
}

val LocalGlassQuality = staticCompositionLocalOf { GlassQuality.FULL }
val LocalGlassTokens = staticCompositionLocalOf<GlassTokens?> { null }