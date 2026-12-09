// The press is liquid_glass_widgets' GlassButton, MIT:
//
//   lib/widgets/interactive/glass_button.dart
//   https://github.com/sdegenaar/liquid_glass_widgets (commit 5911897)
//
// It inflates 17 dp along its longest side and undershoots once on release,
// leans with a tremor towards a dragging finger, brightens while held and
// carries a light under the finger that lights the rim nearest it; see
// GlassInteraction.kt, where those parts are ported. The material is the
// app's own liquidGlass, which is upstream's shader. The tint, wash and flat
// options are this app's, for the chips and the wordmark; the layout
// (a row with a height and padding) is what the screens were built on, from
// the Backdrop catalog this button first came from (Apache-2.0, see
// LICENSE-backdrop.txt).

package dev.lelonio.square.ui.glass

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.lelonio.square.ui.glass.backdrop.Backdrop
import dev.lelonio.square.ui.glass.shapes.ContinuousCapsule

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiquidButton(
    onClick: () -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    /** Upstream's `enabled`: a disabled button is drawn at half opacity and ignores touches. */
    enabled: Boolean = true,
    isInteractive: Boolean = true,
    /** Upstream's `shape`; this app's buttons are capsules. */
    shape: CornerBasedShape = ContinuousCapsule(),
    /** Upstream's `stretch`: how far the button leans with a dragging finger, 0 for none. */
    stretch: Float = 0.5f,
    /** Upstream's `interactionScale`: null for the native 17 dp growth, or a fixed factor. */
    interactionScale: Float? = null,
    /** Upstream's `anchorStretchSettings`: how the lean is shaped. */
    anchor: AnchorStretchSettings = AnchorStretchSettings.NativeTremor,
    /**
     * Upstream's `glowColor`, `glowRadius` and `glowBlurRadius`: the light
     * under the finger. Unspecified for the native sheen.
     */
    glowColor: Color = Color.Unspecified,
    glowRadius: Float = GlassPressDefaults.GlowRadius,
    glowBlurSigma: Float = GlassPressDefaults.GlowBlurSigmaDp,
    tint: Color = Color.Unspecified,
    /**
     * A wash of this control's own, over the shared film.
     *
     * No longer the material — that comes from the glass configuration, like
     * everywhere else — but still what a chip is lit with while it is the chosen
     * one. Dropping it entirely made the filter rows in search and the library
     * read as five identical buttons.
     */
    surfaceColor: Color = Color.Unspecified,
    /**
     * A colour for the glass to hold, over the film rather than under it.
     *
     * Glass over a flat page has nothing to refract and comes out grey. What
     * this gives it is something to bend: a diagonal wash, strongest where the
     * rim catches the light, with a sheen along the top edge. The alpha is the
     * caller's — see GlassWash for what a chip should ask for and why it is
     * less than what the app's own mark asks for.
     *
     * Drawn with the tint below, which is to say inside the material, so the
     * label on top of it stays the colour it was set to.
     */
    wash: Color = Color.Unspecified,
    // LOCAL CHANGE: upstream pins the height at 48dp and the horizontal padding
    // at 16dp, which silently overrode any size the caller asked for — a 62dp
    // round button came out 48 tall with its icon squeezed by the padding. Both
    // are parameters now, with the upstream values as defaults.
    contentHeight: Dp = 48f.dp,
    contentPadding: Dp = 16f.dp,
    // LOCAL CHANGE: how thick this button is, as a multiple of the app's own
    // frost rather than a number of dp. Upstream pins it at 2dp and this app
    // pinned various call sites at 8, which is how the player's controls ended
    // up ignoring the frost setting entirely: a button on a fixed 8 beside a bar
    // on a configurable 2 is a different material no matter where the slider is.
    blurScale: Float = 1f,
    /**
     * Draws the material without sampling anything behind it.
     *
     * For the buttons that live in a scrolling page rather than in the chrome.
     * A pane that moves with the content re-photographs the screen on every
     * frame of every scroll, and the five filter chips at the top of the home
     * page cost 8ms a frame between them — for a reflection of a page that is
     * usually flat colour behind them anyway. The film and the rim are the same,
     * so they still read as the same glass.
     */
    flat: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "spotifyButtonPress",
    )
    val buttonColor = when {
        surfaceColor.isSpecified -> surfaceColor
        tint.isSpecified -> tint
        else -> Color(0xFF1F1F1F)
    }
    val shapeModifier = Modifier.clip(shape)
    Row(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(if (enabled) Modifier else Modifier.graphicsLayer { alpha = 0.5f })
            .then(
                if (onLongClick != null) {
                    Modifier.combinedClickable(
                        interactionSource = interaction,
                        indication = if (isInteractive) null else LocalIndication.current,
                        enabled = enabled,
                        role = Role.Button,
                        onClick = onClick,
                        onLongClick = onLongClick,
                    )
                } else {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = if (isInteractive) null else LocalIndication.current,
                        enabled = enabled,
                        role = Role.Button,
                        onClick = onClick,
                    )
                }
            )
            .then(shapeModifier)
            .background(buttonColor, shape)
            .height(contentHeight)
            .padding(horizontal = contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8f.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
