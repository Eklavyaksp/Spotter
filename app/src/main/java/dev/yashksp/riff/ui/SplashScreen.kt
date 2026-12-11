package dev.yashksp.riff.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yashksp.riff.ui.theme.EditorialColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    var entered by remember { mutableStateOf(false) }
    val logoScale by animateFloatAsState(
        targetValue = if (entered) 1f else 1.16f,
        animationSpec = tween(1_000, easing = FastOutSlowInEasing),
        label = "splash_logo_scale",
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(850),
        label = "splash_logo_alpha",
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(800, delayMillis = 320),
        label = "splash_text_alpha",
    )
    val textOffset by animateFloatAsState(
        targetValue = if (entered) 0f else 18f,
        animationSpec = tween(850, delayMillis = 320, easing = FastOutSlowInEasing),
        label = "splash_text_offset",
    )

    LaunchedEffect(Unit) {
        entered = true
        delay(2_500)
        onTimeout()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(EditorialColors.DarkBackground),
        contentAlignment = Alignment.Center,
    ) {
        dev.yashksp.riff.ui.fx.PixelSnowBackground(isSnowEnabled = true, modifier = Modifier.matchParentSize(), density = 70)
        Column(
            modifier = Modifier.offset(y = (-18).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(logoScale)
                    .alpha(logoAlpha)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFE50914), Color(0xFFE50914)),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = "Spotter",
                    tint = Color.White,
                    modifier = Modifier.size(60.dp),
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(
                text = "Spotter",
                color = EditorialColors.PrimaryTextDark,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Normal,
                fontSize = 36.sp,
                letterSpacing = (-0.5).sp,
                modifier = Modifier.alpha(textAlpha).offset(y = textOffset.dp),
            )
        }

        Text(
            text = "MADE BY YASH",
            color = EditorialColors.SecondaryText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
                .alpha(textAlpha),
        )
    }
}
