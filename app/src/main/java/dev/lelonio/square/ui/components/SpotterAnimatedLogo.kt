package dev.lelonio.square.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SpotterGreen = Color(0xFF05CA60)

/** The three supplied brand bars, animated directly on the screen without a black tile. */
@Composable
fun SpotterAnimatedLogo(modifier: Modifier = Modifier, size: Dp = 72.dp) {
    val motion = rememberInfiniteTransition(label = "spotter-mark")
    val first by motion.animateFloat(
        initialValue = 0.84f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, delayMillis = 0), RepeatMode.Reverse),
        label = "first-bar",
    )
    val second by motion.animateFloat(
        initialValue = 0.84f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, delayMillis = 180), RepeatMode.Reverse),
        label = "second-bar",
    )
    val third by motion.animateFloat(
        initialValue = 0.84f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, delayMillis = 360), RepeatMode.Reverse),
        label = "third-bar",
    )
    Canvas(modifier.size(size)) {
        val scale = this.size.minDimension / 512f
        drawBrandBar(139f, 240f, 157f, first, scale)
        drawBrandBar(222f, 169f, 174f, second, scale)
        drawBrandBar(306f, 115f, 162f, third, scale)
    }
}

private fun DrawScope.drawBrandBar(x: Float, y: Float, height: Float, level: Float, scale: Float) {
    val width = 67f * scale
    val barHeight = height * scale * level
    val top = (y + height * (1f - level)) * scale
    drawRoundRect(
        color = SpotterGreen,
        topLeft = Offset(x * scale, top),
        size = Size(width, barHeight),
        cornerRadius = CornerRadius(width / 2f, width / 2f),
    )
}

/** Startup screen while the saved session and audio service are restored. */
@Composable
fun SpotterStartupScreen() {
    val dots = rememberInfiniteTransition(label = "startup-dots")
    val dotAlphas = listOf(0, 180, 360).map { delay ->
        dots.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650, delayMillis = delay),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "startup-dot-$delay",
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        SpotterAnimatedLogo(size = 132.dp)
        Text(
            text = "Spotter",
            modifier = Modifier.padding(top = 20.dp),
            color = Color(0xFF111111),
            fontSize = 25.sp,
            lineHeight = 32.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        )
        Row(
            modifier = Modifier.padding(top = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            dotAlphas.forEach { alpha ->
                Box(
                    Modifier
                        .size(8.dp)
                        .background(SpotterGreen.copy(alpha = alpha.value), CircleShape),
                )
            }
        }
    }
}

/** Short branded transition shown after the app accepts a sign-in. */
@Composable
fun SpotterSignInSuccessScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090B09))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        SpotterAnimatedLogo(size = 112.dp)
        Text(
            text = "You're in",
            modifier = Modifier.padding(top = 18.dp),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        )
        Text(
            text = "Getting your music ready",
            modifier = Modifier.padding(top = 7.dp),
            color = Color(0xFFB7BDB8),
            fontSize = 14.sp,
        )
        androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.padding(top = 24.dp).size(22.dp),
            color = SpotterGreen,
            strokeWidth = 2.dp,
        )
    }
}
