package dev.yashksp.riff.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** A short profile step between the welcome page and the music home. */
@Composable
fun ProfileDetailsScreen(
    onBack: () -> Unit,
    onComplete: (name: String, phone: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var buttonState by rememberSaveable { mutableIntStateOf(0) } // idle, loading, success
    val scope = rememberCoroutineScope()
    val phoneValid = phone.isBlank() || phone.filter(Char::isDigit).length in 10..15
    val canContinue = name.isNotBlank() && phoneValid && buttonState == 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF080808))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "‹  Back",
            color = Color(0xFFB3B3B3),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.clickable(onClick = onBack).padding(vertical = 12.dp),
        )
        Spacer(Modifier.height(28.dp))
        Text(
            text = "Make it yours",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Add a name for your profile. Your phone number is optional and stays on this device.",
            color = Color(0xFFB3B3B3),
            fontSize = 15.sp,
            lineHeight = 22.sp,
        )
        Spacer(Modifier.height(32.dp))

        ProfileField(
            value = name,
            onValueChange = { name = it.take(60) },
            label = "Name",
            icon = Icons.Default.Person,
            keyboardType = KeyboardType.Text,
        )
        Spacer(Modifier.height(16.dp))
        ProfileField(
            value = phone,
            onValueChange = { input ->
                val digits = input.filter(Char::isDigit).take(15)
                phone = digits
            },
            label = "Phone number (optional)",
            icon = Icons.Default.Phone,
            keyboardType = KeyboardType.Phone,
            isError = !phoneValid,
        )
        if (!phoneValid) {
            Text(
                "Enter 10–15 digits, or leave this blank.",
                color = Color(0xFFE57373),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp, top = 6.dp),
            )
        }

        Spacer(Modifier.height(36.dp))
        ProfileSubmitButton(
            state = buttonState,
            enabled = canContinue,
            onClick = {
                scope.launch {
                    buttonState = 1
                    delay(700)
                    buttonState = 2
                    delay(450)
                    onComplete(name.trim(), phone)
                }
            },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "You can change these details later in Settings.",
            color = Color(0xFF777777),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ProfileField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType,
    isError: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFFE21B2D),
            unfocusedBorderColor = Color(0xFF383838),
            focusedLabelColor = Color(0xFFFF6975),
            unfocusedLabelColor = Color(0xFF929292),
            focusedLeadingIconColor = Color(0xFFFF6975),
            unfocusedLeadingIconColor = Color(0xFF929292),
            cursorColor = Color(0xFFFF3344),
        ),
    )
}

@Composable
@OptIn(ExperimentalAnimationApi::class)
private fun ProfileSubmitButton(
    state: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val width by animateDpAsState(
        targetValue = if (state == 0) 208.dp else 64.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "profile_button_width",
    )
    val scale by animateFloatAsState(
        targetValue = if (state == 2) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "profile_button_success_scale",
    )
    val color by animateColorAsState(
        targetValue = when {
            state == 2 -> Color(0xFF35C978)
            enabled -> Color(0xFFFF2638)
            else -> Color(0xFF383838)
        },
        animationSpec = tween(180),
        label = "profile_button_color",
    )

    Box(
        modifier = modifier
            .width(width)
            .height(56.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(color)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                (fadeIn(tween(180, delayMillis = 50)) + scaleIn(initialScale = 0.92f, animationSpec = tween(180))) togetherWith
                    fadeOut(tween(100))
            },
            label = "profile_button_content",
        ) { target ->
            when (target) {
                1 -> CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(23.dp),
                )
                2 -> Icon(Icons.Default.Check, contentDescription = "Saved", tint = Color.White)
                else -> Text(
                    "Continue",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
