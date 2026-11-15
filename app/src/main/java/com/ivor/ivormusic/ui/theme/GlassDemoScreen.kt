package com.ivor.ivormusic.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ivor.ivormusic.R

@Composable
fun GlassDemoScreen(modifier: Modifier = Modifier) {
    var quality by remember { mutableStateOf(GlassQuality.FULL) }
    val scheme = MaterialTheme.colorScheme
    val defaultTokens = remember(scheme) { scheme.toGlassTokens() }
    val tintedTokens = remember(scheme) { scheme.toGlassTokens(accentOverride = scheme.tertiary) }

    CompositionLocalProvider(LocalGlassQuality provides quality) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(scheme.primaryContainer, scheme.surface, scheme.tertiaryContainer)))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.liquid_glass_demo), style = MaterialTheme.typography.headlineSmall, color = scheme.onSurface)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassQuality.entries.forEach { tier ->
                        GlassButton(onClick = { quality = tier }) {
                            Text(tier.name, color = scheme.onSurface)
                        }
                    }
                }

                GlassSurface(modifier = Modifier.fillMaxWidth(), tokens = defaultTokens, enableTextScrim = true) {
                    Text("Default Adaptive Glass Card", modifier = Modifier.padding(20.dp), color = scheme.onSurface)
                }

                GlassSurface(modifier = Modifier.fillMaxWidth(), tokens = tintedTokens, enableTextScrim = true) {
                    Text("Artwork-Tinted Glass Card", modifier = Modifier.padding(20.dp), color = scheme.onSurface)
                }

                GlassCapsule(modifier = Modifier.align(Alignment.CenterHorizontally), tokens = defaultTokens) {
                    Text("Floating Glass Capsule", modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp), color = scheme.onSurface)
                }
            }
        }
    }
}