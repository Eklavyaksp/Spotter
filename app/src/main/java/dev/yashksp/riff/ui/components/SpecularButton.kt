package dev.yashksp.riff.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SpecularButton(
    text: String = "Get Started",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    autoAnimate: Boolean = true,
    lineColor: Color = Color.White,
    baseColor: Color = Color(0xFF525252),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "buttonScale",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "specularLight")
    val animatedAngle by if (autoAnimate) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(2_500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "specularAngle",
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF121212))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize().clipToBounds()) {
            val cornerRadius = 24.dp.toPx()
            val strokeWidth = 1.5.dp.toPx()
            drawRoundRect(
                color = baseColor.copy(alpha = 0.4f),
                cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                style = Stroke(width = strokeWidth),
            )

            val path = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = size.height,
                        radiusX = cornerRadius,
                        radiusY = cornerRadius,
                    ),
                )
            }
            val pathMeasure = PathMeasure().apply { setPath(path, false) }
            val pathLength = pathMeasure.length
            if (pathLength > 0f) {
                val distance = ((animatedAngle / 360f) * pathLength).coerceIn(0f, pathLength)
                val lightCenter = pathMeasure.getPosition(distance)
                val glowRadius = 40.dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(lineColor, Color.Transparent),
                        center = lightCenter,
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = lightCenter,
                )
                drawCircle(color = lineColor, radius = 2.dp.toPx(), center = lightCenter)
            }
        }

        Text(
            text = text,
            color = Color(0xFFF5F5F5),
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 40.dp, vertical = 18.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun SpecularButtonPreview() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        SpecularButton(onClick = {}, autoAnimate = true)
    }
}
