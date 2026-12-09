/*
 * Liquid Glass Surface & Backdrop Capture for Veyraq Music (fork, GPL-3.0).
 *
 * API 33+ (Android 13+): Records screen backdrop into a shared GraphicsLayer
 * and applies blur-then-refract @samasante/liquid-glass AGSL lens + specular RenderEffect.
 * API 30-32 (Android 11-12): Safe frosted translucent tint + Fresnel rim fallback.
 */
package com.ivor.ivormusic.ui.theme

import android.content.Context
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2

val LocalGlassBackdropLayer = staticCompositionLocalOf<GraphicsLayer?> { null }
val LocalRecordedBackdropLayer = staticCompositionLocalOf<GraphicsLayer?> { null }
private val activeRecordingBackdropLayers =
    java.util.Collections.newSetFromMap(java.util.IdentityHashMap<GraphicsLayer, Boolean>())

@Composable
fun rememberGlassTiltAngle(baseAngle: Float = 45f, enabled: Boolean = true): State<Float> {
    val context = LocalContext.current
    val angleState = remember(baseAngle) { mutableFloatStateOf(baseAngle) }
    DisposableEffect(context, baseAngle, enabled) {
        if (!enabled) {
            angleState.floatValue = baseAngle
            return@DisposableEffect onDispose {}
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensorManager == null || gravitySensor == null) {
            return@DisposableEffect onDispose {}
        }
        var filteredX = 0f
        var filteredY = 0f
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val alpha = 0.14f
                filteredX += alpha * (event.values[0] - filteredX)
                filteredY += alpha * (event.values[1] - filteredY)
                val tiltDeg = (atan2(filteredX, filteredY) * (180.0 / PI)).toFloat() * 0.55f
                angleState.floatValue = baseAngle + tiltDeg.coerceIn(-38f, 38f)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, gravitySensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }
    return angleState
}

fun Modifier.recordGlassBackdrop(layer: GraphicsLayer?): Modifier =
    if (layer == null) this else this.drawWithContent {
        activeRecordingBackdropLayers.add(layer)
        try {
            layer.record { this@drawWithContent.drawContent() }
        } finally {
            activeRecordingBackdropLayers.remove(layer)
        }
        drawLayer(layer)
    }

@Composable
fun Modifier.liquidGlassBackdrop(
    cornerRadius: Dp = 20.dp,
    tintColor: Color? = null,
    elevated: Boolean = false,
    touchOffset: Offset = Offset.Zero,
    backdropLayer: GraphicsLayer? = LocalGlassBackdropLayer.current
): Modifier {
    val base = LocalGlassTokens.current ?: MaterialTheme.colorScheme.toGlassTokens()
    val resolved = if (tintColor != null) base.copy(tintColor = tintColor) else base
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .liquidGlassBackdrop(
            tokens = resolved,
            cornerRadius = cornerRadius,
            touchOffset = touchOffset,
            backdropLayer = backdropLayer
        )
        .then(
            if (resolved.quality != GlassQuality.OFF) {
                Modifier
                    .background(resolved.tintColor.copy(alpha = if (elevated) 0.28f else 0.16f), shape)
                    .border(BorderStroke(0.85.dp, Color.White.copy(alpha = 0.28f)), shape)
            } else Modifier
        )
}

@Composable
fun Modifier.liquidGlassBackdrop(
    tokens: GlassTokens,
    cornerRadius: Dp,
    touchOffset: Offset = Offset.Zero,
    backdropLayer: GraphicsLayer? = LocalGlassBackdropLayer.current
): Modifier {
    if (backdropLayer == null || backdropLayer === LocalRecordedBackdropLayer.current || tokens.quality == GlassQuality.OFF) return this
    val density = LocalDensity.current
    val cornerRadiusPx = with(density) { cornerRadius.toPx() }
    val blurRadiusPx = with(density) { tokens.blurRadius.toPx() * tokens.frost.coerceIn(0.0f, 1.5f) }
    val localLayer = rememberGraphicsLayer()
    var rootOffset by remember { mutableStateOf(Offset.Zero) }
    val useAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && tokens.quality == GlassQuality.FULL && !tokens.reduceGlass
    val dynamicSheenAngle = tokens.sheenAngle
    val lensShader = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember { runCatching { createLiquidGlassShader() }.getOrNull() }
    } else null

    return this
        .onGloballyPositioned { coords ->
            val pos = coords.positionInRoot()
            if (pos != rootOffset) rootOffset = pos
        }
        .drawWithContent {
            val w = size.width
            val h = size.height
            if (false && w > 1f && h > 1f && !activeRecordingBackdropLayers.contains(backdropLayer) && !activeRecordingBackdropLayers.contains(localLayer)) {
                val recorded = runCatching {
                    activeRecordingBackdropLayers.add(localLayer)
                    try {
                        localLayer.record {
                            drawContext.canvas.save()
                            drawContext.canvas.translate(-rootOffset.x, -rootOffset.y)
                            drawLayer(backdropLayer)
                            drawContext.canvas.restore()
                        }
                    } finally {
                        activeRecordingBackdropLayers.remove(localLayer)
                    }
                }.isSuccess
                if (recorded) {
                if (useAgsl && lensShader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val tx = if (touchOffset == Offset.Zero) w * 0.5f else touchOffset.x
                    val ty = if (touchOffset == Offset.Zero) h * 0.5f else touchOffset.y
                    val tintArgb = tokens.tintColor.toArgb()
                    val rimArgb = tokens.rimHighlight.toArgb()
                    lensShader.setFloatUniform("resolution", w, h)
                    lensShader.setFloatUniform("touchPoint", tx, ty)
                    lensShader.setFloatUniform("cornerRadius", cornerRadiusPx)
                    lensShader.setFloatUniform("tintColor", android.graphics.Color.red(tintArgb) / 255f, android.graphics.Color.green(tintArgb) / 255f, android.graphics.Color.blue(tintArgb) / 255f, android.graphics.Color.alpha(tintArgb) / 255f)
                    lensShader.setFloatUniform("rimColor", android.graphics.Color.red(rimArgb) / 255f, android.graphics.Color.green(rimArgb) / 255f, android.graphics.Color.blue(rimArgb) / 255f, android.graphics.Color.alpha(rimArgb) / 255f)
                    lensShader.setFloatUniform("strength", tokens.strength)
                    lensShader.setFloatUniform("depth", tokens.depth)
                    lensShader.setFloatUniform("curvature", tokens.curvature)
                    lensShader.setFloatUniform("dispersion", tokens.dispersion)
                    lensShader.setFloatUniform("bend", tokens.bend)
                    lensShader.setFloatUniform("bendWidth", tokens.bendWidth)
                    lensShader.setFloatUniform("specular", tokens.specular)
                    lensShader.setFloatUniform("sheenAngleRad", (dynamicSheenAngle * PI / 180.0).toFloat())
                    lensShader.setFloatUniform("sheen", tokens.sheen)
                    lensShader.setFloatUniform("sheenWidth", tokens.sheenWidth)
                    lensShader.setFloatUniform("sheenFalloff", tokens.sheenFalloff)
                    lensShader.setFloatUniform("glow", tokens.glow)
                    lensShader.setFloatUniform("glowSpread", tokens.glowSpread)
                    lensShader.setFloatUniform("glowFalloff", tokens.glowFalloff)
                    lensShader.setFloatUniform("brightness", tokens.brightness)
                    lensShader.setFloatUniform("saturation", tokens.saturate)
                    lensShader.setFloatUniform("splay", tokens.splay)
                    val shaderEffect = AndroidRenderEffect.createRuntimeShaderEffect(lensShader, "content")
                    // Blur the backdrop first, then apply optical AGSL lens refraction & rim dispersion on top
                    localLayer.renderEffect = if (blurRadiusPx > 0.5f) {
                        val blurEffect = AndroidRenderEffect.createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP)
                        AndroidRenderEffect.createChainEffect(blurEffect, shaderEffect)
                    } else {
                        shaderEffect
                    }.asComposeRenderEffect()
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadiusPx > 0.5f) {
                    localLayer.renderEffect = AndroidRenderEffect.createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP).asComposeRenderEffect()
                } else {
                    localLayer.renderEffect = null
                }
                runCatching { drawLayer(localLayer) }
                }
            }
            drawContent()
        }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    cornerRadius: Dp? = null,
    tokens: GlassTokens? = null,
    qualityOverride: GlassQuality? = null,
    touchOffset: Offset = Offset.Zero,
    enableTextScrim: Boolean = false,
    accentColor: Color? = null,
    tintColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val baseTokens = tokens ?: LocalGlassTokens.current ?: MaterialTheme.colorScheme.toGlassTokens(accentOverride = accentColor)
    val resolvedQuality = qualityOverride ?: LocalGlassQuality.current
    val activeTokens = remember(baseTokens, resolvedQuality, accentColor, tintColor) {
        val withAccent = if (accentColor != null) baseTokens.copy(tintColor = accentColor.copy(alpha = 0.26f), innerGlow = accentColor.copy(alpha = 0.18f)) else baseTokens
        val withTint = if (tintColor != null) withAccent.copy(tintColor = tintColor) else withAccent
        withTint.copy(quality = resolvedQuality)
    }
    val resolvedRadius = cornerRadius ?: activeTokens.outerRadius
    val resolvedShape = shape ?: RoundedCornerShape(resolvedRadius)
    val currentBackdrop = LocalGlassBackdropLayer.current
    val hasBackdrop = currentBackdrop != null && currentBackdrop !== LocalRecordedBackdropLayer.current

    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var touchLightOffset by remember { mutableStateOf(Offset.Unspecified) }
    val specularBezelBrush = remember(activeTokens, isDarkTheme) {
        val topRim = if (isDarkTheme) Color.White.copy(alpha = 0.48f) else Color.White.copy(alpha = 0.92f)
        val midRim = if (isDarkTheme) activeTokens.rimHighlight.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.45f)
        val bottomRim = if (isDarkTheme) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.14f)
        Brush.verticalGradient(
            0.0f to topRim,
            0.35f to midRim,
            0.75f to activeTokens.innerGlow.copy(alpha = 0.18f),
            1.0f to bottomRim
        )
    }

    val adaptiveContentColor = MaterialTheme.colorScheme.onSurface
    val liquidGlassBodyBrush = remember(activeTokens, hasBackdrop, isDarkTheme) {
        val topAlpha = if (activeTokens.quality == GlassQuality.OFF) 0.0f else if (isDarkTheme) 0.11f else 0.28f
        val baseBody = if (isDarkTheme) {
            androidx.compose.ui.graphics.lerp(Color(0xFF0E1014), activeTokens.tintColor.copy(alpha = 1f), 0.22f)
        } else {
            androidx.compose.ui.graphics.lerp(Color.White, activeTokens.tintColor.copy(alpha = 1f), 0.18f)
        }
        val bodyAlpha = if (activeTokens.quality == GlassQuality.OFF) 0.98f else if (isDarkTheme) 0.80f else 0.86f
        Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = topAlpha),
            0.22f to baseBody.copy(alpha = bodyAlpha),
            1.0f to baseBody.copy(alpha = (bodyAlpha + 0.08f).coerceIn(0f, 0.96f))
        )
    }

    Box(
        modifier = modifier
            .clip(resolvedShape)
            .liquidGlassBackdrop(tokens = activeTokens, cornerRadius = resolvedRadius, touchOffset = touchOffset)
            .background(liquidGlassBodyBrush, resolvedShape)
            .then(if (enableTextScrim) Modifier.background(activeTokens.scrimColor, resolvedShape) else Modifier)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                        val change = event.changes.firstOrNull()
                        touchLightOffset = if (change != null && change.pressed) change.position else Offset.Unspecified
                    }
                }
            }
            .drawWithContent {
                drawContent()
                val glossAlpha = if (isDarkTheme) 0.14f else 0.34f
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = glossAlpha),
                        0.42f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = if (isDarkTheme) 0.18f else 0.04f)
                    )
                )
                if (touchLightOffset != Offset.Unspecified) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDarkTheme) 0.24f else 0.45f),
                                Color.Transparent
                            ),
                            center = touchLightOffset,
                            radius = size.maxDimension * 0.55f
                        ),
                        radius = size.maxDimension * 0.55f,
                        center = touchLightOffset
                    )
                }
            }
            .border(BorderStroke(1.15.dp, specularBezelBrush), resolvedShape)
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides adaptiveContentColor
        ) {
            content()
        }
    }
}