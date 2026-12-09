package dev.yashksp.riff.ui.settings

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.absoluteValue

object AppColors {
    val Background = Color(0xFFF7F7F7)
    val Surface = Color.White
    val TextPrimary = Color(0xFF121212)
    val TextSecondary = Color(0xFF666666)
    val AccentGreen = Color(0xFF1DB954)
    val GradientBlue = Color(0xFF1E90FF)
}

@Composable
fun CompleteSettingsScreen(
    jellyAnimationsEnabled: Boolean,
    onJellyAnimationsChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenAdvancedSettings: () -> Unit,
) {
    var selectedChipIndex by remember { mutableStateOf(0) }

    val categories = listOf("Playback", "Audio", "Storage", "Account")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AppColors.GradientBlue.copy(alpha = 0.6f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black,
                        )
                    }
                    Text(
                        "Settings",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                    )
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = null,
                        tint = Color.Black,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    categories.forEachIndexed { index, label ->
                        val isSelected = index == selectedChipIndex
                        val distance = (index - selectedChipIndex).absoluteValue

                        val scale by animateFloatAsState(
                            targetValue = if (isSelected) 1.1f else 1f,
                            animationSpec = spring(Spring.DampingRatioMediumBouncy),
                            label = "scale",
                        )
                        val offsetX by animateDpAsState(
                            targetValue = when {
                                index == selectedChipIndex -> 0.dp
                                index < selectedChipIndex -> (-8 * distance).dp
                                else -> (8 * distance).dp
                            },
                            animationSpec = spring(Spring.DampingRatioMediumBouncy),
                            label = "offset",
                        )

                        Box(
                            modifier = Modifier
                                .offset(x = offsetX)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) Color.Black else Color.White)
                                .clickable { selectedChipIndex = index }
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else Color.Black,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppColors.Surface),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Jelly Animations",
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary,
                            )
                            Text(
                                "Smooth bouncy physics",
                                color = AppColors.TextSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        Switch(
                            checked = jellyAnimationsEnabled,
                            onCheckedChange = onJellyAnimationsChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AppColors.AccentGreen,
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color.LightGray,
                            ),
                        )
                    }

                    HorizontalDivider(
                        color = Color.LightGray.copy(alpha = 0.3f),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )

                    SettingsNavigationRow(
                        title = "High Quality Audio",
                        subtitle = "Review playback quality options",
                        onClick = onOpenAdvancedSettings,
                    )
                    SettingsNavigationRow(
                        title = "Downloads",
                        subtitle = "Manage offline songs and storage",
                        onClick = onOpenAdvancedSettings,
                    )
                    SettingsNavigationRow(
                        title = "All settings",
                        subtitle = "Account, playback, appearance and more",
                        onClick = onOpenAdvancedSettings,
                    )
                }
            }
            item {
                Text(
                    text = "MADE BY YASH",
                    color = AppColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 12.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun SettingsNavigationRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                fontWeight = FontWeight.Medium,
                color = AppColors.TextPrimary,
            )
            Text(
                subtitle,
                color = AppColors.TextSecondary,
                fontSize = 12.sp,
            )
        }
        Icon(
            Icons.Default.Settings,
            contentDescription = null,
            tint = AppColors.TextSecondary,
        )
    }
}
