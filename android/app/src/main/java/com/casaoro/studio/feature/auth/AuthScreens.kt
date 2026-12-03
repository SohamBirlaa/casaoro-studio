package com.casaoro.studio.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.casaoro.studio.R
import com.casaoro.studio.ui.components.CasaOroButton
import com.casaoro.studio.ui.components.CasaOroCard
import com.casaoro.studio.ui.components.CasaOroOfflineBanner
import com.casaoro.studio.ui.motion.LocalReducedMotion
import com.casaoro.studio.ui.theme.CasaOroSpacing

@Composable
fun SplashScreen(
    splashAuthenticated: Boolean?,
    onStartCheck: () -> Unit,
    onNavigateAuth: () -> Unit,
    onNavigateHome: () -> Unit,
) {
    val reducedMotion = LocalReducedMotion.current
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_casaoro_splash),
    )

    LaunchedEffect(Unit) {
        onStartCheck()
    }

    LaunchedEffect(splashAuthenticated) {
        when (splashAuthenticated) {
            true -> onNavigateHome()
            false -> onNavigateAuth()
            null -> Unit
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(CasaOroSpacing.Lg),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LottieAnimation(
                composition = composition,
                isPlaying = !reducedMotion,
                iterations = 1,
                modifier = Modifier.size(120.dp),
            )
            Spacer(modifier = Modifier.height(CasaOroSpacing.Md))
            Text(
                text = "CasaOro Studio",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(CasaOroSpacing.Xs))
            Text(
                text = "The Casaoro & Orion Furniture",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AuthScreen(
    state: AuthUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onFullNameChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onToggleMode: () -> Unit,
    onSubmit: () -> Unit,
    onAuthenticated: () -> Unit,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.authenticatedUser) {
        if (state.authenticatedUser != null) {
            onAuthenticated()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(CasaOroSpacing.Md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (state.isOffline) {
                CasaOroOfflineBanner(
                    message = "No internet connection — connect to sign in",
                )
                Spacer(modifier = Modifier.height(CasaOroSpacing.Md))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
            ) {
                Spacer(modifier = Modifier.height(CasaOroSpacing.Lg))
                Text(
                    text = "INSPIRED INTERIORS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                Spacer(modifier = Modifier.height(CasaOroSpacing.Xs))
                Text(
                    text = if (state.isRegisterMode) "Create your studio account" else "Welcome back to CasaOro",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(CasaOroSpacing.Xs))
                Text(
                    text = "The Casaoro & Orion Furniture · Design it. See it. Talk to us.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(CasaOroSpacing.Lg))

                CasaOroCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(CasaOroSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Md),
                    ) {
                        if (state.bannerError != null && !state.isOffline) {
                            Surface(
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = state.bannerError,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(CasaOroSpacing.Sm),
                                )
                            }
                        }

                        if (state.isRegisterMode) {
                            OutlinedTextField(
                                value = state.fullName,
                                onValueChange = onFullNameChanged,
                                label = { Text("Full Name") },
                                isError = state.fullNameError != null,
                                supportingText = state.fullNameError?.let { err -> { Text(err) } },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            OutlinedTextField(
                                value = state.phone,
                                onValueChange = onPhoneChanged,
                                label = { Text("Phone / WhatsApp (optional)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        OutlinedTextField(
                            value = state.email,
                            onValueChange = onEmailChanged,
                            label = { Text("Email Address") },
                            isError = state.emailError != null,
                            supportingText = state.emailError?.let { err -> { Text(err) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = state.password,
                            onValueChange = onPasswordChanged,
                            label = { Text("Password") },
                            isError = state.passwordError != null,
                            supportingText = state.passwordError?.let { err -> { Text(err) } },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) {
                                            Icons.Rounded.VisibilityOff
                                        } else {
                                            Icons.Rounded.Visibility
                                        },
                                        contentDescription = if (passwordVisible) {
                                            "Hide password"
                                        } else {
                                            "Show password"
                                        },
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        CasaOroButton(
                            text = if (state.isRegisterMode) "Create Account" else "Sign In",
                            onClick = onSubmit,
                            loading = state.isSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(CasaOroSpacing.Md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (state.isRegisterMode) {
                            "Already have an account?"
                        } else {
                            "New to CasaOro Studio?"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = onToggleMode) {
                        Text(
                            text = if (state.isRegisterMode) "Sign In" else "Sign Up",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
