package dev.lelonio.square.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
