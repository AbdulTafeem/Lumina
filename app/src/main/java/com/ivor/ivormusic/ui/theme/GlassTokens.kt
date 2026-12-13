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
    val outerRadius: Dp = 28.dp,
    val innerRadius: Dp = 18.dp,
    val blurRadius: Dp = 14.dp,
    val strength: Float = 0.082f,
    val depth: Float = 0.66f,
    val curvature: Float = 0.84f,
    val dispersion: Float = 0.42f,
    val bend: Float = 0.54f,
    val bendWidth: Float = 0.22f,
    val frost: Float = 0.30f,
    val brightness: Float = 0.03f,
    val specular: Float = 1.60f,
    val sheenAngle: Float = 45f,
    val sheen: Float = 0.68f,
    val sheenWidth: Float = 3.0f,
    val sheenFalloff: Float = 1.35f,
    val glow: Float = 0.24f,
    val glowSpread: Float = 0.80f,
    val glowFalloff: Float = 0.64f,
    val saturate: Float = 1.26f,
    val splay: Float = 0.18f,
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
    val clearGlass = Color(0xFFFFFFFF)
    val base = accentOverride ?: clearGlass
    return GlassTokens(
        tintColor = if (accentOverride != null) {
            lerp(clearGlass, accentOverride, if (isLight) 0.16f else 0.22f)
                .copy(alpha = if (isLight) 0.22f else 0.16f)
        } else {
            Color.White.copy(alpha = if (isLight) 0.34f else 0.13f)
        },
        rimHighlight = Color.White.copy(alpha = if (isLight) 0.98f else 0.78f),
        rimShadow = Color.Black.copy(alpha = if (isLight) 0.08f else 0.28f),
        innerGlow = if (accentOverride != null) accentOverride.copy(alpha = 0.18f) else Color.White.copy(alpha = if (isLight) 0.28f else 0.14f),
        scrimColor = Color.White.copy(alpha = if (isLight) 0.18f else 0.10f),
        blurRadius = 18.dp,
        frost = 0.24f,
        brightness = if (isLight) 0.05f else 0.04f,
        navTintAlpha = when {
            reduceGlass -> 0.48f
            isLight -> 0.28f
            else -> 0.18f
        },
        navGlyphScrimAlpha = if (isLight) 0.36f else 0.44f,
        quality = quality,
        reduceGlass = reduceGlass,
        reduceMotion = reduceMotion
    )
}

val LocalGlassQuality = staticCompositionLocalOf { GlassQuality.FULL }
val LocalGlassNavMini = staticCompositionLocalOf { true }
val LocalGlassTokens = staticCompositionLocalOf<GlassTokens?> { null }