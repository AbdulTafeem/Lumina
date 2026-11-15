package com.ivor.ivormusic.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ivor.ivormusic.R

@Composable
fun GlassSettingsSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val currentQuality by GlassSettingsStore.rememberGlassQuality()
    var showDemo by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(text = stringResource(R.string.liquid_glass_quality), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.liquid_glass_quality_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            val options = listOf(
                GlassQuality.FULL to R.string.liquid_glass_full,
                GlassQuality.LIGHT to R.string.liquid_glass_light,
                GlassQuality.OFF to R.string.liquid_glass_off
            )
            options.forEach { (tier, labelId) ->
                FilterChip(
                    selected = currentQuality == tier,
                    onClick = { GlassSettingsStore.setQuality(context, tier) },
                    label = { Text(stringResource(labelId)) }
                )
            }
        }
        TextButton(onClick = { showDemo = true }) {
            Text(stringResource(R.string.liquid_glass_demo))
        }
    }

    if (showDemo) {
        Dialog(onDismissRequest = { showDemo = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            GlassDemoScreen()
        }
    }
}