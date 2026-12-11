package dev.yashksp.riff.ui.fx

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.math.sin
import kotlin.random.Random

private data class Flake(val x: Float, val y: Float, val speed: Float, val drift: Float, val type: Int, val phase: Float)

@Composable
fun PixelSnowBackground(isSnowEnabled: Boolean, modifier: Modifier = Modifier, color: Color = Color.White, density: Int = 120, speedMultiplier: Float = 1f, wind: Float = 0.2f, pixelSize: Float = 4f) {
    if (!isSnowEnabled) return
    val flakes = remember(density) { val random = Random(91); List(density.coerceIn(0, 200)) { Flake(random.nextFloat(), random.nextFloat(), .5f + random.nextFloat(), random.nextFloat() * 2f - 1f, random.nextInt(1, 4), random.nextFloat() * 6.283185f) } }
    val transition = rememberInfiniteTransition(label = "pixelSnow")
    val time = transition.animateFloat(0f, 1000f, infiniteRepeatable(tween(100000, easing = LinearEasing)), label = "snowTime")
    Canvas(modifier.fillMaxSize()) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val pixel = pixelSize.coerceAtLeast(1f)
        val t = time.value
        flakes.forEach { f ->
            val x = ((f.x * size.width + sin(t * .5f + f.phase) * 20f * f.drift + t * wind * speedMultiplier) % size.width + size.width) % size.width
            val y = ((f.y * size.height + t * f.speed * 15f * speedMultiplier) % (size.height + 20f)) - 10f
            val sx = kotlin.math.floor(x / pixel) * pixel
            val sy = kotlin.math.floor(y / pixel) * pixel
            val ink = color.copy(alpha = (.15f + .35f * ((sin(t * 2f + f.phase) + 1f) / 2f)).coerceIn(0f, 1f))
            fun dot(dx: Int, dy: Int) { drawRect(ink, Offset(sx + dx * pixel, sy + dy * pixel), Size(pixel, pixel)) }
            dot(0, 0)
            if (f.type >= 2) { dot(-1, 0); dot(1, 0); dot(0, -1); dot(0, 1) }
            if (f.type == 3) { dot(-2, 0); dot(2, 0); dot(0, -2); dot(0, 2); dot(-1, -1); dot(1, 1); dot(-1, 1); dot(1, -1) }
        }
    }
}
