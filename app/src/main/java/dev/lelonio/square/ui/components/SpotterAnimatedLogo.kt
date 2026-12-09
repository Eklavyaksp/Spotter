package dev.lelonio.square.ui.components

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.lelonio.square.R

/** Transparent red Spotter mark with a quiet, reduced-distraction breathing motion. */
@Composable
fun SpotterAnimatedLogo(modifier: Modifier = Modifier, size: Dp = 72.dp) {
    val motion = rememberInfiniteTransition(label = "spotter-red-mark")
    val scale by motion.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logo-breathe",
    )
    Image(
        painter = painterResource(R.drawable.spotter_header_mark),
        contentDescription = "Spotter",
        modifier = modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale },
    )
}
