package dev.lelonio.square.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import dev.lelonio.square.auth.SpotterAuthStore
import dev.lelonio.square.ui.components.SpotterAnimatedLogo
import kotlinx.coroutines.launch

private enum class AuthPage { EMAIL, PASSWORD, REGISTER, RECOVERY_SENT, NEW_PASSWORD }

@Composable
fun SpotterAuthScreen(
    auth: SpotterAuthStore,
    onSignedIn: (String) -> Unit,
    recoveryTokenHash: String? = null,
    recoveryAccessToken: String? = null,
    recoveryRefreshToken: String? = null,
    signupTokenHash: String? = null,
    signupAccessToken: String? = null,
    signupRefreshToken: String? = null,
) {
    var page by remember { mutableStateOf(AuthPage.EMAIL) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    var recoveryEmail by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var messageIsError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(
        recoveryTokenHash,
        recoveryAccessToken,
        recoveryRefreshToken,
        signupTokenHash,
        signupAccessToken,
        signupRefreshToken,
    ) {
        val signupHash = signupTokenHash?.takeIf(String::isNotBlank)
        val signupAccess = signupAccessToken?.takeIf(String::isNotBlank)
        val signupRefresh = signupRefreshToken?.takeIf(String::isNotBlank)
        val tokenHash = recoveryTokenHash?.takeIf(String::isNotBlank)
        val accessToken = recoveryAccessToken?.takeIf(String::isNotBlank)
        val refreshToken = recoveryRefreshToken?.takeIf(String::isNotBlank)
        if (signupHash == null && (signupAccess == null || signupRefresh == null) &&
            tokenHash == null && (accessToken == null || refreshToken == null)
        ) return@LaunchedEffect
        busy = true
        try {
            if (signupHash != null || signupAccess != null && signupRefresh != null) {
                val confirmedEmail = if (signupHash != null) {
                    auth.verifySignupLink(signupHash)
                } else {
                    auth.acceptEmailLinkSession(signupAccess!!, signupRefresh!!)
                }
                onSignedIn(confirmedEmail)
            } else {
                recoveryEmail = if (tokenHash != null) {
                    auth.verifyRecoveryLink(tokenHash)
                } else {
                    auth.acceptEmailLinkSession(accessToken!!, refreshToken!!)
                }
                page = AuthPage.NEW_PASSWORD
                message = "Email verified. Choose a new password."
                messageIsError = false
            }
        } catch (error: Exception) {
            message = error.message ?: "This email link has expired. Request a new one."
            messageIsError = true
        } finally {
            busy = false
        }
    }
    val ink = Color(0xFFF5F7F5)
    val secondary = Color(0xFFA6B0AA)
    val accent = Color(0xFF05CA60)
    val background = Color(0xFF080B09)
    val onPageBack = page != AuthPage.EMAIL && !busy
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            WindowCompat.getInsetsController((view.context as android.app.Activity).window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }
    BackHandler(enabled = onPageBack) {
        page = when (page) {
            AuthPage.NEW_PASSWORD, AuthPage.RECOVERY_SENT, AuthPage.PASSWORD -> AuthPage.EMAIL
            else -> AuthPage.EMAIL
        }
        message = null
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .heightIn(min = (maxHeight - 40.dp).coerceAtLeast(0.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF111613),
            border = BorderStroke(1.dp, Color(0xFF28312C)),
            shadowElevation = 0.dp,
        ) {
        AnimatedContent(
            targetState = page,
            label = "auth page",
            transitionSpec = { fadeIn() togetherWith fadeOut() },
        ) { current ->
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    SpotterAnimatedLogo(size = 72.dp)
                }
                        Text(
                    when (current) {
                        AuthPage.EMAIL, AuthPage.PASSWORD -> "Welcome back"
                        AuthPage.REGISTER -> "Create your account"
                        AuthPage.RECOVERY_SENT -> "Check your email"
                        AuthPage.NEW_PASSWORD -> "Choose a new password"
                    },
                    color = ink,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    when (current) {
                        AuthPage.EMAIL -> "Sign in to pick up where your music left off."
                        AuthPage.PASSWORD -> "Enter your password to continue as ${email.trim()}"
                        AuthPage.REGISTER -> "Make a Spotters account to keep your music in sync."
                        AuthPage.RECOVERY_SENT -> "Open the password reset link sent to ${recoveryEmail.trim()}. It will return here so you can choose a new password."
                        AuthPage.NEW_PASSWORD -> "Set a new password for your Spotter account."
                    },
                    color = secondary,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 23.sp,
                )
                Spacer(Modifier.height(28.dp))

                when (current) {
                    AuthPage.EMAIL -> {
                        AuthField(
                            value = email,
                            onValueChange = { email = it; message = null },
                            label = "Email address",
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done,
                        )
                    }
                    AuthPage.PASSWORD -> {
                        Surface(color = Color(0xFF181F1A), shape = RoundedCornerShape(12.dp)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(email.trim(), color = ink.copy(alpha = .92f), modifier = Modifier.weight(1f), maxLines = 1)
                                TextButton(onClick = { page = AuthPage.EMAIL; message = null }) { Text("Edit", color = accent) }
                            }
                        }
                        Spacer(Modifier.height(15.dp))
                        AuthField(
                            value = password,
                            onValueChange = { password = it; message = null },
                            label = "Password",
                            secret = true,
                            visible = passwordVisible,
                            onToggleVisible = { passwordVisible = !passwordVisible },
                            imeAction = ImeAction.Done,
                            keyboardActions = KeyboardActions(onDone = {
                                if (!busy) submitAuth(AuthPage.PASSWORD, email, password, repeat, fullName, auth, scope,
                                    { busy = it }, { page = it }, { onSignedIn(it) }, { msg, err -> message = msg; messageIsError = err })
                            }),
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = {
                                if (!email.trim().contains('@')) {
                                    message = "Enter your email address first, then request a password reset."
                                    messageIsError = true
                                } else {
                                    busy = true; message = null
                                    scope.launch {
                                        try {
                                            recoveryEmail = email.trim()
                                            auth.requestPasswordReset(recoveryEmail)
                                            page = AuthPage.RECOVERY_SENT
                                            message = null
                                            messageIsError = false
                                        }
                                        catch (e: Exception) { message = e.message ?: "Could not send the reset email. Try again."; messageIsError = true }
                                        finally { busy = false }
                                    }
                                }
                            }) { Text("Forgot password?", color = accent) }
                        }
                    }
                    AuthPage.REGISTER -> {
                        AuthField(value = fullName, onValueChange = { fullName = it; message = null }, label = "Name", imeAction = ImeAction.Next)
                        Spacer(Modifier.height(15.dp))
                        AuthField(value = email, onValueChange = { email = it; message = null }, label = "Email address", keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                        Spacer(Modifier.height(15.dp))
                        AuthField(value = password, onValueChange = { password = it; message = null }, label = "Password", secret = true, visible = passwordVisible, onToggleVisible = { passwordVisible = !passwordVisible }, imeAction = ImeAction.Next)
                        Spacer(Modifier.height(15.dp))
                        AuthField(value = repeat, onValueChange = { repeat = it; message = null }, label = "Confirm password", secret = true, visible = passwordVisible, onToggleVisible = { passwordVisible = !passwordVisible }, imeAction = ImeAction.Done)
                    }
                    AuthPage.RECOVERY_SENT -> Unit
                    AuthPage.NEW_PASSWORD -> {
                        AuthField(value = password, onValueChange = { password = it; message = null }, label = "New password", secret = true, visible = passwordVisible, onToggleVisible = { passwordVisible = !passwordVisible }, imeAction = ImeAction.Next)
                        Spacer(Modifier.height(15.dp))
                        AuthField(value = repeat, onValueChange = { repeat = it; message = null }, label = "Confirm new password", secret = true, visible = passwordVisible, onToggleVisible = { passwordVisible = !passwordVisible }, imeAction = ImeAction.Done)
                    }
                }

                message?.let {
                    Spacer(Modifier.height(4.dp))
                Text(it, color = if (messageIsError) Color(0xFFFF8A80) else accent, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        if (busy) return@Button
                        val cleanEmail = email.trim()
                        if (page == AuthPage.EMAIL) {
                            if (!cleanEmail.contains('@') || cleanEmail.substringAfter('@', "").substringBefore('.').isBlank()) {
                                message = "Enter a valid email address."; messageIsError = true
                            } else { message = null; page = AuthPage.PASSWORD }
                            return@Button
                        }
                        val issue = when {
                            !cleanEmail.contains('@') || cleanEmail.substringAfter('@', "").substringBefore('.').isBlank() -> "Enter a valid email address."
                        page in setOf(AuthPage.PASSWORD, AuthPage.REGISTER, AuthPage.NEW_PASSWORD) && password.length < 6 -> "Use a password with at least 6 characters."
                            page == AuthPage.REGISTER && password != repeat -> "Those passwords do not match."
                            page == AuthPage.NEW_PASSWORD && password != repeat -> "Those passwords do not match."
                            else -> null
                        }
                        if (issue != null) { message = issue; messageIsError = true }
                        else if (page == AuthPage.RECOVERY_SENT) {
                            page = AuthPage.EMAIL
                            message = null
                        } else if (page == AuthPage.NEW_PASSWORD) {
                            busy = true
                            scope.launch {
                                try { auth.updatePassword(password); page = AuthPage.PASSWORD; message = "Password updated. Sign in with your new password."; messageIsError = false; password = ""; repeat = "" }
                                catch (e: Exception) { message = e.message ?: "Could not update your password."; messageIsError = true }
                                finally { busy = false }
                            }
                        } else submitAuth(page, cleanEmail, password, repeat, fullName, auth, scope,
                            { busy = it }, { page = it }, { onSignedIn(it) }, { msg, err -> message = msg; messageIsError = err })
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF07120A)),
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(21.dp), color = Color(0xFF07120A), strokeWidth = 2.dp)
                    else Text(when (current) { AuthPage.EMAIL -> "Continue"; AuthPage.PASSWORD -> "Sign in"; AuthPage.REGISTER -> "Create account"; AuthPage.RECOVERY_SENT -> "Back to sign in"; AuthPage.NEW_PASSWORD -> "Update password" }, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    when (current) {
                        AuthPage.EMAIL, AuthPage.PASSWORD -> {
                            Text("New to Spotter?", color = ink.copy(alpha = .74f), style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { page = AuthPage.REGISTER; message = null }) { Text("Create account", color = accent, fontWeight = FontWeight.SemiBold) }
                        }
                        AuthPage.REGISTER -> {
                            Text("Already have an account?", color = ink.copy(alpha = .74f), style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { page = AuthPage.EMAIL; message = null }) { Text("Sign in", color = accent, fontWeight = FontWeight.SemiBold) }
                        }
                        AuthPage.RECOVERY_SENT, AuthPage.NEW_PASSWORD -> {
                            TextButton(onClick = { page = AuthPage.EMAIL; message = null }) { Text("Back to sign in", color = accent, fontWeight = FontWeight.SemiBold) }
                        }
                    }
                }
            }
            }
        }
    }
}
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    secret: Boolean = false,
    visible: Boolean = false,
    onToggleVisible: (() -> Unit)? = null,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val ink = Color(0xFFF5F7F5)
    val accent = Color(0xFF05CA60)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(15.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = keyboardActions,
        visualTransformation = if (secret && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = if (secret && onToggleVisible != null) {
            { IconButton(onClick = onToggleVisible) { Icon(if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = if (visible) "Hide password" else "Show password", tint = ink.copy(alpha = .72f)) } }
        } else null,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = ink,
            unfocusedTextColor = ink,
            focusedLabelColor = accent,
            unfocusedLabelColor = Color(0xFFA6B0AA),
            focusedBorderColor = accent,
            unfocusedBorderColor = Color(0xFF303B34),
            cursorColor = accent,
            focusedContainerColor = Color(0xFF151B17),
            unfocusedContainerColor = Color(0xFF151B17),
        ),
    )
}

private fun submitAuth(
    page: AuthPage,
    email: String,
    password: String,
    repeat: String,
    fullName: String,
    auth: SpotterAuthStore,
    scope: kotlinx.coroutines.CoroutineScope,
    setBusy: (Boolean) -> Unit,
    setPage: (AuthPage) -> Unit,
    onSignedIn: (String) -> Unit,
    setMessage: (String, Boolean) -> Unit,
) {
    setBusy(true)
    setMessage("", false)
    scope.launch {
        try {
            when (page) {
                AuthPage.EMAIL -> Unit
                AuthPage.PASSWORD -> onSignedIn(auth.signIn(email, password))
                AuthPage.REGISTER -> {
                    val signedIn = auth.register(email, password, fullName)
                    if (signedIn != null) onSignedIn(signedIn)
                    else {
                        setPage(AuthPage.PASSWORD)
                        setMessage("Account created. Email confirmation is enabled in Supabase; turn it off in Auth settings to sign in without an email step.", true)
                    }
                }
                AuthPage.RECOVERY_SENT, AuthPage.NEW_PASSWORD -> Unit
            }
        } catch (e: Exception) {
            val detail = e.message.orEmpty()
            val friendly = when {
                "not confirmed" in detail.lowercase() || "email_not_confirmed" in detail.lowercase() -> {
                    "Email confirmation is enabled in Supabase. Turn it off in Auth settings to sign in without an email step."
                }
                "invalid login credentials" in detail.lowercase() -> "That email and password do not match. Try again."
                detail.isBlank() -> "Could not connect. Check your connection and try again."
                else -> detail
            }
            setMessage(friendly, true)
        } finally { setBusy(false) }
    }
}
