package com.ivor.ivormusic.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

object GlassSettingsStore {
    private const val PREFS_NAME = "liquid_glass_prefs"
    private const val KEY_QUALITY = "glass_quality_tier"

    fun getQuality(context: Context): GlassQuality {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return GlassQuality.fromValue(prefs.getInt(KEY_QUALITY, GlassQuality.FULL.storageValue))
    }

    fun setQuality(context: Context, quality: GlassQuality) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_QUALITY, quality.storageValue)
            .apply()
    }

    @Composable
    fun rememberGlassQuality(): State<GlassQuality> {
        val context = LocalContext.current
        val state = remember { mutableStateOf(getQuality(context)) }
        DisposableEffect(context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == KEY_QUALITY) state.value = getQuality(context)
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        return state
    }
}