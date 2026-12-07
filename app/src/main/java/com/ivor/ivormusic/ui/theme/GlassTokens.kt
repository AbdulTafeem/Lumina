/*
 * Liquid Glass Optics Tokens for Veyraq Music (fork of Koda, GPL-3.0).
 *
 * Optical parameter names, defaults, and physical meanings are ported from
 * @samasante/liquid-glass (MIT License, Copyright (c) 2026 Sam Asante),
 * which credits Aave's "Building glass for the web" for the SDF lens technique.
 */
package com.ivor.ivormusic.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
    val blurRadius: Dp = 22.dp,
    val strength: Float = 0.06f,
    val depth: Float = 0.65f,
    val curvature: Float = 0.60f,
    val dispersion: Float = 0.50f,
    val bend: Float = 0.0f,
    val bendWidth: Float = 0.16f,
    val frost: Float = 0.50f,
    val brightness: Float = 0.10f,
    val specular: Float = 1.0f,
    val sheenAngle: Float = 45f,
    val sheen: Float = 0.30f,
    val sheenWidth: Float = 3.0f,
    val sheenFalloff: Float = 1.5f,
    val glow: Float = 0.12f,
    val glowSpread: Float = 1.0f,
    val glowFalloff: Float = 0.5f,
    val saturate: Float = 1.0f,
    val splay: Float = 0.0f,
    val quality: GlassQuality = GlassQuality.FULL,
    val reduceGlass: Boolean = false,
    val reduceMotion: Boolean = false
) {
    val cornerPill: Dp get() = 999.dp
}
fun ColorScheme.toGlassTokens(
    accentOverride: Color? = null,
    isLight: Boolean = background.luminance() > 0.5f,
    quality: GlassQuality = GlassQuality.FULL,
    reduceGlass: Boolean = false,
    reduceMotion: Boolean = false
): GlassTokens {
    val neutralGlass = if (isLight) Color(0xFFF9F9FB) else Color(0xFF1C1C1E)
    val base = accentOverride ?: neutralGlass
    val effectiveFrost = if (reduceGlass || quality != GlassQuality.FULL) 0.55f else 0.88f
    return GlassTokens(
        tintColor = if (accentOverride != null) androidx.compose.ui.graphics.lerp(neutralGlass, accentOverride, if (isLight) 0.16f else 0.24f).copy(alpha = if (isLight) 0.82f else 0.80f) else base.copy(alpha = if (isLight) 0.82f else 0.80f),
        rimHighlight = if (isLight) Color.White.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.18f),
        rimShadow = if (isLight) Color.Black.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.08f),
        innerGlow = if (accentOverride != null) accentOverride.copy(alpha = 0.12f) else Color.White.copy(alpha = if (isLight) 0.12f else 0.03f),
        scrimColor = neutralGlass.copy(alpha = if (isLight) 0.44f else 0.42f),
        blurRadius = if (reduceGlass) 16.dp else 30.dp,
        frost = effectiveFrost,
        brightness = if (isLight) 0.04f else 0.02f,
        quality = quality,
        reduceGlass = reduceGlass,
        reduceMotion = reduceMotion
    )
}

val LocalGlassQuality = staticCompositionLocalOf { GlassQuality.FULL }
val LocalGlassTokens = staticCompositionLocalOf<GlassTokens?> { null }
