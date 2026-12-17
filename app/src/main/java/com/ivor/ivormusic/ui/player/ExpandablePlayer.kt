package com.ivor.ivormusic.ui.player

import com.ivor.ivormusic.ui.theme.toGlassTokens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown

import androidx.compose.ui.draw.clip
import com.ivor.ivormusic.ui.theme.liquidGlassBackdrop

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.ivor.ivormusic.ui.theme.toGlassTokens
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.zIndex
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.layout
import com.ivor.ivormusic.data.Song
import com.ivor.ivormusic.data.PlayerStyle
import com.ivor.ivormusic.data.PlaylistDisplayItem
import com.ivor.ivormusic.ui.components.MiniPlayerContent
import com.ivor.ivormusic.ui.components.miniSkipGesture
import com.ivor.ivormusic.ui.components.PLAYER_CONTAINER_SPRING
import com.ivor.ivormusic.ui.components.containerBackdropAlpha
import com.ivor.ivormusic.ui.components.containerFullAlpha
import com.ivor.ivormusic.ui.components.containerMiniAlpha
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * How far a back gesture shrinks the expanded player before it is released.
 *
 * Not all the way to the mini pill: a preview that arrives at the destination
 * has stopped being a preview, and there would be nothing left for releasing
 * to do.
 */
private const val PLAYER_BACK_PEEK = 0.72f

/**
 * A container that expands from a MiniPlayer (floating pill) to a Full Screen Player.
 * Uses a single animated progress value to drive all property interpolations for optimal performance.
 * Leverages Material Physics motion scheme for smooth, interruptible animations.
 * 
 * Swipe gestures:
 * - Swipe UP on mini player: Expand to full player
 * - Swipe DOWN on mini player: Dismiss/clear player
 * - Swipe LEFT/RIGHT on mini player: the pill stays put and the song inside it
 *   moves to the next or previous one in the play order (MiniSkipCarousel)
 * - Swipe DOWN on full player: Collapse to mini player
 */
/** The collapsed pill as a bubble: its 52dp artwork slot and the 8dp round it. */
private val MINI_BUBBLE_SIZE = 68.dp

/** The share of the expansion over which a bubble widens back into the pill. */
private const val MINI_BUBBLE_RELEASE = 0.2f

/** A rounded rectangle whose radius is never more than half its own smaller side. */
private class CappedRoundedShape(private val radius: androidx.compose.ui.unit.Dp) :
    androidx.compose.ui.graphics.Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): androidx.compose.ui.graphics.Outline {
        val capped = minOf(with(density) { radius.toPx() }, size.minDimension / 2f)
        return androidx.compose.ui.graphics.Outline.Rounded(
            androidx.compose.ui.geometry.RoundRect(
                androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height),
                androidx.compose.ui.geometry.CornerRadius(capped)
            )
        )
    }

    override fun equals(other: Any?): Boolean = other is CappedRoundedShape && other.radius == radius
    override fun hashCode(): Int = radius.hashCode()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpandablePlayer(
    isExpanded: Boolean,
    onExpandChange: (Boolean) -> Unit,
    currentSong: Song?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    playWhenReady: Boolean,
    progress: Float,
    duration: Long,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    viewModel: PlayerViewModel,
    ambientBackground: Boolean = true,
    artworkColors: Boolean = false,
    playerStyle: PlayerStyle = PlayerStyle.EDITORIAL,
    onPlayerStyleChange: (PlayerStyle) -> Unit = {},
    collapsedBottomSpacing: androidx.compose.ui.unit.Dp = 100.dp,
    /**
     * How far to slide the collapsed pill down, in pixels, so it follows the
     * navigation toolbar as that scrolls away. A lambda because it changes on
     * every scroll frame and is read during layout - taking a value here would
     * recompose the whole player instead.
     */
    collapsedFollowOffsetPx: () -> Float = { 0f },
    /**
     * How far the collapsed pill has shrunk into a bubble at its bottom end
     * corner: 0 is the full pill, 1 is a circle holding only the cover. It
     * follows the page's scroll, so like the offset above it is a lambda
     * read in the layout and draw phases, never in composition.
     */
    collapsedBubbleFraction: () -> Float = { 0f },
    /**
     * Where the page the pill floats over begins and ends: a navigation rail
     * on the start edge, and a phone on its side's cutout or system bar. The
     * pill centres between them, and the expanded player still fills the
     * whole window.
     */
    collapsedStartInset: androidx.compose.ui.unit.Dp = 0.dp,
    collapsedEndInset: androidx.compose.ui.unit.Dp = 0.dp,
    /** The widest the collapsed pill may grow; unspecified is the full page. */
    collapsedMaxWidth: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp.Unspecified,
    onArtistClick: (String) -> Unit = {},
    /** Hand the playing song to the video player; null where there is none. */
    onWatchAsVideo: (() -> Unit)? = null,
    onAlbumClick: (String) -> Unit = {},
    onOpenAlbum: (com.ivor.ivormusic.data.PlaylistDisplayItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (currentSong == null) return

    // Long-pressing the artwork in any style summons the style wheel; it
    // lives here, above whichever style is active, so the player can morph
    // live underneath it. The controller streams the hold-drag-release
    // gesture from the artwork into the wheel.
    val styleWheel = rememberPlayerStyleWheelController()
    // The session outlives a pause so the artwork freezes on its last frame
    // instead of dropping back to the still cover; the loop's own play state
    // follows isPlaying through LocalMotionArtworkPlaying.
    val motionArtworkSession = rememberMotionArtworkSession(
        song = currentSong,
        active = isExpanded && !styleWheel.isOpen
    )
    // Provided here rather than per style, so every style's progress bar reaches the measured
    // waveform through one wiring instead of eight that can each be forgotten. The scrub
    // interaction travels the same way: each style's transparent Slider still owns the gesture
    // and publishes it here, which is what the visual under it reads to bloom its thumb.
    val playerWaveform = rememberPlayerWaveform(currentSong?.id)
    val scrubInteraction = remember { MutableInteractionSource() }
    // Where a scrub started, shared by the same route: each style's Slider snaps its drag
    // through it and the bar under it draws the marker.
    val scrubReturnPoint = remember { ScrubReturnPoint() }
    // The user's playback rate, for the same reason and by the same route: a bar
    // that interpolates between samples has to know how fast the clock is
    // running. It changes only when somebody moves the speed slider.
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    LaunchedEffect(isExpanded) {
        if (!isExpanded) styleWheel.dismiss()
    }

    // Keep the screen awake while the expanded player is open and playing,
    // mirroring the video overlay's hold. Collapsed playback deliberately
    // holds nothing: audio in the mini pill is meant to survive screen-off.
    //
    // Only the hold this effect took is released: opening the paused player
    // over a playing video mini bar (or vice versa) must not clear the other
    // player's hold, and a cleared queue disposes this without touching it.
    val context = LocalContext.current
    DisposableEffect(isExpanded, isPlaying) {
        val holding = isExpanded && isPlaying
        val window = (context as? android.app.Activity)?.window
        if (holding) {
            window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            if (holding) {
                window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    // Configuration.screenHeightDp/screenWidthDp exclude the status and
    // navigation bars on older Android releases even though enableEdgeToEdge
    // makes our Compose container cover them. A bottom-aligned surface with
    // that shorter height therefore leaves both inset heights exposed at the
    // top on Android 11/12. The window container is the space this overlay
    // actually has to fill.
    //
    // Both axes come from it, not just the height: the width is how far the
    // dismiss gesture throws the collapsed pill, and in landscape (or on a
    // device that keeps its bar on the side) it is short by the same inset.
    // VideoPlayerOverlay solves the same problem with BoxWithConstraints; here
    // the measurement is needed above the layout that would provide it.
    val windowSize = com.ivor.ivormusic.ui.theme.windowDpSize()
    val screenHeight = windowSize.height
    val screenWidth = windowSize.width
    // What the expanded player does with a window that is not a phone held
    // upright: the style as ever, the style beside a companion panel, or one
    // shared landscape layout. See AdaptivePlayer.kt.
    val playerFrame = playerFrameFor(com.ivor.ivormusic.ui.theme.currentWindowLayout())
    val density = LocalDensity.current
    val bottomWindowInsets = WindowInsets.navigationBars
    val bottomInset = with(density) { bottomWindowInsets.getBottom(this).toDp() }
    
    // Single animated progress (0f = collapsed, 1f = expanded), settling on
    // the spring the video player's container transform shares with this one
    // (PlayerContainerTransform.kt). Its overshoot is far below a pixel, so
    // the coerce below is a guard rather than something the eye ever sees
    // working.
    //
    // An Animatable rather than animateFloatAsState so a back gesture can
    // scrub it and an interrupted transition continues from its current value.
    val expandSpec = PLAYER_CONTAINER_SPRING
    val expand = remember { Animatable(if (isExpanded) 1f else 0f) }
    LaunchedEffect(isExpanded) {
        expand.animateTo(if (isExpanded) 1f else 0f, expandSpec)
    }
    val expandProgress = expand.value.coerceIn(0f, 1f)

    /**
     * Back on the expanded player previews the collapse it is going to do.
     *
     * This surface is the easy case, and the reason is [expandProgress]: the
     * player is already one value from mini pill to full screen, with every
     * height, padding, corner and alpha derived from it, so a preview is that
     * value scrubbed rather than a new animation invented alongside it. What
     * the finger reveals is the real destination, because there is no
     * separate "leaving" state to draw.
     *
     * It also replaces eight identical `BackHandler(enabled = true) {
     * onCollapse() }` blocks, one per player style. Back handlers resolve most
     * recent first, so eight children each claiming the gesture made which one
     * answered a question about composition order. One handler on the
     * container is both fewer lines and better defined.
     */
    val playerScope = rememberCoroutineScope()
    // The queue is a place inside the player, so back from it returns to the
    // player rather than collapsing it. The queue's own BackHandler is
    // declared after the collapse handler, so it is registered later on first
    // composition and answers whenever it is enabled; the collapse handler
    // also stands down while the queue is open, so neither depends on that.
    val queueOpen = remember { mutableStateOf(false) }
    LaunchedEffect(isExpanded) { if (!isExpanded) queueOpen.value = false }
    PredictiveBackHandler(enabled = isExpanded && !queueOpen.value) { events ->
        try {
            events.collect { event ->
                expand.snapTo(
                    androidx.compose.ui.util.lerp(1f, PLAYER_BACK_PEEK, event.progress.coerceIn(0f, 1f))
                )
            }
            // Committed. LaunchedEffect(isExpanded) carries it the rest of the
            // way down from wherever the finger left it.
            onExpandChange(false)
        } catch (cancelled: CancellationException) {
            // Launched from the player's own scope: the coroutine this runs in
            // is the one being cancelled, so a spring started here would never
            // move and the player would sit shrunken.
            playerScope.launch { expand.animateTo(1f, expandSpec) }
        }
    }
    androidx.activity.compose.BackHandler(enabled = isExpanded && queueOpen.value) {
        queueOpen.value = false
    }


    // Derive all properties from the single progress value
    val bubbleFraction: () -> Float = {
        collapsedBubbleFraction().coerceIn(0f, 1f) *
            (1f - (expandProgress / MINI_BUBBLE_RELEASE).coerceIn(0f, 1f))
    }
    val dockFraction = bubbleFraction()

    // Resting state: 64.dp pill above NavBar. Scroll-collapsed: 58.dp compact pill centered between Home Orb (82.dp) & Search Orb (82.dp).
    val collapsedHeight = lerp(64.dp, 58.dp, dockFraction)
    val collapsedWidthPadding = lerp(16.dp, 82.dp, dockFraction)
    val collapsedPageWidth = (screenWidth - collapsedStartInset - collapsedEndInset)
        .coerceAtLeast(0.dp)
    val collapsedPillWidth = (collapsedPageWidth - collapsedWidthPadding * 2)
        .let { if (collapsedMaxWidth.isSpecified) it.coerceAtMost(collapsedMaxWidth) else it }
        .coerceAtLeast(0.dp)
    val collapsedStartPadding = collapsedStartInset + (collapsedPageWidth - collapsedPillWidth) / 2
    val collapsedEndPadding = (screenWidth - collapsedStartPadding - collapsedPillWidth)
        .coerceAtLeast(0.dp)
    val effectiveBottomSpacing = lerp(collapsedBottomSpacing, 16.dp, dockFraction)
    val collapsedBottomPadding = effectiveBottomSpacing + bottomInset
    val collapsedCornerRadius = collapsedHeight / 2
    val bubbleSizePx = with(density) { MINI_BUBBLE_SIZE.toPx() }

    val expandedHeight = screenHeight
    val expandedWidthPadding = 0.dp
    val expandedBottomPadding = 0.dp
    val expandedCornerRadius = 0.dp

    // Interpolated values based on progress
    val height = lerp(collapsedHeight, expandedHeight, expandProgress)
    val startPadding = lerp(collapsedStartPadding, expandedWidthPadding, expandProgress)
    val endPadding = lerp(collapsedEndPadding, expandedWidthPadding, expandProgress)
    val bottomPadding = lerp(collapsedBottomPadding, expandedBottomPadding, expandProgress)
    val cornerRadius = lerp(collapsedCornerRadius, expandedCornerRadius, expandProgress)
        .coerceAtMost(height / 2)

    // The user's choices for the pill, read through its own preferences: the
    // flow follows the stored value, so a change in Settings reaches it at once.
    val miniCustomization by remember(context) {
        com.ivor.ivormusic.data.ThemePreferences(context)
    }.miniPlayerCustomization.collectAsState()

    // Collapsed shows surface, expanded shows transparent - but opaque until
    // the content inside is solid; see containerBackdropAlpha for why.
    // The pill is the accent container by default, not a grey: it carries the
    // palette (the album's, when album colours are on) and never competes with
    // the page tone it floats over. A neutral pill is the user's choice. It
    // hands over to the player's own surface over the first part of the
    // expansion.
    val containerColor = androidx.compose.ui.graphics.lerp(
        if (miniCustomization.color == com.ivor.ivormusic.data.MiniPlayerColor.NEUTRAL) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        MaterialTheme.colorScheme.surfaceContainerHigh,
        (expandProgress / 0.3f).coerceIn(0f, 1f)
    ).copy(alpha = containerBackdropAlpha(expandProgress))

    // Swipe Logic for expand/collapse (vertical)
    var verticalDragOffset by remember { mutableFloatStateOf(0f) }
    val verticalSwipeThreshold = -50f
    // Swipe up on the expanded player opens the options sheet. Longer than
    // the collapse swipe, so a slightly upward flick does not open it.
    val optionsSwipeThreshold = with(density) { 80.dp.toPx() }
    val nowPlayingOptionsOpen = remember { mutableStateOf(false) }
    val haptics = com.ivor.ivormusic.util.rememberKodaHaptics()
    LaunchedEffect(isExpanded) { if (!isExpanded) nowPlayingOptionsOpen.value = false }
    
    // The collapsed pill's gestures, the same set the video bar answers to:
    // up expands, down dismisses, and sideways moves the song inside the pill
    // while the pill itself stays put. Sideways used to be the dismiss, and the
    // two bars disagreed about it; a sideways swipe on something showing a
    // song reads as "another song", the way it does on the artwork of every
    // expanded style.
    //
    // The downward drag is a plain state while the finger is on the pill and
    // an Animatable only for the release, as the video bar does: retargeting an
    // Animatable on every drag delta lags behind the finger on slower devices.
    var miniDragY by remember { mutableFloatStateOf(0f) }
    var isMiniDraggingY by remember { mutableStateOf(false) }
    var isDismissing by remember { mutableStateOf(false) }
    val miniSettleY = remember { Animatable(0f) }
    val miniDismissThresholdPx = with(density) { 56.dp.toPx() }
    val miniFlingVelocityPx = with(density) { 700.dp.toPx() }
    val miniOffsetY: () -> Float = { if (isMiniDraggingY) miniDragY else miniSettleY.value }
    val miniOffsetSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()

    // The songs either side of this one in the order they will play - the
    // play order, not the queue as added, so a shuffled queue peeks at what
    // actually comes next. A swipe jumps to that exact occurrence rather than
    // sending "previous", which past three seconds restarts the song instead.
    val playOrder by viewModel.currentQueue.collectAsState()
    val currentQueueItemId by viewModel.currentQueueItemId.collectAsState()
    val queuePosition = playOrder.indexOfFirst { it.id == currentQueueItemId }
    val previousItem = if (queuePosition > 0) playOrder[queuePosition - 1] else null
    val nextItem = if (queuePosition >= 0) playOrder.getOrNull(queuePosition + 1) else null
    // Keyed on the song the pill draws, not the queue occurrence: the
    // occurrence id can move a moment before the song does, and snapping back
    // on it drew the outgoing song again for a frame after the swipe.
    val miniSkip = com.ivor.ivormusic.ui.components.rememberMiniSkipState(
        contentKey = currentSong.id,
        nextKey = nextItem?.song?.id,
        previousKey = previousItem?.song?.id,
        onNext = { nextItem?.let { viewModel.skipToQueueItem(it.id) } },
        onPrevious = { previousItem?.let { viewModel.skipToQueueItem(it.id) } },
    )

    // Container
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .padding(bottom = bottomPadding.coerceAtLeast(0.dp))
                .padding(
                    start = startPadding.coerceAtLeast(0.dp),
                    end = endPadding.coerceAtLeast(0.dp)
                )
                // The follow fades out as the player expands: a fullscreen
                // player has no navigation bar to sit above.
                .offset {
                    IntOffset(
                        0,
                        (collapsedFollowOffsetPx() * (1f - bubbleFraction()) * (1f - expandProgress) + miniOffsetY()).roundToInt()
                    )
                }
                .graphicsLayer {
                    // Fades with the downward pull, at most halfway until the
                    // release commits, then all the way as it leaves.
                    val fadeLimit = if (isDismissing) 1f else 0.5f
                    alpha = 1f - (miniOffsetY().coerceAtLeast(0f) / (miniDismissThresholdPx * 2f))
                        .coerceIn(0f, fadeLimit)
                }
                .fillMaxWidth()
                .height(height.coerceAtLeast(0.dp))
                .pointerInput(isExpanded) {
                    if (isExpanded) {
                        // Expanded: Only handle vertical drag for collapse
                        detectVerticalDragGestures(
                            onDragStart = { verticalDragOffset = 0f },
                            onDragEnd = {
                                if (verticalDragOffset > -verticalSwipeThreshold) {
                                    onExpandChange(false)
                                } else if (verticalDragOffset < -optionsSwipeThreshold &&
                                    !nowPlayingOptionsOpen.value
                                ) {
                                    haptics.performHapticFeedback(
                                        androidx.compose.ui.hapticfeedback.HapticFeedbackType.GestureEnd
                                    )
                                    nowPlayingOptionsOpen.value = true
                                }
                                verticalDragOffset = 0f
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                verticalDragOffset += dragAmount
                            }
                        )
                    }
                }
                // Collapsed: sideways moves the song inside the pill.
                .miniSkipGesture(miniSkip, enabled = !isExpanded && miniCustomization.swipeToSkip)
                .pointerInput(
                    isExpanded, miniDismissThresholdPx, miniFlingVelocityPx,
                    miniCustomization.swipeToDismiss
                ) {
                    if (!isExpanded) {
                        // With the dismiss turned off the pill does not follow
                        // the finger down either: a pull that can end nowhere
                        // should not start.
                        val canDismiss = miniCustomization.swipeToDismiss
                        // Collapsed: up expands, down dismisses. Only the
                        // downward pull moves the pill: an expansion is its own
                        // animation, so following the finger up would promise
                        // a movement that never continues.
                        val velocityTracker = androidx.compose.ui.input.pointer.util.VelocityTracker()
                        var thresholdFeedbackSent = false
                        val settleHome: () -> Unit = {
                            val released = miniDragY
                            playerScope.launch {
                                miniSettleY.snapTo(released)
                                isMiniDraggingY = false
                                miniSettleY.animateTo(0f, miniOffsetSpec)
                            }
                        }
                        detectVerticalDragGestures(
                            onDragStart = {
                                verticalDragOffset = 0f
                                thresholdFeedbackSent = false
                                velocityTracker.resetTracking()
                                miniDragY = 0f
                                isMiniDraggingY = true
                                playerScope.launch { miniSettleY.stop() }
                            },
                            onDragEnd = {
                                val velocityY = velocityTracker.calculateVelocity().y
                                val travel = verticalDragOffset
                                val dismiss = canDismiss && (
                                    travel > miniDismissThresholdPx ||
                                        (travel > 0f && velocityY > miniFlingVelocityPx)
                                    )
                                when {
                                    travel < verticalSwipeThreshold -> {
                                        settleHome()
                                        onExpandChange(true)
                                    }
                                    dismiss -> {
                                        if (!thresholdFeedbackSent) haptics.confirm()
                                        isDismissing = true
                                        val released = miniDragY
                                        playerScope.launch {
                                            miniSettleY.snapTo(released)
                                            isMiniDraggingY = false
                                            // Below the screen's edge from wherever it is.
                                            miniSettleY.animateTo(
                                                with(density) { (collapsedHeight + collapsedBottomPadding).toPx() } +
                                                    miniDismissThresholdPx,
                                                miniOffsetSpec
                                            )
                                            viewModel.clearPlayer()
                                            isDismissing = false
                                            miniDragY = 0f
                                            miniSettleY.snapTo(0f)
                                        }
                                    }
                                    else -> settleHome()
                                }
                                verticalDragOffset = 0f
                            },
                            onDragCancel = {
                                verticalDragOffset = 0f
                                settleHome()
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                verticalDragOffset += dragAmount
                                // Deltas, not pointer positions: the pill moves
                                // under the finger, so positions relative to it
                                // under-report the speed.
                                velocityTracker.addPosition(
                                    change.uptimeMillis,
                                    androidx.compose.ui.geometry.Offset(0f, verticalDragOffset)
                                )
                                miniDragY = if (canDismiss) verticalDragOffset.coerceAtLeast(0f) else 0f
                                // Only the dismiss edge ticks, and it re-arms if
                                // the finger comes back inside it.
                                val crossed = canDismiss && verticalDragOffset >= miniDismissThresholdPx
                                if (crossed && !thresholdFeedbackSent) {
                                    thresholdFeedbackSent = true
                                    haptics.threshold()
                                } else if (!crossed) {
                                    thresholdFeedbackSent = false
                                }
                            }
                        )
                    }
                }
                .clickable(enabled = !isExpanded) { onExpandChange(true) },
            // Capped to half the surface's own size, whatever that is this
            // frame: the same radius is a pill at full width and a circle
            // as a bubble, and is never larger than the shape allows.
            shape = CappedRoundedShape(cornerRadius.coerceAtLeast(0.dp)),
            // No drop shadow: the pill stands off the page by its container
            // tone alone. A shadow under it read as cheap, and under the
            // bubble as a smudge. [judgement October 2026]
            shadowElevation = 0.dp,
            border = if (expandProgress < 0.08f && !(com.ivor.ivormusic.ui.theme.LocalGlassNavMini.current && com.ivor.ivormusic.ui.theme.LocalGlassQuality.current != com.ivor.ivormusic.ui.theme.GlassQuality.OFF)) {
                androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            } else null,
            color = if (com.ivor.ivormusic.ui.theme.LocalGlassNavMini.current && com.ivor.ivormusic.ui.theme.LocalGlassQuality.current != com.ivor.ivormusic.ui.theme.GlassQuality.OFF) Color.Transparent else containerColor
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val glassMiniAlpha = (1f - expandProgress * 2.5f).coerceIn(0f, 1f)
                val glassQuality = if (com.ivor.ivormusic.ui.theme.LocalGlassNavMini.current) com.ivor.ivormusic.ui.theme.LocalGlassQuality.current else com.ivor.ivormusic.ui.theme.GlassQuality.OFF
                var miniTouchOffset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
                var miniPressed by remember { mutableStateOf(false) }
                val reduceMotionGlass = com.ivor.ivormusic.ui.theme.LocalGlassTokens.current?.reduceMotion ?: false
                val miniPressScale by animateFloatAsState(
                    targetValue = if (miniPressed && expandProgress < 0.05f) 0.975f else 1f,
                    animationSpec = if (reduceMotionGlass) androidx.compose.animation.core.snap() else spring(
                        dampingRatio = 0.86f, stiffness = 480f
                    ),
                    label = "miniGlassPressScale"
                )
                if (glassMiniAlpha > 0.01f && glassQuality != com.ivor.ivormusic.ui.theme.GlassQuality.OFF) {
                    val miniGlassAccent: Color? = if (artworkColors || miniCustomization.color != com.ivor.ivormusic.data.MiniPlayerColor.NEUTRAL) MaterialTheme.colorScheme.primary else null
                    val reduceGlassFlag = com.ivor.ivormusic.ui.theme.LocalGlassTokens.current?.reduceGlass ?: false
                    val miniGlassTokens = MaterialTheme.colorScheme.toGlassTokens(
                        accentOverride = miniGlassAccent,
                        quality = glassQuality,
                        reduceGlass = reduceGlassFlag,
                        reduceMotion = reduceMotionGlass
                    )
                    com.ivor.ivormusic.ui.theme.GlassSurface(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                alpha = glassMiniAlpha
                                scaleX = miniPressScale
                                scaleY = miniPressScale
                            }
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    miniTouchOffset = down.position
                                    miniPressed = true
                                    do {
                                        val event = awaitPointerEvent()
                                        event.changes.firstOrNull()?.let { miniTouchOffset = it.position }
                                    } while (event.changes.any { it.pressed })
                                    miniPressed = false
                                }
                            },
                        shape = CappedRoundedShape(cornerRadius.coerceAtLeast(0.dp)),
                        cornerRadius = cornerRadius.coerceAtLeast(0.dp),
                        tokens = miniGlassTokens,
                        touchOffset = miniTouchOffset,
                        enableTextScrim = true,
                        content = {}
                    )
                }

                // --- Mini layer: fades out over the first part of the expansion ---
                if (expandProgress < 0.999f) {
                    val miniAlpha = containerMiniAlpha(expandProgress)
                    // Collected here, inside the mini layer, so a like or a
                    // mode change recomposes the pill and not the player.
                    val miniIsLiked by viewModel.isCurrentSongLiked.collectAsState()
                    val miniShuffleOn by viewModel.shuffleModeEnabled.collectAsState()
                    val miniRepeatMode by viewModel.repeatMode.collectAsState()
                    val miniWidthPx = with(density) { collapsedPillWidth.roundToPx() }
                    val miniHeightPx = with(density) { collapsedHeight.roundToPx() }
                    Box(
                        modifier = Modifier
                            .layout { measurable, constraints ->
                                val w = miniWidthPx.coerceAtLeast(1)
                                val h = miniHeightPx.coerceAtLeast(1)
                                val placeable = measurable.measure(Constraints.fixed(w, h))
                                val x = ((constraints.maxWidth - w) / 2f).roundToInt()
                                val y = ((constraints.maxHeight - h) / 2f).roundToInt()
                                layout(constraints.maxWidth, constraints.maxHeight) {
                                    placeable.placeRelative(x, y)
                                }
                            }
                            .graphicsLayer { alpha = miniAlpha }
                    ) {
                        MiniPlayerContent(
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                            isBuffering = isBuffering,
                            playWhenReady = playWhenReady,
                            progress = progress,
                            onPlayPauseClick = onPlayPauseClick,
                            onNextClick = onNextClick,
                            onClick = { onExpandChange(true) },
                            onLongClick = when (miniCustomization.longPress) {
                                com.ivor.ivormusic.data.MiniLongPress.NOTHING -> null
                                // The options sheet belongs to the open
                                // player, so the pill opens both.
                                com.ivor.ivormusic.data.MiniLongPress.OPTIONS -> {
                                    {
                                        onExpandChange(true)
                                        nowPlayingOptionsOpen.value = true
                                    }
                                }
                                com.ivor.ivormusic.data.MiniLongPress.LIKE -> {
                                    { viewModel.toggleCurrentSongLike() }
                                }
                            },
                            skipState = miniSkip,
                            previousSong = previousItem?.song,
                            nextSong = nextItem?.song,
                            detailAlpha = { 1f - 0.15f * bubbleFraction() },
                            durationMs = duration,
                            customization = miniCustomization,
                            onButtonClick = { button ->
                                when (button) {
                                    com.ivor.ivormusic.data.MiniPlayerButton.PREVIOUS -> viewModel.skipToPrevious()
                                    com.ivor.ivormusic.data.MiniPlayerButton.LIKE -> {
                                        haptics.confirm()
                                        viewModel.toggleCurrentSongLike()
                                    }
                                    com.ivor.ivormusic.data.MiniPlayerButton.SHUFFLE -> viewModel.toggleShuffle()
                                    com.ivor.ivormusic.data.MiniPlayerButton.REPEAT -> viewModel.toggleRepeat()
                                    com.ivor.ivormusic.data.MiniPlayerButton.CLOSE -> viewModel.clearPlayer()
                                    // Play/pause and next have their own callbacks.
                                    com.ivor.ivormusic.data.MiniPlayerButton.PLAY_PAUSE,
                                    com.ivor.ivormusic.data.MiniPlayerButton.NEXT -> Unit
                                }
                            },
                            isLiked = miniIsLiked,
                            shuffleOn = miniShuffleOn,
                            repeatMode = miniRepeatMode
                        )
                        val miniSnowCtx = LocalContext.current
                        val miniSnowEnabled by remember(miniSnowCtx) {
                            com.ivor.ivormusic.data.ThemePreferences(miniSnowCtx).christmasSnow
                        }.collectAsState()
                        val miniIsDark = MaterialTheme.colorScheme.surface.luminance() < 0.45f
                        com.ivor.ivormusic.ui.components.MiniPlayerSnowOverlay(
                            visible = miniSnowEnabled,
                            isDarkTheme = miniIsDark,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // --- Full layer: fixed height, fades in over the latter part ---
                if (isExpanded || expandProgress > 0.001f) {
                    // Solid by the halfway point rather than only at the very
                    // end, so the second half of the motion is one opaque
                    // screen growing instead of a washed-out one.
                    val fullAlpha = containerFullAlpha(expandProgress)
                    val hkCtx = LocalContext.current
                    val hkPrefs = remember(hkCtx) { com.ivor.ivormusic.data.ThemePreferences(hkCtx) }
                    // Optionally re-theme the expanded player's accent roles
                    // from the album cover; every style's buttons read
                    // MaterialTheme.colorScheme, so one wrapper covers them
                    // all. The mini player stays on the app theme.
                    // Local songs carry albumArtUri, YouTube songs only a
                    // thumbnailUrl (Palette samples at 128px, so the normal
                    // -res thumbnail is plenty and never 404s like maxres)
                    val playerColorScheme = androidx.compose.runtime.key(MaterialTheme.colorScheme) {
                        rememberArtworkColorScheme(
                            enabled = artworkColors,
                            albumArtUri = currentSong.albumArtUri?.toString()
                                ?: currentSong.thumbnailUrl,
                            base = MaterialTheme.colorScheme
                        )
                    }
                    MaterialTheme(colorScheme = playerColorScheme) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            // Escape the animated parent's constraints in both axes.
                            // height() alone is still clamped to the pill every frame.
                            .wrapContentSize(Alignment.TopCenter, unbounded = true)
                            .requiredSize(screenWidth, expandedHeight)
                            // Alpha only. The content is already rising with
                            // the container's top edge, so a second 24dp lift
                            // of its own put two different speeds on one
                            // object and read as a slip.
                            .graphicsLayer { alpha = fullAlpha }
                    ) {
                        var expKittyActive by remember(hkCtx) {
                            val p = hkCtx.getSharedPreferences("ivor_music_theme_prefs", android.content.Context.MODE_PRIVATE)
                            mutableStateOf(
                                p.getBoolean("hello_kitty_cute_mode", false) &&
                                    p.getString("user_gender", "male").equals("female", ignoreCase = true)
                            )
                        }
                        DisposableEffect(hkCtx) {
                            val prefs = hkCtx.getSharedPreferences("ivor_music_theme_prefs", android.content.Context.MODE_PRIVATE)
                            val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
                                if (key == "hello_kitty_cute_mode" || key == "user_gender") {
                                    expKittyActive = sp.getBoolean("hello_kitty_cute_mode", false) &&
                                        sp.getString("user_gender", "male").equals("female", ignoreCase = true)
                                }
                            }
                            prefs.registerOnSharedPreferenceChangeListener(listener)
                            onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
                        }
                        if (expKittyActive && isExpanded && !queueOpen.value && !nowPlayingOptionsOpen.value) {
                            com.ivor.ivormusic.ui.theme.HelloKittyCutePlayerOverlay(
                                isPlaying = isPlaying,
                                bottomClearance = 134.dp,
                                showTopBadge = false,
                                characterSize = 46.dp,
                                endPadding = 16.dp,
                                modifier = Modifier.fillMaxSize().zIndex(12f)
                            )
                        }
                        // Static blur radius when open avoids rebuilding GPU RenderEffect shaders on every frame.
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (styleWheel.isOpen) Modifier.blur(20.dp) else Modifier)
                        ) {
                        // Any artwork can host the wheel's hold gesture
                        // through this local, without per-style plumbing.
                        // A long press on any lyric line, in any style or the
                        // companion panel, opens the share screen on that line.
                        val lyricLongPress = remember(viewModel) {
                            { index: Int -> viewModel.openLyricsShare(index) }
                        }
                        CompositionLocalProvider(
                            LocalPlayerStyleWheelController provides styleWheel,
                            LocalLyricLongPress provides lyricLongPress
                        ) {
                        if (playerFrame.kind == PlayerFrameKind.LANDSCAPE) {
                            // Every style shares this one layout on its side,
                            // so there is no style swap to crossfade. The
                            // locals are the ones each style receives below.
                            CompositionLocalProvider(
                                LocalMotionArtwork provides motionArtworkSession,
                                LocalMotionArtworkPlaying provides isPlaying,
                                LocalPlayerWaveform provides playerWaveform,
                                LocalPlayerScrubInteraction provides scrubInteraction,
                                LocalScrubReturnPoint provides scrubReturnPoint,
                                LocalPlaybackSpeed provides playbackSpeed,
                                LocalNowPlayingOptionsOpen provides nowPlayingOptionsOpen,
                                LocalPlayerQueueOpen provides queueOpen,
                            ) {
                                LandscapeNowPlaying(
                                    viewModel = viewModel,
                                    ambientBackground = ambientBackground,
                                    onCollapse = { onExpandChange(false) },
                                    onLoadMore = { viewModel.loadMoreRecommendations() },
                                    onArtistClick = onArtistClick,
                                    onWatchAsVideo = onWatchAsVideo,
                                    onAlbumClick = onAlbumClick,
                                    onOpenAlbum = onOpenAlbum
                                )
                            }
                        } else
                        Row(modifier = Modifier.fillMaxSize()) {
                        // FULL: the style is the window. STAGE: the style keeps
                        // a phone-shaped column and the companion panel takes
                        // the rest of the width.
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .then(
                                    if (playerFrame.kind == PlayerFrameKind.STAGE) {
                                        Modifier.width(playerFrame.stageWidth)
                                    } else {
                                        Modifier.weight(1f)
                                    }
                                )
                        ) {
                        // Crossfade makes a live style swap (from the style
                        // wheel or Settings) a soft morph instead of a cut.
                        Crossfade(
                            targetState = playerStyle,
                            animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                            label = "PlayerStyleSwap"
                        ) { activeStyle ->
                        CompositionLocalProvider(
                            LocalMotionArtwork provides motionArtworkSession.takeIf { activeStyle == playerStyle },
                            LocalMotionArtworkPlaying provides isPlaying,
                            LocalPlayerWaveform provides playerWaveform,
                            LocalPlayerScrubInteraction provides scrubInteraction,
                            LocalScrubReturnPoint provides scrubReturnPoint,
                            // The rate every style's bar extrapolates at between
                            // the service's once-a-second samples.
                            LocalPlaybackSpeed provides playbackSpeed,
                            LocalNowPlayingOptionsOpen provides nowPlayingOptionsOpen,
                            LocalPlayerQueueOpen provides queueOpen,
                        ) {
                        when (activeStyle) {
                            PlayerStyle.CLASSIC -> {
                                PlayerSheetContent(
                                    viewModel = viewModel,
                                    ambientBackground = ambientBackground,
                                    onCollapse = { onExpandChange(false) },
                                    onLoadMore = {
                                        viewModel.loadMoreRecommendations()
                                    },
                                    onArtistClick = onArtistClick,
                                    onWatchAsVideo = onWatchAsVideo,
                                    onAlbumClick = onAlbumClick,
                                    onOpenAlbum = onOpenAlbum
                                )
                            }
                            PlayerStyle.GESTURE -> {
                                GesturePlayerSheetContent(
                                    viewModel = viewModel,
                                    ambientBackground = ambientBackground,
                                    onCollapse = { onExpandChange(false) },
                                    onLoadMore = {
                                        viewModel.loadMoreRecommendations()
                                    },
                                    onArtistClick = onArtistClick,
                                    onWatchAsVideo = onWatchAsVideo,
                                    onAlbumClick = onAlbumClick,
                                    onOpenAlbum = onOpenAlbum
                                )
                            }
                            PlayerStyle.EDITORIAL -> {
                                EditorialPlayerSheetContent(
                                    viewModel = viewModel,
                                    ambientBackground = ambientBackground,
                                    onCollapse = { onExpandChange(false) },
                                    onLoadMore = {
                                        viewModel.loadMoreRecommendations()
                                    },
                                    onArtistClick = onArtistClick,
                                    onWatchAsVideo = onWatchAsVideo,
                                    onAlbumClick = onAlbumClick,
                                    onOpenAlbum = onOpenAlbum
                                )
                            }
                            PlayerStyle.POSTER -> {
                                PosterPlayerSheetContent(
                                    viewModel = viewModel,
                                    ambientBackground = ambientBackground,
                                    onCollapse = { onExpandChange(false) },
                                    onLoadMore = {
                                        viewModel.loadMoreRecommendations()
                                    },
                                    onArtistClick = onArtistClick,
                                    onWatchAsVideo = onWatchAsVideo,
                                    onAlbumClick = onAlbumClick,
                                    onOpenAlbum = onOpenAlbum
                                )
                            }
                            PlayerStyle.BENTO -> {
                                BentoPlayerSheetContent(
                                    viewModel = viewModel,
                                    ambientBackground = ambientBackground,
                                    onCollapse = { onExpandChange(false) },
                                    onLoadMore = {
                                        viewModel.loadMoreRecommendations()
                                    },
                                    onArtistClick = onArtistClick,
                                    onWatchAsVideo = onWatchAsVideo,
                                    onAlbumClick = onAlbumClick,
                                    onOpenAlbum = onOpenAlbum
                                )
                            }
                            PlayerStyle.STICKER -> {
                                StickerPlayerSheetContent(
                                    viewModel = viewModel,
                                    ambientBackground = ambientBackground,
                                    onCollapse = { onExpandChange(false) },
                                    onLoadMore = {
                                        viewModel.loadMoreRecommendations()
                                    },
                                    onArtistClick = onArtistClick,
                                    onWatchAsVideo = onWatchAsVideo,
                                    onAlbumClick = onAlbumClick,
                                    onOpenAlbum = onOpenAlbum
                                )
                            }
                            PlayerStyle.MORPH -> {
                                MorphPlayerSheetContent(
                                    viewModel = viewModel,
                                    ambientBackground = ambientBackground,
                                    onCollapse = { onExpandChange(false) },
                                    onLoadMore = {
                                        viewModel.loadMoreRecommendations()
                                    },
                                    onArtistClick = onArtistClick,
                                    onWatchAsVideo = onWatchAsVideo,
                                    onAlbumClick = onAlbumClick,
                                    onOpenAlbum = onOpenAlbum
                                )
                            }
                            PlayerStyle.DIAL -> {
                                DialPlayerSheetContent(
                                    viewModel = viewModel,
                                    ambientBackground = ambientBackground,
                                    onCollapse = { onExpandChange(false) },
                                    onLoadMore = {
                                        viewModel.loadMoreRecommendations()
                                    },
                                    onArtistClick = onArtistClick,
                                    onWatchAsVideo = onWatchAsVideo,
                                    onAlbumClick = onAlbumClick,
                                    onOpenAlbum = onOpenAlbum
                                )
                            }
                            PlayerStyle.HERO -> {
                                HeroPlayerSheetContent(
                                    viewModel = viewModel,
                                    ambientBackground = ambientBackground,
                                    onCollapse = { onExpandChange(false) },
                                    onLoadMore = {
                                        viewModel.loadMoreRecommendations()
                                    },
                                    onArtistClick = onArtistClick,
                                    onWatchAsVideo = onWatchAsVideo,
                                    onAlbumClick = onAlbumClick,
                                    onOpenAlbum = onOpenAlbum
                                )
                            }
                        }
                        }
                        }
                        }
                        if (playerFrame.kind == PlayerFrameKind.STAGE) {
                            PlayerCompanionPanel(
                                viewModel = viewModel,
                                onLoadMore = { viewModel.loadMoreRecommendations() },
                                ambientBackground = ambientBackground,
                                // The stage already keeps the start edge clear.
                                insets = WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Vertical + WindowInsetsSides.End
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        }
                        }
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = styleWheel.isOpen,
                            enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
                            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())
                        ) {
                            PlayerStyleWheel(
                                currentStyle = playerStyle,
                                controller = styleWheel,
                                onStyleSelected = onPlayerStyleChange,
                                onDismiss = { styleWheel.dismiss() }
                            )
                        }
                    }
                    }
                }
            }
        }
    }

}
