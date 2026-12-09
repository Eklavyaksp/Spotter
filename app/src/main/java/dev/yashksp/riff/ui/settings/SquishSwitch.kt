package dev.yashksp.riff.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SquishSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String = "",
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trackOffColor: Color = Color(0xFF282828),
    trackOnColor: Color = Color(0xFF1DB954),
    thumbOffColor: Color = Color(0xFFB3B3B3),
    thumbOnColor: Color = Color.Black,
) {
    val density = LocalDensity.current
    val trackWidth = 76.dp
    val trackHeight = 38.dp
    val inset = 4.dp
    val thumbSize = trackHeight - (inset * 2)
    val maxOffset = with(density) { (trackWidth - thumbSize - (inset * 2)).toPx() }

    val offsetX = remember { Animatable(if (checked) maxOffset else 0f) }
    val squishX = remember { Animatable(1f) }
    val squishY = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    var isDragging by remember { mutableStateOf(false) }

    LaunchedEffect(checked) {
        if (!isDragging) {
            offsetX.animateTo(
                targetValue = if (checked) maxOffset else 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
    }

    val trackColor by animateColorAsState(
        targetValue = if (checked) trackOnColor else trackOffColor,
        label = "trackColor",
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) thumbOnColor else thumbOffColor,
        label = "thumbColor",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .width(trackWidth)
                .height(trackHeight)
                .clip(RoundedCornerShape(50))
                .background(trackColor)
                .clickable(
                    enabled = enabled && !isDragging,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    onCheckedChange(!checked)
                }
                .pointerInput(checked, enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { isDragging = true },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                val newOffset = (offsetX.value + dragAmount).coerceIn(0f, maxOffset)
                                offsetX.snapTo(newOffset)
                                val stretch = 1f + (abs(dragAmount) / 150f).coerceAtMost(0.4f)
                                squishX.snapTo(stretch)
                                squishY.snapTo(1f / stretch)
                            }
                        },
                        onDragEnd = {
                            isDragging = false
                            val targetOffset = if (offsetX.value > maxOffset / 2f) maxOffset else 0f
                            val newChecked = targetOffset == maxOffset
                            if (newChecked != checked) onCheckedChange(newChecked)
                            scope.launch {
                                launch {
                                    squishX.animateTo(
                                        1f,
                                        spring(Spring.DampingRatioHighBouncy, Spring.StiffnessMedium),
                                    )
                                    squishY.animateTo(
                                        1f,
                                        spring(Spring.DampingRatioHighBouncy, Spring.StiffnessMedium),
                                    )
                                }
                                launch {
                                    offsetX.animateTo(
                                        targetOffset,
                                        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
                                    )
                                }
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            scope.launch {
                                launch { squishX.animateTo(1f, spring()) }
                                launch { squishY.animateTo(1f, spring()) }
                                offsetX.animateTo(if (checked) maxOffset else 0f, spring())
                            }
                        },
                    )
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = inset)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .graphicsLayer {
                        scaleX = squishX.value
                        scaleY = squishY.value
                    }
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(thumbColor),
            )
        }

        if (label.isNotEmpty()) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                color = if (enabled) Color.White else Color.Gray,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun SquishSwitchPreview() {
    var checked by remember { mutableStateOf(false) }
    Box(Modifier.padding(20.dp)) {
        SquishSwitch(
            checked = checked,
            onCheckedChange = { checked = it },
            label = "Airplane mode",
        )
    }
}
