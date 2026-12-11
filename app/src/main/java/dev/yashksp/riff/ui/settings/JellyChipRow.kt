package dev.yashksp.riff.ui.settings

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun JellyChipRow(labels: List<String>, selected: Int, onSelected: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        labels.forEachIndexed { index, label ->
            val active = selected == index
            val width by animateDpAsState(if (active) 30.dp else 18.dp, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "chipPadding")
            val scale by animateFloatAsState(if (active) 1.05f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "chipScale")
            Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }.clip(RoundedCornerShape(50)).background(if (active) Color.White else Color(0xFF30343C)).clickable { onSelected(index) }.padding(horizontal = width, vertical = 12.dp), contentAlignment = Alignment.Center) {
                Text(label, color = if (active) Color.Black else Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
