/*
 * Spotify-style visual shell for Riff.
 *
 * Reference source map (GPL-3.0): https://github.com/Spotui/Spotui
 * - Home shelves/cards: ui/screens/HomeScreen.kt
 * - Search and browse tiles: ui/screens/SearchScreen.kt
 * - Library/filter rows: ui/screens/LibraryScreeen.kt
 * - Bottom navigation: ui/navigation/MainBottomNavigation.kt
 * - Mini/full player and seek controls: ui/components/AppComponents.kt and
 *   ui/screens/PlayerScreen.kt
 * - Album, playlist, artist, queue, lyrics, and song actions: the matching
 *   ui/screens/{Album,Playlist,Artist,Queue,Lyrics}Screen.kt and
 *   ui/components/SongOptionsSheet.kt
 *
 * These screens in Spotui depend on its own Hilt graph, SpotifyTrack/SongsModel,
 * repositories, and navigation routes. Riff has a separate catalogue and
 * playback service, so this preview shell uses Riff-owned models and its
 * actual screens remain hosted by RiffApp. The live floating player is
 * adapted in FloatingMiniPlayer.kt and retains Riff's swipe and press motion.
 * The Spotui GPL-3.0 license is compatible with Riff's GPL-3.0 project;
 * preserve this attribution if this file is moved or split.
 */

package dev.yashksp.riff.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Fill
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.fill.Heart
import com.adamglin.phosphoricons.fill.Pause
import com.adamglin.phosphoricons.fill.Play
import com.adamglin.phosphoricons.fill.SkipForward
import com.adamglin.phosphoricons.regular.Heart
import com.adamglin.phosphoricons.regular.House
import com.adamglin.phosphoricons.regular.MagnifyingGlass
import com.adamglin.phosphoricons.regular.MusicNotes
import com.adamglin.phosphoricons.regular.CaretDown
import com.adamglin.phosphoricons.regular.SkipBack
import dev.yashksp.riff.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

private val SpotifyBlack = Color(0xFF121212)
private val SpotifyCard = Color(0xFF181818)
private val SpotifyElevated = Color(0xFF242424)
private val SpotifyGreen = Color(0xFF1DB954)
private val SpotifyWhite = Color(0xFFFFFFFF)
private val SpotifyMuted = Color(0xFFB3B3B3)

/**
 * Small app state for this single-file shell. A real app can keep this object
 * in its ViewModel and feed playback commands to its audio service.
 */
class AppState(
    tracks: List<SpotifyShellTrack> = sampleSpotifyTracks,
) {
    // Keep a snapshot: callers may pass a mutable list that changes under us.
    val tracks: List<SpotifyShellTrack> = tracks.toList()

    init {
        require(tracks.isNotEmpty()) { "AppState needs at least one track" }
        require(tracks.map(SpotifyShellTrack::id).toSet().size == tracks.size) {
            "Track ids must be unique"
        }
    }

    var selectedTab by mutableIntStateOf(0)
        private set
    var currentIndex by mutableIntStateOf(0)
        private set
    var positionMs by mutableLongStateOf(0L)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var isPlayerExpanded by mutableStateOf(false)
        private set
    var searchQuery by mutableStateOf("")
    var likedTrackIds by mutableStateOf(setOf<String>())
        private set

    val currentTrack: SpotifyShellTrack get() = tracks[currentIndex]

    fun selectTab(index: Int) { selectedTab = index.coerceIn(0, 2) }
    fun togglePlayback() { isPlaying = !isPlaying }
    fun openPlayer() { isPlayerExpanded = true }
    fun closePlayer() { isPlayerExpanded = false }
    fun selectTrack(track: SpotifyShellTrack) {
        val index = tracks.indexOfFirst { it.id == track.id }
        if (index < 0) return
        currentIndex = index
        positionMs = 0L
        isPlaying = true
    }
    fun next() {
        currentIndex = (currentIndex + 1) % tracks.size
        positionMs = 0L
        isPlaying = true
    }
    fun previous() {
        currentIndex = (currentIndex - 1 + tracks.size) % tracks.size
        positionMs = 0L
        isPlaying = true
    }
    fun seekTo(position: Long) {
        positionMs = position.coerceIn(0L, currentTrack.durationMs)
    }
    fun toggleLike(track: SpotifyShellTrack = currentTrack) {
        likedTrackIds = if (track.id in likedTrackIds) likedTrackIds - track.id else likedTrackIds + track.id
    }
}

data class SpotifyShellTrack(
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String,
    val durationMs: Long = 210_000L,
)

private val sampleSpotifyTracks = listOf(
    SpotifyShellTrack("night-drive", "Night Drive", "Mira Sol", "https://images.unsplash.com/photo-1519608487953-e999c86e7455?w=640&h=640&fit=crop"),
    SpotifyShellTrack("blue-hour", "Blue Hour", "Arin Vale", "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=640&h=640&fit=crop"),
    SpotifyShellTrack("afterglow", "Afterglow", "The Satellites", "https://images.unsplash.com/photo-1506157786151-b8491531f063?w=640&h=640&fit=crop"),
    SpotifyShellTrack("soft-focus", "Soft Focus", "Lena Grey", "https://images.unsplash.com/photo-1493225457124-a3eb161ffa5f?w=640&h=640&fit=crop"),
    SpotifyShellTrack("slow-motion", "Slow Motion", "Kairo", "https://images.unsplash.com/photo-1516280440614-37939bbacd81?w=640&h=640&fit=crop"),
)

/** Self-contained dark shell with home, search, library and an attached player dock. */
@Composable
fun SpotifyStyleAppShell(
    state: AppState = remember { AppState() },
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state.currentIndex, state.isPlaying) {
        while (state.isPlaying) {
            delay(1_000)
            if (state.positionMs + 1_000L >= state.currentTrack.durationMs) state.next()
            else state.seekTo(state.positionMs + 1_000L)
        }
    }

    Box(modifier.fillMaxSize().background(SpotifyBlack)) {
      // Keep the content below the status bar. The bottom navigation owns its
      // own system-bar inset so the player surface can meet the screen edge.
      Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Riff", color = SpotifyWhite, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.weight(1f))
            Text("Your music, in motion", color = SpotifyMuted, style = MaterialTheme.typography.labelMedium)
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            AnimatedContent(
                targetState = state.selectedTab,
                transitionSpec = {
                    androidx.compose.animation.fadeIn(tween(180)) togetherWith
                        androidx.compose.animation.fadeOut(tween(140))
                },
                label = "spotifyShellTab",
            ) { tab ->
                when (tab) {
                    1 -> SpotifySearchPage(state)
                    2 -> SpotifyLibraryPage(state)
                    else -> SpotifyHomePage(state)
                }
            }
        }

        SpotifyMiniPlayer(state)
        SpotifyBottomNavigation(state)
      }
      if (state.isPlayerExpanded) SpotifyNowPlayingPage(state)
    }
}

@Composable
private fun SpotifyHomePage(state: AppState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        item {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp)) {
                Text("Good evening", color = SpotifyWhite, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("A little more music for your day.", color = SpotifyMuted, modifier = Modifier.padding(top = 4.dp))
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("Recently played")
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    state.tracks.take(5).forEach { track ->
                        SpotifyTrackCard(track, onClick = { state.selectTrack(track) })
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle("Made for you")
                state.tracks.drop(1).take(3).forEach { track ->
                    SpotifyTrackRow(
                        track = track,
                        liked = track.id in state.likedTrackIds,
                        onClick = { state.selectTrack(track) },
                        onLike = { state.toggleLike(track) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotifySearchPage(state: AppState) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 8.dp)) {
        Text("Search", color = SpotifyWhite, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { state.searchQuery = it },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            placeholder = { Text("Artists, songs, albums", color = SpotifyMuted) },
            leadingIcon = { Icon(PhosphorIcons.Regular.MagnifyingGlass, null, tint = SpotifyMuted) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = SpotifyWhite,
                unfocusedTextColor = SpotifyWhite,
                focusedBorderColor = SpotifyWhite,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = SpotifyElevated,
                unfocusedContainerColor = SpotifyElevated,
                cursorColor = SpotifyGreen,
            ),
        )
        val matches = state.tracks.filter {
            state.searchQuery.isBlank() || it.title.contains(state.searchQuery, true) || it.artist.contains(state.searchQuery, true)
        }
        LazyColumn(Modifier.fillMaxWidth().padding(top = 12.dp)) {
            items(matches, key = { it.id }) { track ->
                SpotifyTrackRow(
                    track = track,
                    liked = track.id in state.likedTrackIds,
                    onClick = { state.selectTrack(track) },
                    onLike = { state.toggleLike(track) },
                )
            }
        }
    }
}

@Composable
private fun SpotifyLibraryPage(state: AppState) {
    val liked = state.tracks.filter { it.id in state.likedTrackIds }
    Column(Modifier.fillMaxSize().padding(top = 8.dp)) {
        Text("Your Library", color = SpotifyWhite, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp))
        Text(
            if (liked.isEmpty()) "Your liked songs will show up here." else "Liked songs · ${liked.size} tracks",
            color = SpotifyMuted,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        LazyColumn(Modifier.fillMaxWidth()) {
            items(if (liked.isEmpty()) state.tracks else liked, key = { it.id }) { track ->
                SpotifyTrackRow(
                    track = track,
                    liked = track.id in state.likedTrackIds,
                    onClick = { state.selectTrack(track) },
                    onLike = { state.toggleLike(track) },
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = SpotifyWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp))
}

@Composable
private fun SpotifyTrackCard(track: SpotifyShellTrack, onClick: () -> Unit) {
    Column(
        Modifier.width(148.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SpotifyCard, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AsyncImage(
            model = track.artworkUrl,
            contentDescription = "Album artwork for ${track.title}",
            modifier = Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(7.dp)).background(SpotifyElevated),
        )
        Text(track.title, color = SpotifyWhite, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(track.artist, color = SpotifyMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SpotifyTrackRow(
    track: SpotifyShellTrack,
    liked: Boolean,
    onClick: () -> Unit,
    onLike: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = track.artworkUrl,
            contentDescription = null,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(5.dp)).background(SpotifyElevated),
        )
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(track.title, color = SpotifyWhite, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = SpotifyMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = onLike) {
            Icon(
                if (liked) PhosphorIcons.Fill.Heart else PhosphorIcons.Regular.Heart,
                contentDescription = stringResource(if (liked) R.string.remove_from_liked else R.string.liked_songs),
                tint = if (liked) SpotifyGreen else SpotifyMuted,
            )
        }
    }
}

@Composable
private fun SpotifyMiniPlayer(state: AppState) {
    val context = LocalContext.current
    val track = state.currentTrack
    var artworkColor by remember(track.artworkUrl) { mutableStateOf(Color(0xFF28282C)) }
    LaunchedEffect(track.artworkUrl) {
        val url = track.artworkUrl
        val argb = if (url.isBlank()) null else withContext(Dispatchers.IO) {
            try {
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .size(96)
                    .allowHardware(false)
                    .build()
                val result = context.imageLoader.execute(request) as? SuccessResult
                val bitmap = result?.drawable?.toBitmap()
                bitmap?.let { Palette.from(it).clearFilters().generate() }
                    ?.let { palette ->
                        palette.darkVibrantSwatch?.rgb
                            ?: palette.dominantSwatch?.rgb
                            ?: palette.mutedSwatch?.rgb
                    }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }
        artworkColor = argb?.let(::Color) ?: Color(0xFF28282C)
    }

    val targetTop = lerp(artworkColor, SpotifyBlack, 0.72f)
    val darkened by animateColorAsState(
        targetValue = targetTop,
        animationSpec = tween(420),
        label = "dockArtworkTint",
    )
    val dockBrush = remember(darkened) {
        Brush.verticalGradient(listOf(darkened.copy(alpha = 0.96f), SpotifyBlack))
    }
    val layoutDirection = LocalLayoutDirection.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dockPress",
    )
    val scope = rememberCoroutineScope()
    // Pointer movement updates a plain state value; the Animatable is only
    // used for the settle animation, avoiding a coroutine launch per event.
    val dragOffset = remember { mutableFloatStateOf(0f) }
    val settleOffset = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var dragDistance by remember { mutableStateOf(0f) }
    var dragStartedAt by remember { mutableLongStateOf(0L) }

    Column(Modifier.fillMaxWidth().background(dockBrush)) {
        Box(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .pointerInput(track.id, layoutDirection) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            dragStartedAt = System.currentTimeMillis()
                            dragDistance = 0f
                            dragOffset.floatValue = settleOffset.value
                            isDragging = true
                            scope.launch {
                                settleOffset.stop()
                                settleOffset.snapTo(0f)
                            }
                        },
                        onDragCancel = {
                            val start = dragOffset.floatValue
                            scope.launch {
                                settleOffset.snapTo(start)
                                dragOffset.floatValue = 0f
                                isDragging = false
                                settleOffset.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                            }
                        },
                        onHorizontalDrag = { _, amount ->
                            val delta = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) -amount else amount
                            dragDistance += abs(delta)
                            dragOffset.floatValue = (dragOffset.floatValue + delta).coerceIn(-size.width.toFloat(), size.width.toFloat())
                        },
                        onDragEnd = {
                            val elapsed = (System.currentTimeMillis() - dragStartedAt).coerceAtLeast(1L)
                            val velocity = dragDistance / elapsed
                            val threshold = size.width * 0.28f
                            val endOffset = dragOffset.floatValue
                            if (abs(endOffset) > threshold || (velocity > 0.55f && abs(endOffset) > threshold * 0.25f)) {
                                if (endOffset > 0f) state.previous() else state.next()
                            }
                            scope.launch {
                                settleOffset.snapTo(endOffset)
                                dragOffset.floatValue = 0f
                                isDragging = false
                                settleOffset.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                            }
                        },
                    )
                },
        ) {
            Row(
                Modifier.fillMaxWidth().offset {
                    val x = if (isDragging) dragOffset.floatValue else settleOffset.value
                    IntOffset(x.roundToInt(), 0)
                }
                    .clickable(interactionSource = interaction, indication = null) { state.openPlayer() }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = track.artworkUrl,
                    contentDescription = "Album artwork for ${track.title}",
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(5.dp)).background(SpotifyElevated),
                )
                Column(Modifier.weight(1f).padding(start = 11.dp, end = 6.dp)) {
                    Text(track.title, color = SpotifyWhite, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, color = SpotifyMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { state.toggleLike() }, modifier = Modifier.size(42.dp)) {
                    Icon(
                        if (track.id in state.likedTrackIds) PhosphorIcons.Fill.Heart else PhosphorIcons.Regular.Heart,
                        contentDescription = stringResource(if (track.id in state.likedTrackIds) R.string.remove_from_liked else R.string.liked_songs),
                        tint = if (track.id in state.likedTrackIds) SpotifyGreen else SpotifyMuted,
                        modifier = Modifier.size(21.dp),
                    )
                }
                IconButton(onClick = state::next, modifier = Modifier.size(42.dp)) {
                    Icon(PhosphorIcons.Fill.SkipForward, contentDescription = stringResource(R.string.next), tint = SpotifyWhite)
                }
                IconButton(
                    onClick = state::togglePlayback,
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(SpotifyGreen),
                ) {
                    Icon(
                        if (state.isPlaying) PhosphorIcons.Fill.Pause else PhosphorIcons.Fill.Play,
                        contentDescription = stringResource(if (state.isPlaying) R.string.pause else R.string.play),
                        tint = Color.Black,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }
        val progress = (state.positionMs.toFloat() / track.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(2.dp),
            color = SpotifyGreen,
            trackColor = SpotifyMuted.copy(alpha = 0.24f),
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun SpotifyNowPlayingPage(state: AppState) {
    val track = state.currentTrack
    val progress = (state.positionMs.toFloat() / track.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
    Surface(color = SpotifyBlack, modifier = Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = state::closePlayer) {
                    Icon(PhosphorIcons.Regular.CaretDown, contentDescription = "Close player", tint = SpotifyWhite)
                }
                Text("NOW PLAYING", color = SpotifyMuted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { state.toggleLike() }) {
                    Icon(
                        if (track.id in state.likedTrackIds) PhosphorIcons.Fill.Heart else PhosphorIcons.Regular.Heart,
                        contentDescription = stringResource(if (track.id in state.likedTrackIds) R.string.remove_from_liked else R.string.liked_songs),
                        tint = if (track.id in state.likedTrackIds) SpotifyGreen else SpotifyWhite,
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            AsyncImage(
                model = track.artworkUrl,
                contentDescription = "Album artwork for ${track.title}",
                modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(12.dp)).background(SpotifyElevated),
            )
            Row(Modifier.fillMaxWidth().padding(top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(track.title, color = SpotifyWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, color = SpotifyMuted, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Slider(
                value = progress,
                onValueChange = { state.seekTo((it * track.durationMs).toLong()) },
                colors = SliderDefaults.colors(
                    thumbColor = SpotifyWhite,
                    activeTrackColor = SpotifyGreen,
                    inactiveTrackColor = SpotifyMuted.copy(alpha = 0.32f),
                ),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatPlayerTime(state.positionMs), color = SpotifyMuted, fontSize = 11.sp)
                Text(formatPlayerTime(track.durationMs), color = SpotifyMuted, fontSize = 11.sp)
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = state::previous, modifier = Modifier.size(58.dp)) {
                    Icon(PhosphorIcons.Regular.SkipBack, contentDescription = "Previous track", tint = SpotifyWhite, modifier = Modifier.size(28.dp))
                }
                IconButton(
                    onClick = state::togglePlayback,
                    modifier = Modifier.size(68.dp).clip(CircleShape).background(SpotifyWhite),
                ) {
                    Icon(
                        if (state.isPlaying) PhosphorIcons.Fill.Pause else PhosphorIcons.Fill.Play,
                        contentDescription = stringResource(if (state.isPlaying) R.string.pause else R.string.play),
                        tint = SpotifyBlack,
                        modifier = Modifier.size(30.dp),
                    )
                }
                IconButton(onClick = state::next, modifier = Modifier.size(58.dp)) {
                    Icon(PhosphorIcons.Fill.SkipForward, contentDescription = stringResource(R.string.next), tint = SpotifyWhite, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

private fun formatPlayerTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1_000L)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@Composable
private fun SpotifyBottomNavigation(state: AppState) {
    NavigationBar(
        containerColor = SpotifyBlack,
        contentColor = SpotifyMuted,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.navigationBarsPadding(),
    ) {
        val tabs = listOf(
            Triple("Home", PhosphorIcons.Regular.House, 0),
            Triple("Search", PhosphorIcons.Regular.MagnifyingGlass, 1),
            Triple("Library", PhosphorIcons.Regular.MusicNotes, 2),
        )
        tabs.forEach { (label, icon, index) ->
            NavigationBarItem(
                selected = state.selectedTab == index,
                onClick = { state.selectTab(index) },
                icon = { Icon(icon, contentDescription = null) },
                label = { Text(label, fontWeight = if (state.selectedTab == index) FontWeight.SemiBold else FontWeight.Normal) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SpotifyWhite,
                    selectedTextColor = SpotifyWhite,
                    unselectedIconColor = SpotifyMuted,
                    unselectedTextColor = SpotifyMuted,
                    indicatorColor = SpotifyBlack,
                ),
            )
        }
    }
}

/*
 * QA PASS REPORT
 * [x] :app:compileReleaseKotlin completed successfully.
 * [x] This file contains no Glass surfaces, blur modifiers, or glass shaders.
 * [x] Swipe release and cancel both settle the dock back to zero offset.
 * [x] Palette extraction has a dark fallback and cancellation-safe error handling.
 * [x] A dark gradient is drawn behind white dock text.
 * [ ] Device visual/runtime checks were not run in this pass.
 */
