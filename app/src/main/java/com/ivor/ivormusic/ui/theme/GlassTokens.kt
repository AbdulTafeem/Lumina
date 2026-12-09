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
import androidx.compose.ui.graphics.lerp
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
    val blurRadius: Dp = 24.dp,
    // Tuned optical glass defaults for crisp edge refraction, chromatic dispersion, and specular rim
    val strength: Float = 0.085f,
    val depth: Float = 0.58f,
    val curvature: Float = 0.72f,
    val dispersion: Float = 0.72f,
    val bend: Float = 0.34f,
    val bendWidth: Float = 0.22f,
    val frost: Float = 0.62f,
    val brightness: Float = 0.06f,
    val specular: Float = 1.25f,
    val sheenAngle: Float = 45f,
    val sheen: Float = 0.44f,
    val sheenWidth: Float = 3.5f,
    val sheenFalloff: Float = 1.4f,
    val glow: Float = 0.18f,
    val glowSpread: Float = 0.85f,
    val glowFalloff: Float = 0.65f,
    val saturate: Float = 1.18f,
    val splay: Float = 0.22f,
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
    val neutralGlass = if (isLight) Color(0xFFF7F8FC) else Color(0xFF16171B)
    val base = accentOverride ?: neutralGlass
    val effectiveFrost = if (reduceGlass || quality != GlassQuality.FULL) 0.42f else 0.68f
    return GlassTokens(
        tintColor = if (accentOverride != null) {
            lerp(neutralGlass, accentOverride, if (isLight) 0.18f else 0.26f)
                .copy(alpha = if (isLight) 0.64f else 0.62f)
        } else {
            base.copy(alpha = if (isLight) 0.64f else 0.62f)
        },
        rimHighlight = if (isLight) Color.White.copy(alpha = 0.94f) else Color.White.copy(alpha = 0.32f),
        rimShadow = if (isLight) Color.Black.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.35f),
        innerGlow = if (accentOverride != null) accentOverride.copy(alpha = 0.16f) else Color.White.copy(alpha = if (isLight) 0.16f else 0.06f),
        scrimColor = neutralGlass.copy(alpha = if (isLight) 0.38f else 0.36f),
        blurRadius = if (reduceGlass) 14.dp else 24.dp,
        frost = effectiveFrost,
        brightness = if (isLight) 0.05f else 0.03f,
        quality = quality,
        reduceGlass = reduceGlass,
        reduceMotion = reduceMotion
    )
}

val LocalGlassQuality = staticCompositionLocalOf { GlassQuality.FULL }
val LocalGlassTokens = staticCompositionLocalOf<GlassTokens?> { null }