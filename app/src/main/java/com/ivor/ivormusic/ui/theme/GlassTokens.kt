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
    val blurRadius: Dp = 11.dp,
    val strength: Float = 0.088f,
    val depth: Float = 0.68f,
    val curvature: Float = 0.85f,
    val dispersion: Float = 0.46f,
    val bend: Float = 0.56f,
    val bendWidth: Float = 0.24f,
    val frost: Float = 0.22f,
    val brightness: Float = 0.03f,
    val specular: Float = 1.65f,
    val sheenAngle: Float = 45f,
    val sheen: Float = 0.64f,
    val sheenWidth: Float = 3.2f,
    val sheenFalloff: Float = 1.35f,
    val glow: Float = 0.26f,
    val glowSpread: Float = 0.82f,
    val glowFalloff: Float = 0.62f,
    val saturate: Float = 1.22f,
    val splay: Float = 0.20f,
    val navTintAlpha: Float = 0.34f,
    val navGlyphScrimAlpha: Float = 0.56f,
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
    val neutralGlass = if (isLight) Color(0xFFFFFFFF) else Color(0xFF0E1014)
    val base = accentOverride ?: neutralGlass
    return GlassTokens(
        tintColor = if (accentOverride != null) {
            lerp(neutralGlass, accentOverride, if (isLight) 0.14f else 0.18f)
                .copy(alpha = if (isLight) 0.18f else 0.20f)
        } else {
            base.copy(alpha = if (isLight) 0.20f else 0.22f)
        },
        rimHighlight = if (isLight) Color.White.copy(alpha = 0.98f) else Color.White.copy(alpha = 0.62f),
        rimShadow = if (isLight) Color.Black.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.42f),
        innerGlow = if (accentOverride != null) accentOverride.copy(alpha = 0.14f) else Color.White.copy(alpha = if (isLight) 0.18f else 0.05f),
        scrimColor = neutralGlass.copy(alpha = if (isLight) 0.16f else 0.24f),
        blurRadius = 11.dp,
        frost = 0.22f,
        brightness = if (isLight) 0.04f else 0.01f,
        navTintAlpha = when {
            reduceGlass -> 0.54f
            isLight -> 0.32f
            else -> 0.36f
        },
        navGlyphScrimAlpha = if (isLight) 0.44f else 0.58f,
        quality = quality,
        reduceGlass = reduceGlass,
        reduceMotion = reduceMotion
    )
}

val LocalGlassQuality = staticCompositionLocalOf { GlassQuality.FULL }
val LocalGlassNavMini = staticCompositionLocalOf { true }
val LocalGlassTokens = staticCompositionLocalOf<GlassTokens?> { null }