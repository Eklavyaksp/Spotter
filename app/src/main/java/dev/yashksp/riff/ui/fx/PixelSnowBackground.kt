package dev.yashksp.riff.ui.fx

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import kotlin.math.sin
import kotlin.random.Random

private data class PixelSnowflake(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val drift: Float,
    val phase: Float,
)

/** Animated pixel snow; when disabled it leaves no Canvas or animation in composition. */
@Composable
fun PixelSnowBackground(
    isSnowEnabled: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    density: Int = 150,
    speedMultiplier: Float = 1f,
    wind: Float = 0.2f,
) {
    if (!isSnowEnabled) return

    val transition = rememberInfiniteTransition(label = "pixelSnowTime")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1_000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 100_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pixelSnowTimeValue",
    )
    var canvasSize by remember { mutableStateOf(Offset.Zero) }
    val flakeCount = density.coerceIn(0, 400)
    val flakes = remember(flakeCount, canvasSize) {
        if (canvasSize == Offset.Zero) emptyList()
        else {
            val random = Random(System.currentTimeMillis())
            List(flakeCount) {
                PixelSnowflake(
                    x = random.nextFloat() * canvasSize.x,
                    y = random.nextFloat() * canvasSize.y,
                    size = random.nextFloat() * 3f + 2f,
                    speed = random.nextFloat() * 20f + 10f,
                    drift = random.nextFloat() * 0.5f + 0.5f,
                    phase = random.nextFloat() * 2f * Math.PI.toFloat(),
                )
            }
        }
    }

    Box(
        modifier = modifier
            .background(Color(0xFF121212))
            .onSizeChanged { canvasSize = Offset(it.width.toFloat(), it.height.toFloat()) },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (size == Size.Zero || flakes.isEmpty()) return@Canvas

            flakes.forEach { flake ->
                val currentY = (flake.y + time * flake.speed * speedMultiplier) % (size.height + 20f) - 10f
                val sway = sin(time * 2f + flake.phase) * 15f * flake.drift
                val currentX = (flake.x + time * wind * flake.speed * speedMultiplier + sway) % (size.width + 20f) - 10f
                val alpha = 0.5f + 0.5f * sin(time * 3f + flake.phase)
                val flakeColor = color.copy(alpha = alpha)

                if (flake.size > 3.5f) {
                    drawRect(
                        color = flakeColor,
                        topLeft = Offset(currentX - flake.size / 2f, currentY - flake.size / 6f),
                        size = Size(flake.size, flake.size / 3f),
                    )
                    drawRect(
                        color = flakeColor,
                        topLeft = Offset(currentX - flake.size / 6f, currentY - flake.size / 2f),
                        size = Size(flake.size / 3f, flake.size),
                    )
                } else {
                    drawRect(
                        color = flakeColor,
                        topLeft = Offset(currentX, currentY),
                        size = Size(flake.size, flake.size),
                    )
                }
            }
        }
    }
}
