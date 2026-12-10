package com.ivor.ivormusic.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

object GlassSettingsStore {
    private const val PREFS_NAME = "liquid_glass_prefs"
    private const val KEY_GLASS_NAV_MINI_PLAYER = "glass_nav_and_mini_player"
    private const val KEY_QUALITY = "glass_quality_tier"
    private const val KEY_REDUCE_GLASS = "reduce_glass_effects"
    private const val KEY_STRENGTH = "optics_strength"
    private const val KEY_DEPTH = "optics_depth"
    private const val KEY_CURVATURE = "optics_curvature"
    private const val KEY_DISPERSION = "optics_dispersion"
    private const val KEY_FROST = "optics_frost"
    private const val KEY_BEND = "optics_bend"
    private const val KEY_SPECULAR = "optics_specular"

    fun isGlassNavAndMiniPlayerEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_GLASS_NAV_MINI_PLAYER, true)

    fun setGlassNavAndMiniPlayerEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_GLASS_NAV_MINI_PLAYER, enabled).apply()
    }

    fun getQuality(context: Context): GlassQuality {
        if (!isGlassNavAndMiniPlayerEnabled(context)) return GlassQuality.OFF
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = prefs.getInt(KEY_QUALITY, GlassQuality.FULL.storageValue)
        val resolved = GlassQuality.fromValue(stored)
        return if (resolved == GlassQuality.OFF) GlassQuality.FULL else resolved
    }

    fun setQuality(context: Context, quality: GlassQuality) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (quality == GlassQuality.OFF) {
            prefs.edit().putBoolean(KEY_GLASS_NAV_MINI_PLAYER, false).apply()
        } else {
            prefs.edit()
                .putBoolean(KEY_GLASS_NAV_MINI_PLAYER, true)
                .putInt(KEY_QUALITY, quality.storageValue)
                .apply()
        }
    }

    fun isReduceGlass(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_REDUCE_GLASS, false)

    fun setReduceGlass(context: Context, reduce: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_REDUCE_GLASS, reduce).apply()
    }

    fun applyStoredOptics(context: Context, base: GlassTokens): GlassTokens {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val reduce = p.getBoolean(KEY_REDUCE_GLASS, base.reduceGlass)
        val quality = getQuality(context)
        return base.copy(
            quality = quality,
            reduceGlass = reduce,
            strength = p.getFloat(KEY_STRENGTH, base.strength),
            depth = p.getFloat(KEY_DEPTH, base.depth),
            curvature = p.getFloat(KEY_CURVATURE, base.curvature),
            dispersion = p.getFloat(KEY_DISPERSION, base.dispersion),
            frost = if (reduce) 0.25f else p.getFloat(KEY_FROST, base.frost),
            bend = p.getFloat(KEY_BEND, base.bend),
            specular = p.getFloat(KEY_SPECULAR, base.specular),
            blurRadius = if (reduce) androidx.compose.ui.unit.Dp(12f) else base.blurRadius
        )
    }

    fun updateOptic(context: Context, key: String, value: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putFloat(key, value).apply()
    }

    @Composable
    fun rememberGlassNavAndMiniPlayerEnabled(): State<Boolean> {
        val context = LocalContext.current
        val state = remember { mutableStateOf(isGlassNavAndMiniPlayerEnabled(context)) }
        DisposableEffect(context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == KEY_GLASS_NAV_MINI_PLAYER) {
                    state.value = isGlassNavAndMiniPlayerEnabled(context)
                }
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        return state
    }

    @Composable
    fun rememberGlassQuality(): State<GlassQuality> {
        val context = LocalContext.current
        val state = remember { mutableStateOf(getQuality(context)) }
        DisposableEffect(context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == KEY_QUALITY || key == KEY_GLASS_NAV_MINI_PLAYER) {
                    state.value = getQuality(context)
                }
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        return state
    }

    @Composable
    fun rememberReduceGlass(): State<Boolean> {
        val context = LocalContext.current
        val state = remember { mutableStateOf(isReduceGlass(context)) }
        DisposableEffect(context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == KEY_REDUCE_GLASS) state.value = isReduceGlass(context)
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        return state
    }
}
