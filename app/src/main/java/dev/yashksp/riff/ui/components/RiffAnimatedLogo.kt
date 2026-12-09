package dev.yashksp.riff.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.yashksp.riff.R

/** Transparent red Riff mark with a quiet, reduced-distraction breathing motion. */
@Composable
fun RiffAnimatedLogo(modifier: Modifier = Modifier, size: Dp = 72.dp) {
    val motion = rememberInfiniteTransition(label = "riff-red-mark")
    val scale by motion.animateFloat(
        initialValue = 0.975f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logo-breathe",
    )
    val drift by motion.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logo-drift",
    )
    Image(
        painter = painterResource(R.drawable.riff_logo),
        contentDescription = "Riff",
        modifier = modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale; translationY = drift },
    )
}
