package dev.yashksp.riff.ui.onboarding

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WelcomeScreen(onGetStarted: () -> Unit, modifier: Modifier = Modifier) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val logo by animateFloatAsState(if (entered) 1f else 0.5f, tween(900, easing = FastOutSlowInEasing), label = "welcome_logo")
    val textAlpha by animateFloatAsState(if (entered) 1f else 0f, tween(800, delayMillis = 400), label = "welcome_text")
    val buttonAlpha by animateFloatAsState(if (entered) 1f else 0f, tween(600, delayMillis = 1000), label = "welcome_button")
    Column(modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0xFF2B5A9F), 0.5f to Color(0xFF0F0F0F), 1f to Color.Black)).safeDrawingPadding().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(2f))
        Box(Modifier.size(120.dp).scale(logo).alpha(logo.coerceIn(0f, 1f)).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.GraphicEq, contentDescription = "Spotter", tint = Color.Black, modifier = Modifier.size(60.dp))
        }
        Spacer(Modifier.height(50.dp))
        Column(Modifier.alpha(textAlpha), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Your Music,\nYour Vibe", color = Color.White, fontSize = 36.sp, lineHeight = 43.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Text("Experience premium sound quality.\nMillions of songs, right in your pocket.", color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.weight(3f))
        Button(onClick = onGetStarted, modifier = Modifier.fillMaxWidth().height(60.dp).alpha(buttonAlpha), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)) { Text("Get Started", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(40.dp))
    }
}
