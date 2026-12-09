package dev.lelonio.square.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.lelonio.square.ui.glass.backdrop.Backdrop

/**
 * An opaque dark surface. The legacy name is kept for compatibility with screen call sites.
 *
 * Existing screens still pass their backdrop and blur preferences; those values
 * are intentionally ignored so every page uses the same Spotify-dark palette.
 */
/**
 * Whether panes refresh what they are reflecting, or hold the last look at it.
 *
 * False while the player is in motion. A pane's blur and lens are RuntimeShaders
 * sampling a recorded layer, and during the expansion that layer changes every
 * frame — several full-screen shader passes per frame, which is most of what
 * made the animation stutter.
 *
 * It used to mean "no glass at all", and the pane fell back to a plain film for
 * the length of the travel. That saved the same work and cost a visible one:
 * this is the only surface in the player that answers the flag, so the title
 * capsule alone arrived as a flat grey patch among panes of glass and turned
 * into glass a frame after the player stopped. Holding the recording gets the
 * saving without the change of material — what is behind the player barely
 * moves anyway, being the artwork it is opening over.
 */
val LocalGlassEnabled = androidx.compose.runtime.staticCompositionLocalOf { true }

/**
 * Whether the player is standing still.
 *
 * False for the frames of an opening or a closing, and read by the two things
 * in the player that are video: a TextureView inside a layer that is being
 * scaled and faded has its surface detached and re-attached around the change,
 * and draws black for the length of the travel — a black rectangle sliding down
 * the screen, and the last thing to go.
 *
 * Kept apart from [LocalGlassEnabled], which the sheet used to answer this
 * question with. That one carries the listener's glass setting as well, so a
 * player with the glass turned off had no moving cover either — two unrelated
 * things behind one flag.
 */
val LocalPlayerSettled = androidx.compose.runtime.staticCompositionLocalOf { true }

@Composable
fun GlassSurface(
    backdrop: Backdrop,
    shape: Shape,
    modifier: Modifier = Modifier,
    /** Legacy parameter; retained for source compatibility. */
    blurScale: Float = 1f,
    /** Optional surface color for selected/active surfaces. */
    surfaceColor: Color = Color.Unspecified,
    /** Legacy parameter; retained for source compatibility. */
    minBlurDp: Float = 0f,
    content: @Composable () -> Unit,
) {
    // Keep the legacy API so screen call sites remain compatible.
    Box(
        modifier
            .clip(shape)
            .background(if (surfaceColor.isSpecified) surfaceColor else Color(0xFF181818)),
    ) {
        content()
    }
}

/**
 * The rim every surface in this app is lit with.
 *
 * The bottom bar picked this when it arrived and everything else kept the
 * library's brighter default, which is why the player read as a different
 * material even once the rest of the recipe was shared.
 */
internal const val BarHighlightAlpha = 0.3f

/** Spotify's dark card surface. */
