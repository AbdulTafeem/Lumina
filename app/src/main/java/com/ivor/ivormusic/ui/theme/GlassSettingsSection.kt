package com.ivor.ivormusic.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ivor.ivormusic.R

@Composable
fun GlassSettingsSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val currentQuality by GlassSettingsStore.rememberGlassQuality()
    val reduceGlass by GlassSettingsStore.rememberReduceGlass()

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.liquid_glass_quality),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.liquid_glass_quality_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                GlassQuality.FULL to R.string.liquid_glass_full,
                GlassQuality.LIGHT to R.string.liquid_glass_light,
                GlassQuality.OFF to R.string.liquid_glass_off
            ).forEach { (tier, labelId) ->
                GlassChip(
                    label = stringResource(labelId),
                    selected = currentQuality == tier,
                    onClick = { GlassSettingsStore.setQuality(context, tier) }
                )
            }
        }
        GlassListRow(
            title = "Reduce glass effects",
            subtitle = "Soften refraction and blur for readability or battery",
            trailing = {
                GlassSwitch(
                    checked = reduceGlass,
                    onCheckedChange = { GlassSettingsStore.setReduceGlass(context, it) }
                )
            }
        )
    }
}