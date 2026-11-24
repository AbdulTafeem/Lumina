package com.ivor.ivormusic.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivor.ivormusic.data.Song
import com.ivor.ivormusic.data.ThemePreferences
import com.ivor.ivormusic.data.UserGender
import com.ivor.ivormusic.ui.components.VideoThumbnail
import com.ivor.ivormusic.ui.theme.HelloKittyBowEmblem
import com.ivor.ivormusic.ui.theme.HelloKittyPinkPrimary
import com.ivor.ivormusic.ui.theme.HelloKittyRibbonRed
import com.ivor.ivormusic.util.rememberKodaHaptics
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class SpatialMixDeckEntry(
    val title: String,
    val tracks: List<Song>,
    val primaryGlass: Color,
    val secondaryGlass: Color,
    val ctaColor: Color,
    val badgeTag: String,
)

private fun Modifier.editorialTactilePress(
    scaleDown: Float = 0.965f,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptics = rememberKodaHaptics()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 460f),
        label = "editorial_tactile_scale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(interactionSource = interactionSource, indication = null) {
            haptics.subtle()
            onClick()
        }
}

@Composable
internal fun EditorialSpatialMixDeck(
    songs: List<Song>,
    likedSongs: List<Song>,
    recentlyPlayed: List<Song>,
    discoverySongs: List<Song>,
    isDarkMode: Boolean,
    onPlaySongs: (List<Song>, Song?) -> Unit,
) {
    val context = LocalContext.current
    val themePrefs = remember(context) { ThemePreferences(context) }
    val gender by themePrefs.userGender.collectAsState()
    val helloKittyActive by themePrefs.helloKittyMode.collectAsState()
    val isCuteKitty = gender == UserGender.FEMALE && helloKittyActive

    // Rich Colored Liquid Glass palettes designed around human visual hierarchy & warmth
    val mixes = remember(songs, likedSongs, recentlyPlayed, discoverySongs, isCuteKitty) {
        buildList {
            val primaryPool = (recentlyPlayed.take(6) + songs.take(10)).distinctBy { it.id }
            if (primaryPool.isNotEmpty()) {
                add(
                    SpatialMixDeckEntry(
                        title = if (isCuteKitty) "Kitty Spatial Mix" else "Your Spatial Mix",
                        tracks = primaryPool,
                        primaryGlass = if (isCuteKitty) Color(0xFFFF6B9D) else Color(0xFFFF6B4A),
                        secondaryGlass = if (isCuteKitty) Color(0xFFFFA8C8) else Color(0xFFFFB36B),
                        ctaColor = if (isCuteKitty) HelloKittyRibbonRed else Color(0xFFE04826),
                        badgeTag = if (isCuteKitty) "Cute Lossless · Ready" else "Lossless · Ready",
                    )
                )
            }
            if (discoverySongs.isNotEmpty()) {
                add(
                    SpatialMixDeckEntry(
                        title = if (isCuteKitty) "Sakura Discovery" else "Discovery Mix",
                        tracks = discoverySongs.take(15),
                        primaryGlass = if (isCuteKitty) Color(0xFFEC4899) else Color(0xFF3B82F6),
                        secondaryGlass = if (isCuteKitty) Color(0xFFF472B6) else Color(0xFF8B5CF6),
                        ctaColor = if (isCuteKitty) Color(0xFFDB2777) else Color(0xFF2563EB),
                        badgeTag = "Curated For You",
                    )
                )
            }
            if (likedSongs.isNotEmpty()) {
                add(
                    SpatialMixDeckEntry(
                        title = if (isCuteKitty) "Sweet Favorites" else "Liked Essentials",
                        tracks = likedSongs.take(15),
                        primaryGlass = Color(0xFFF43F5E),
                        secondaryGlass = Color(0xFFFB7185),
                        ctaColor = Color(0xFFE11D48),
                        badgeTag = "${likedSongs.size} Favorites",
                    )
                )
            }
            if (recentlyPlayed.size >= 2) {
                add(
                    SpatialMixDeckEntry(
                        title = "Heavy Rotation",
                        tracks = recentlyPlayed.take(15),
                        primaryGlass = if (isCuteKitty) Color(0xFFD946EF) else Color(0xFF10B981),
                        secondaryGlass = if (isCuteKitty) Color(0xFFF472B6) else Color(0xFF06B6D4),
                        ctaColor = if (isCuteKitty) Color(0xFFC026D3) else Color(0xFF059669),
                        badgeTag = "Recent Sessions",
                    )
                )
            }
        }
    }

    if (mixes.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { mixes.size })
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "editorial_vinyl_spin")
    val vinylAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "editorial_vinyl_angle",
    )
    val bowWiggle by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "kitty_bow_wiggle",
    )

    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        pageSpacing = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 6.dp),
    ) { page ->
        val mix = mixes[page]
        val featured = mix.tracks.first()

        val artistsLine = remember(mix.tracks) {
            mix.tracks
                .flatMap { it.artist.split(",", "&", "feat.", "ft.") }
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.equals("Unknown Artist", ignoreCase = true) }
                .distinctBy { it.lowercase() }
                .take(3)
                .joinToString(", ")
                .ifBlank { featured.artist }
        }

        val cardShape = RoundedCornerShape(28.dp)
        // Specular top-to-bottom Colored Liquid Glass Rim
        val rimBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (isDarkMode) 0.34f else 0.85f),
                mix.primaryGlass.copy(alpha = 0.32f),
            )
        )

        // Multi-layered rich colored glass fill (never plain flat white)
        val coloredGlassFill = if (isDarkMode) {
            Brush.linearGradient(
                0.0f to mix.primaryGlass.copy(alpha = 0.38f),
                0.52f to Color(0xFF191820).copy(alpha = 0.88f),
                1.0f to mix.secondaryGlass.copy(alpha = 0.32f),
            )
        } else {
            Brush.linearGradient(
                0.0f to mix.primaryGlass.copy(alpha = 0.26f),
                0.50f to Color(0xFFFFFBF8).copy(alpha = 0.86f),
                1.0f to mix.secondaryGlass.copy(alpha = 0.24f),
            )
        }

        val titleColor = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1B1918)
        val subColor = if (isDarkMode) Color.White.copy(alpha = 0.78f) else Color(0xFF4F4A46)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = cardShape,
                    ambientColor = mix.primaryGlass.copy(alpha = 0.24f),
                    spotColor = mix.ctaColor.copy(alpha = 0.28f),
                )
                .clip(cardShape)
                .background(coloredGlassFill)
                .border(1.dp, rimBrush, cardShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(mix.ctaColor.copy(alpha = if (isDarkMode) 0.28f else 0.15f))
                                .border(0.6.dp, mix.ctaColor.copy(alpha = 0.35f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(mix.ctaColor)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isCuteKitty) "KITTY SPATIAL ${page + 1} / ${mixes.size}" else "SPATIAL MIX ${page + 1} / ${mixes.size}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.85.sp,
                                color = if (isDarkMode) Color.White else mix.ctaColor,
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = mix.title,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.45).sp,
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Spacer(Modifier.height(2.dp))

                        Text(
                            text = artistsLine,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = subColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                                        if (isCuteKitty) {
                        com.ivor.ivormusic.ui.theme.PeekingHelloKittyBadge(badgeSize = 48.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                                        if (isCuteKitty) {
                        com.ivor.ivormusic.ui.theme.PeekingHelloKittyBadge(badgeSize = 46.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                    // High-Contrast Fitts's Law Play CTA
                    Box(contentAlignment = Alignment.TopEnd) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .shadow(8.dp, CircleShape, spotColor = mix.ctaColor.copy(alpha = 0.50f))
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(mix.ctaColor, mix.primaryGlass)
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                .editorialTactilePress(scaleDown = 0.91f) {
                                    onPlaySongs(mix.tracks, featured)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play ${mix.title}",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }

                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    EditorialScallopedVinyl(
                        featuredSong = featured,
                        accentColor = mix.ctaColor,
                        secondaryColor = mix.secondaryGlass,
                        isDarkMode = isDarkMode,
                        isCuteKitty = isCuteKitty,
                        rotationDegrees = if (page == pagerState.currentPage) vinylAngle else 0f,
                        size = 86.dp,
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Tinted Inner Glass Featured Track Capsule
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (isDarkMode) Color.White.copy(alpha = 0.09f)
                                    else Color.White.copy(alpha = 0.68f)
                                )
                                .border(
                                    0.85.dp,
                                    Color.White.copy(alpha = if (isDarkMode) 0.18f else 0.85f),
                                    RoundedCornerShape(18.dp),
                                )
                                .editorialTactilePress(scaleDown = 0.97f) {
                                    onPlaySongs(mix.tracks, featured)
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = if (isCuteKitty) "CUTE FEATURED TRACK" else "FEATURED TRACK",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.85.sp,
                                color = subColor,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = featured.title,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = mix.badgeTag,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) mix.secondaryGlass else mix.ctaColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                mixes.indices.forEach { idx ->
                                    val selected = idx == pagerState.currentPage
                                    Box(
                                        modifier = Modifier
                                            .height(5.dp)
                                            .width(if (selected) 20.dp else 5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) mix.ctaColor
                                                else titleColor.copy(alpha = 0.25f)
                                            )
                                    )
                                }
                            }

                            if (mixes.size > 1) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    EditorialChevronButton(
                                        icon = Icons.Rounded.ChevronLeft,
                                        contentDescription = "Previous Mix",
                                        accentColor = mix.ctaColor,
                                        isDarkMode = isDarkMode,
                                        onClick = {
                                            val prev = (pagerState.currentPage - 1 + mixes.size) % mixes.size
                                            scope.launch { pagerState.animateScrollToPage(prev) }
                                        },
                                    )
                                    EditorialChevronButton(
                                        icon = Icons.Rounded.ChevronRight,
                                        contentDescription = "Next Mix",
                                        accentColor = mix.ctaColor,
                                        isDarkMode = isDarkMode,
                                        onClick = {
                                            val next = (pagerState.currentPage + 1) % mixes.size
                                            scope.launch { pagerState.animateScrollToPage(next) }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialChevronButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    accentColor: Color,
    isDarkMode: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (isDarkMode) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.72f)
    val tint = if (isDarkMode) Color.White else accentColor
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(bg)
            .border(0.7.dp, Color.White.copy(alpha = if (isDarkMode) 0.22f else 0.85f), CircleShape)
            .editorialTactilePress(scaleDown = 0.90f, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun EditorialScallopedVinyl(
    featuredSong: Song,
    accentColor: Color,
    secondaryColor: Color,
    isDarkMode: Boolean,
    isCuteKitty: Boolean,
    rotationDegrees: Float,
    size: Dp,
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = rotationDegrees },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val radius = this.size.minDimension / 2f

                drawCircle(
                    brush = Brush.linearGradient(
                        listOf(accentColor.copy(alpha = 0.34f), secondaryColor.copy(alpha = 0.28f))
                    ),
                    radius = radius,
                    center = Offset(cx, cy),
                )

                val grooveColor = if (isDarkMode) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.65f)
                drawCircle(color = grooveColor, radius = radius * 0.96f, style = Stroke(width = 1.2.dp.toPx()))
                drawCircle(color = grooveColor, radius = radius * 0.76f, style = Stroke(width = 0.85.dp.toPx()))
                drawCircle(color = grooveColor, radius = radius * 0.58f, style = Stroke(width = 0.85.dp.toPx()))

                val path = Path()
                val points = 12
                val outerR = radius * 0.44f
                val innerR = radius * 0.35f
                for (i in 0..(points * 2)) {
                    val angle = (i * PI / points) - (PI / 2.0)
                    val r = if (i % 2 == 0) outerR else innerR
                    val px = cx + (cos(angle) * r).toFloat()
                    val py = cy + (sin(angle) * r).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path = path, color = accentColor)
            }

            Box(
                modifier = Modifier
                    .size(size * 0.34f)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center,
            ) {
                VideoThumbnail(
                    thumbnailUrl = featuredSong.albumArtUri?.toString() ?: featuredSong.thumbnailUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    indicatorSize = 12.dp,
                    emptyIcon = Icons.Rounded.MusicNote,
                    placeholderColor = accentColor,
                )
            }
        }


    }
}