package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.remote.EmailSignUpOutcome
import com.example.data.remote.SupabaseClientProvider
import com.example.data.remote.onGoogleSignInClicked
import com.example.data.remote.sendPasswordResetEmail
import com.example.data.remote.signInWithEmailPassword
import com.example.data.remote.signUpWithEmailPassword
import com.example.ui.components.SvgIcon
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    onContinueAsGuest: (() -> Unit)? = null
) {
    if (onContinueAsGuest != null) {
        androidx.activity.compose.BackHandler(onBack = onContinueAsGuest)
    }

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val configIssue = remember { SupabaseClientProvider.configurationIssue() }
    val googleClientIssue = remember { SupabaseClientProvider.googleWebClientIdIssue() }

    var isSignUp by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val colors = MaterialTheme.colorScheme

    fun submitEmailAuth() {
        focusManager.clearFocus()
        val cleanEmail = email.trim()
        if (isSignUp && fullName.trim().length < 2) {
            errorMessage = "Please enter your full name (at least 2 characters)."
            return
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            errorMessage = "Please enter a valid email address."
            return
        }
        if (password.length < 6) {
            errorMessage = "Password must be at least 6 characters."
            return
        }
        errorMessage = null
        infoMessage = null
        isLoading = true
        scope.launch {
            if (isSignUp) {
                signUpWithEmailPassword(
                    email = cleanEmail,
                    password = password,
                    fullName = fullName
                ).onSuccess { outcome ->
                    isLoading = false
                    when (outcome) {
                        EmailSignUpOutcome.SignedIn -> onAuthSuccess()
                        is EmailSignUpOutcome.ConfirmationRequired -> {
                            infoMessage = outcome.message
                            isSignUp = false
                        }
                    }
                }.onFailure { err ->
                    isLoading = false
                    errorMessage = err.localizedMessage ?: "Unable to create account."
                }
            } else {
                signInWithEmailPassword(
                    email = cleanEmail,
                    password = password
                ).onSuccess {
                    isLoading = false
                    onAuthSuccess()
                }.onFailure { err ->
                    isLoading = false
                    errorMessage = err.localizedMessage ?: "Unable to sign in."
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(26.dp)) {
                        val p = Path().apply {
                            moveTo(size.width * 0.5f, 0f)
                            lineTo(size.width, size.height * 0.42f)
                            lineTo(size.width, size.height)
                            lineTo(size.width * 0.65f, size.height)
                            lineTo(size.width * 0.65f, size.height * 0.62f)
                            lineTo(size.width * 0.35f, size.height * 0.62f)
                            lineTo(size.width * 0.35f, size.height)
                            lineTo(0f, size.height)
                            lineTo(0f, size.height * 0.42f)
                            close()
                        }
                        drawPath(p, color = colors.onPrimary)
                        drawCircle(
                            color = colors.primary,
                            radius = 2.5.dp.toPx(),
                            center = Offset(size.width * 0.5f, size.height * 0.38f)
                        )
                    }
                }

                Column {
                    Text(
                        text = "NamBuild",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onBackground
                    )
                    Text(
                        text = "Namibia Property & Construction",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Discover verified properties and builders across Namibia.",
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Sign in or create an account to save properties, message sellers in real time, and manage listings in your workspace.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            if (configIssue != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = colors.surfaceContainerHigh,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.primary.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .testTag("supabase_config_warning_banner")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Supabase Setup Required",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = configIssue,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            } else if (googleClientIssue != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = colors.surfaceContainerHigh,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.outline, RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = googleClientIssue,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(colors.surfaceContainer)
                    .border(1.dp, colors.outline, RoundedCornerShape(50))
                    .padding(4.dp)
            ) {
                AuthModeTab(
                    label = "Sign In",
                    selected = !isSignUp,
                    onClick = {
                        isSignUp = false
                        errorMessage = null
                        infoMessage = null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_mode_sign_in")
                )
                AuthModeTab(
                    label = "Create Account",
                    selected = isSignUp,
                    onClick = {
                        isSignUp = true
                        errorMessage = null
                        infoMessage = null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_mode_sign_up")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = colors.surfaceContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.outline, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    AnimatedVisibility(visible = isSignUp) {
                        Column {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { if (it.length <= 80) fullName = it },
                                label = { Text("Full Name") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_name_input"),
                                shape = RoundedCornerShape(16.dp),
                                colors = authFieldColors()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { if (it.length <= 120) email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input"),
                        shape = RoundedCornerShape(16.dp),
                        colors = authFieldColors()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { if (it.length <= 128) password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitEmailAuth() }),
                        trailingIcon = {
                            Text(
                                text = if (showPassword) "Hide" else "Show",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimaryContainer,
                                modifier = Modifier
                                    .clickable { showPassword = !showPassword }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input"),
                        shape = RoundedCornerShape(16.dp),
                        colors = authFieldColors()
                    )

                    if (!isSignUp) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            TextButton(
                                onClick = {
                                    val cleanEmail = email.trim()
                                    if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                                        errorMessage = "Enter your email address above first to reset your password."
                                        return@TextButton
                                    }
                                    errorMessage = null
                                    infoMessage = null
                                    isLoading = true
                                    scope.launch {
                                        sendPasswordResetEmail(cleanEmail)
                                            .onSuccess {
                                                isLoading = false
                                                infoMessage = "Password reset link sent to $cleanEmail."
                                            }
                                            .onFailure { err ->
                                                isLoading = false
                                                errorMessage = err.localizedMessage ?: "Could not send password reset email."
                                            }
                                    }
                                },
                                enabled = !isLoading,
                                modifier = Modifier.testTag("auth_forgot_password_button")
                            ) {
                                Text(
                                    text = "Forgot password?",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onPrimaryContainer
                                )
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = colors.error.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, colors.error.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (infoMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = colors.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, colors.primary.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        ) {
                            Text(
                                text = infoMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = ::submitEmailAuth,
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("email_auth_submit_button"),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = colors.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (isSignUp) "Create Account" else "Sign In",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = colors.outline)
                Text(
                    text = "OR",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = colors.outline)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    focusManager.clearFocus()
                    errorMessage = null
                    infoMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = { detail ->
                            isLoading = false
                            errorMessage = if (detail.isNullOrBlank()) {
                                "Sign-in was cancelled. Please select a Google account to continue."
                            } else {
                                "Sign-in was cancelled ($detail)."
                            }
                        },
                        onOAuthLaunched = { notice ->
                            isLoading = false
                            infoMessage = notice
                        }
                    )
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("google_sign_in_button"),
                shape = RoundedCornerShape(50)
            ) {
                SvgIcon(
                    resId = R.drawable.ic_person,
                    contentDescription = null,
                    tint = colors.onSurface,
                    size = 18.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Continue with Google",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
            }

            if (onContinueAsGuest != null) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onContinueAsGuest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("continue_as_guest_button"),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Browse Without Account",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) colors.primary else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (selected) colors.onPrimary else colors.onSurface
        )
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
)
