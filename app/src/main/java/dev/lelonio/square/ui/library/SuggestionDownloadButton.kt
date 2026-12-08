package dev.lelonio.square.ui.library

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Fill
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.fill.ArrowCircleDown
import com.adamglin.phosphoricons.regular.ArrowClockwise
import com.adamglin.phosphoricons.regular.DownloadSimple
import dev.lelonio.square.data.DownloadState
import dev.lelonio.square.ui.theme.spotterMotionEnabled

/** A compact orbit loader for a suggested track's single-song download. */
@Composable
internal fun SuggestionDownloadButton(
    state: DownloadState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val running = state is DownloadState.Running || state is DownloadState.Queued
    val description = when (state) {
        DownloadState.Done -> "Remove downloaded song"
        DownloadState.Queued, is DownloadState.Running -> "Cancel song download"
        is DownloadState.Failed -> "Retry song download"
        DownloadState.None -> "Download song"
    }
    IconButton(
        onClick = onClick,
        enabled = state == DownloadState.None || state is DownloadState.Failed,
        modifier = modifier.semantics {
            contentDescription = description
            role = Role.Button
        },
    ) {
        when {
            running -> OrbitDownloadLoader(
                progress = (state as? DownloadState.Running)?.progress,
                modifier = Modifier.size(22.dp),
            )
            state == DownloadState.Done -> Icon(
                imageVector = PhosphorIcons.Fill.ArrowCircleDown,
                contentDescription = null,
                tint = Color(0xFF05CA60),
                modifier = Modifier.size(21.dp),
            )
            state is DownloadState.Failed -> Icon(
                imageVector = PhosphorIcons.Regular.ArrowClockwise,
                contentDescription = null,
                tint = Color(0xFFFF8A80),
                modifier = Modifier.size(20.dp),
            )
            else -> Icon(
                imageVector = PhosphorIcons.Regular.DownloadSimple,
                contentDescription = null,
                tint = Color(0xFF05CA60),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun OrbitDownloadLoader(progress: Float?, modifier: Modifier = Modifier) {
    val phase = if (remember { spotterMotionEnabled() }) {
        rememberInfiniteTransition(label = "suggestion-download").animateFloat(
            initialValue = 0f,
            targetValue = 8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 880, easing = LinearEasing),
            ),
            label = "suggestion-download-orbit",
        ).value
    } else {
        0f
    }
    val brand = Color(0xFF05CA60)
    Canvas(modifier) {
        val cell = size.minDimension * 0.19f
        val gap = size.minDimension * 0.13f
        val stride = cell + gap
        val gridSize = stride * 3f - gap
        val origin = Offset((size.width - gridSize) / 2f, (size.height - gridSize) / 2f)
        // React Bits' 3×3 orbit pattern, with the centre left empty.
        val order = intArrayOf(0, 1, 2, 7, -1, 3, 6, 5, 4)
        order.forEachIndexed { index, step ->
            if (step >= 0) {
                val age = ((phase - step + 8f) % 8f)
                val alpha = if (age < 1.25f) 0.22f + 0.78f * (1f - age / 1.25f) else 0.17f
                val col = index % 3
                val row = index / 3
                drawCircle(
                    color = brand.copy(alpha = alpha),
                    radius = cell / 2f,
                    center = Offset(
                        origin.x + col * stride + cell / 2f,
                        origin.y + row * stride + cell / 2f,
                    ),
                )
            }
        }
        progress?.let { fraction ->
            val stroke = 1.5.dp.toPx()
            drawArc(
                color = brand.copy(alpha = 0.28f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke),
            )
            drawArc(
                color = brand,
                startAngle = -90f,
                sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
    }
}
