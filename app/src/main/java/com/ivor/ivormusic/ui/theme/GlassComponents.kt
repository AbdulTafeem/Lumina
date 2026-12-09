/*
 * iOS 26 Liquid Glass UI Components for Veyraq Music (fork of Koda, GPL-3.0).
 * Interaction physics (press squish, spring release, touch light shift) inspired by
 * @samasante/liquid-glass (MIT License, Copyright (c) 2026 Sam Asante).
 */
package com.ivor.ivormusic.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlin.math.roundToInt

@Composable
fun GlassCapsule(
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    tokens: GlassTokens? = null,
    touchOffset: Offset = Offset.Zero,
    enableTextScrim: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    GlassSurface(
        modifier = modifier,
        shape = CircleShape,
        tokens = tokens,
        touchOffset = touchOffset,
        enableTextScrim = enableTextScrim,
        content = content
    )
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp? = null,
    tintColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    tokens: GlassTokens? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val baseBtnTokens = tokens ?: LocalGlassTokens.current ?: MaterialTheme.colorScheme.toGlassTokens()
    val activeTokens = remember(baseBtnTokens, tintColor) {
        if (tintColor != null) baseBtnTokens.copy(tintColor = tintColor) else baseBtnTokens
    }
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var touchOffset by remember { mutableStateOf(Offset.Zero) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = if (activeTokens.reduceMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glassButtonScale"
    )

    GlassCapsule(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .pointerInput(Unit) {
                detectTapGestures(onPress = { offset -> touchOffset = offset })
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onClick()
                }
            ),
        tokens = activeTokens,
        touchOffset = touchOffset
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
@Immutable
data class GlassNavTabItem(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun GlassNavBar(
    tabs: List<GlassNavTabItem>,
    selectedIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    collapseFraction: () -> Float = { 0f },
    tokens: GlassTokens? = null
) {
    val activeTokens = tokens ?: LocalGlassTokens.current ?: MaterialTheme.colorScheme.toGlassTokens()
    val haptics = com.ivor.ivormusic.util.rememberKodaHaptics()
    val scheme = MaterialTheme.colorScheme
    val density = androidx.compose.ui.platform.LocalDensity.current
    var touchOffset by remember { mutableStateOf(Offset.Zero) }
    var searchTouchOffset by remember { mutableStateOf(Offset.Zero) }
    var isNavPressed by remember { mutableStateOf(false) }
    var isSearchPressed by remember { mutableStateOf(false) }

    val navPressScale by animateFloatAsState(
        targetValue = if (isNavPressed) 0.965f else 1f,
        animationSpec = if (activeTokens.reduceMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "navPillPressScale"
    )
    val searchPressScale by animateFloatAsState(
        targetValue = if (isSearchPressed) 0.93f else 1f,
        animationSpec = if (activeTokens.reduceMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "searchPillPressScale"
    )

    val searchTab = remember(tabs) { tabs.firstOrNull { it.index == 1 } }
    val primaryTabs = remember(tabs, searchTab) {
        if (searchTab != null && tabs.size > 2) tabs.filterNot { it.index == 1 } else tabs
    }
    val homeTab = primaryTabs.firstOrNull()
    val rawCollapsed by remember(collapseFraction) { androidx.compose.runtime.derivedStateOf<Float> { collapseFraction().coerceIn(0f, 1f) } }
    val collapsed by animateFloatAsState(
        targetValue = if (rawCollapsed > 0.35f) 1f else 0f,
        animationSpec = if (activeTokens.reduceMotion) snap() else spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "navCollapseSpring"
    )

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (collapsed > 0.72f && homeTab != null) {
            val homeSelected = selectedIndex == homeTab.index
            GlassCapsule(
                modifier = Modifier
                    .size(58.dp)
                    .graphicsLayer { scaleX = navPressScale; scaleY = navPressScale }
                    .pointerInput(homeTab.index) {
                        detectTapGestures(
                            onPress = { offset ->
                                touchOffset = offset
                                isNavPressed = true
                                tryAwaitRelease()
                                isNavPressed = false
                            },
                            onTap = {
                                haptics.confirm()
                                onSelectTab(homeTab.index)
                            }
                        )
                    },
                tokens = activeTokens,
                touchOffset = touchOffset
            ) {
                Box(modifier = Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (homeSelected) homeTab.selectedIcon else homeTab.unselectedIcon,
                        contentDescription = homeTab.label,
                        tint = if (homeSelected) scheme.primary else scheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        } else {
            val tabStartPx = remember { androidx.compose.runtime.mutableStateMapOf<Int, Float>() }
            val tabWidthPx = remember { androidx.compose.runtime.mutableStateMapOf<Int, Float>() }
            val activePrimary = primaryTabs.firstOrNull { it.index == selectedIndex }
            val targetX = activePrimary?.let { tabStartPx[it.index] } ?: 0f
            val targetW = activePrimary?.let { tabWidthPx[it.index] } ?: 0f

            val bubbleX by animateFloatAsState(
                targetValue = targetX,
                animationSpec = if (activeTokens.reduceMotion) snap() else spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "glassBubbleX"
            )
            val bubbleW by animateFloatAsState(
                targetValue = targetW,
                animationSpec = if (activeTokens.reduceMotion) snap() else spring(
                    dampingRatio = 0.80f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "glassBubbleW"
            )
            val bubbleAlpha by animateFloatAsState(
                targetValue = if (activePrimary != null && targetW > 1f) 1f else 0f,
                animationSpec = if (activeTokens.reduceMotion) snap() else tween(180),
                label = "glassBubbleAlpha"
            )

            GlassCapsule(
                modifier = Modifier
                    .height(58.dp)
                    .graphicsLayer {
                        val squeeze = (1f - collapsed * 0.14f) * navPressScale
                        scaleX = squeeze
                        scaleY = squeeze
                    },
                tokens = activeTokens,
                touchOffset = touchOffset
            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                                    val change = event.changes.firstOrNull()
                                    if (change != null) {
                                        touchOffset = change.position
                                        isNavPressed = change.pressed
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Spring-sliding iOS 27 Liquid Glass selection droplet lens
                    if (bubbleW > 1f && bubbleAlpha > 0.01f) {
                        val bubbleWidthDp = with(density) { bubbleW.toDp() }
                        val isLightTheme = scheme.background.luminance() > 0.5f
                        val bubbleBrush = remember(scheme.primary, isLightTheme) {
                            Brush.verticalGradient(
                                0.0f to Color.White.copy(alpha = if (isLightTheme) 0.78f else 0.24f),
                                0.38f to scheme.primary.copy(alpha = if (isLightTheme) 0.18f else 0.28f),
                                1.0f to scheme.primary.copy(alpha = if (isLightTheme) 0.12f else 0.20f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(bubbleX.roundToInt(), 0) }
                                .width(bubbleWidthDp)
                                .height(48.dp)
                                .graphicsLayer { alpha = bubbleAlpha }
                                .clip(CircleShape)
                                .background(bubbleBrush)
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = if (isLightTheme) 0.96f else 0.48f),
                                            scheme.primary.copy(alpha = 0.32f)
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = tab.index == selectedIndex
                            val contentTint by animateColorAsState(
                                targetValue = if (selected) scheme.primary else scheme.onSurface.copy(alpha = 0.88f),
                                animationSpec = tween(180),
                                label = "navContentTint"
                            )
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.06f else 1.0f,
                                animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                                label = "navIconScale"
                            )
                            Row(
                                modifier = Modifier
                                    .height(48.dp)
                                    .onGloballyPositioned { coords ->
                                        tabStartPx[tab.index] = coords.positionInParent().x
                                        tabWidthPx[tab.index] = coords.size.width.toFloat()
                                    }
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.Tab
                                    ) {
                                        if (!selected) haptics.confirm()
                                        onSelectTab(tab.index)
                                    }
                                    .padding(horizontal = if (showLabels && collapsed < 0.35f) 15.dp else 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                    tint = contentTint,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
                                )
                                if (showLabels && collapsed < 0.35f) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = contentTint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (searchTab != null) {
            val searchSelected = selectedIndex == searchTab.index
            GlassCapsule(
                modifier = Modifier
                    .size(58.dp)
                    .graphicsLayer { scaleX = searchPressScale; scaleY = searchPressScale }
                    .pointerInput(searchTab.index) {
                        detectTapGestures(
                            onPress = { offset ->
                                searchTouchOffset = offset
                                isSearchPressed = true
                                tryAwaitRelease()
                                isSearchPressed = false
                            },
                            onTap = {
                                if (!searchSelected) haptics.confirm()
                                onSelectTab(searchTab.index)
                            }
                        )
                    },
                tokens = activeTokens,
                touchOffset = searchTouchOffset
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(if (searchSelected) scheme.primary.copy(alpha = 0.22f) else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (searchSelected) searchTab.selectedIcon else searchTab.unselectedIcon,
                        contentDescription = searchTab.label,
                        tint = if (searchSelected) scheme.primary else scheme.onSurface,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }
    }
}
@Composable
fun GlassMiniPlayer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    artworkAccent: Color? = null,
    tokens: GlassTokens? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val base = tokens ?: LocalGlassTokens.current ?: scheme.toGlassTokens()
    val resolvedTokens = remember(base, artworkAccent) {
        if (artworkAccent != null) base.copy(tintColor = artworkAccent.copy(alpha = 0.30f), innerGlow = artworkAccent.copy(alpha = 0.22f)) else base
    }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var touchOffset by remember { mutableStateOf(Offset.Zero) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = if (resolvedTokens.reduceMotion) snap() else spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "miniPlayerScale"
    )
    GlassCapsule(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .pointerInput(Unit) { detectTapGestures(onPress = { offset -> touchOffset = offset }) }
            .clickable(interactionSource = interactionSource, indication = null, role = Role.Button, onClick = onClick),
        tokens = resolvedTokens,
        touchOffset = touchOffset,
        content = content
    )
}

@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    tokens: GlassTokens? = null
) {
    val activeTokens = tokens ?: LocalGlassTokens.current ?: MaterialTheme.colorScheme.toGlassTokens()
    val scheme = MaterialTheme.colorScheme
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    var dragging by remember { mutableStateOf(false) }
    val thumbScale by animateFloatAsState(
        targetValue = if (dragging) 1.24f else 1f,
        animationSpec = if (activeTokens.reduceMotion) snap() else spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "glassSliderThumb"
    )
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    Box(
        modifier = modifier.fillMaxWidth().height(36.dp).onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(valueRange) {
                detectTapGestures { offset ->
                    val f = (offset.x / trackWidthPx).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + f * span)
                }
            }
            .pointerInput(valueRange) {
                detectDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                    onDrag = { change, _ ->
                        change.consume()
                        val f = (change.position.x / trackWidthPx).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + f * span)
                    }
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        GlassCapsule(modifier = Modifier.fillMaxWidth().height(8.dp), tokens = activeTokens) {
            Box(Modifier.fillMaxWidth(fraction).height(8.dp).background(scheme.primary))
        }
        val thumbSizePx = with(androidx.compose.ui.platform.LocalDensity.current) { 24.dp.toPx() }
        val offsetX = ((trackWidthPx - thumbSizePx) * fraction).roundToInt()
        GlassCapsule(
            modifier = Modifier.offset { IntOffset(offsetX, 0) }.size(24.dp)
                .graphicsLayer { scaleX = thumbScale; scaleY = thumbScale },
            tokens = activeTokens.copy(curvature = 0.85f, specular = 1.3f)
        ) {
            Box(Modifier.size(24.dp))
        }
    }
}

@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    tokens: GlassTokens? = null
) {
    val activeTokens = tokens ?: LocalGlassTokens.current ?: MaterialTheme.colorScheme.toGlassTokens()
    val haptics = LocalHapticFeedback.current
    val scheme = MaterialTheme.colorScheme
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = if (activeTokens.reduceMotion) snap() else spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "glassSwitchThumb"
    )
    GlassCapsule(
        modifier = modifier.width(52.dp).height(30.dp).clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Switch
        ) {
            haptics.performHapticFeedback(if (!checked) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
            onCheckedChange(!checked)
        },
        tokens = if (checked) activeTokens.copy(tintColor = scheme.primary.copy(alpha = 0.85f)) else activeTokens.copy(tintColor = scheme.surfaceContainerHighest.copy(alpha = 0.85f))
    ) {
        Box(modifier = Modifier.width(52.dp).height(30.dp), contentAlignment = Alignment.CenterStart) {
            Box(
                modifier = Modifier.offset(x = thumbOffset).size(26.dp).clip(CircleShape)
                    .background(if (checked) scheme.onPrimary else scheme.onSurfaceVariant)
            )
        }
    }
}

@Composable
fun GlassSheet(
    modifier: Modifier = Modifier,
    tokens: GlassTokens? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    GlassSurface(modifier = modifier.fillMaxWidth(), shape = shape, tokens = tokens, enableTextScrim = true) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), content = content)
    }
}

@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    tokens: GlassTokens? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        GlassSurface(modifier = modifier.fillMaxWidth(), cornerRadius = 28.dp, tokens = tokens, enableTextScrim = true) {
            Column(modifier = Modifier.fillMaxWidth().padding(22.dp), content = content)
        }
    }
}

@Composable
fun GlassSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    tokens: GlassTokens? = null
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scheme = MaterialTheme.colorScheme
    GlassCapsule(modifier = modifier.fillMaxWidth(), tokens = tokens, enableTextScrim = true) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = if (isFocused) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
                    cursorBrush = SolidColor(scheme.primary),
                    interactionSource = interactionSource,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange(""); focusManager.clearFocus() }) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun GlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    tokens: GlassTokens? = null
) {
    val scheme = MaterialTheme.colorScheme
    val accent = accentColor ?: scheme.primary
    val base = tokens ?: LocalGlassTokens.current ?: scheme.toGlassTokens(accentOverride = accentColor)
    val chipTokens = remember(base, selected, accent) {
        if (selected) base.copy(tintColor = accent.copy(alpha = 0.92f)) else base
    }
    GlassButton(onClick = onClick, modifier = modifier, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp), tokens = chipTokens) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, color = if (selected) scheme.onPrimary else scheme.onSurface)
    }
}

@Composable
fun GlassListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    tokens: GlassTokens? = null
) {
    val scheme = MaterialTheme.colorScheme
    GlassSurface(
        modifier = modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        cornerRadius = 20.dp,
        tokens = tokens,
        enableTextScrim = true
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            leading?.invoke()
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = scheme.onSurface)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
            trailing?.invoke()
        }
    }
}
