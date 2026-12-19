package com.heartapp.messaging.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartapp.messaging.presentation.components.Country
import com.heartapp.messaging.presentation.components.CountryCodeSelector
import com.heartapp.messaging.presentation.theme.HeartBackground
import com.heartapp.messaging.presentation.theme.HeartBrushes
import com.heartapp.messaging.presentation.theme.HeartColors
import com.heartapp.messaging.presentation.theme.HeartGlassCard
import com.heartapp.messaging.presentation.theme.HeartGlowButton

@Composable
fun AuthScreen(
    state: AuthUiState,
    registrationEnabled: Boolean = true,
    appName: String = "HEARTAPP",
    onFullNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPhoneCountryChange: (Country) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSwitchMode: (AuthMode) -> Unit,
    onSubmit: () -> Unit,
    onResendVerification: () -> Unit
) {
    HeartBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glowing heart logo badge
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(HeartColors.GlassNavy)
                    .border(2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "HEARTAPP Logo",
                    tint = HeartColors.ElectricBlue,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = appName.uppercase().ifBlank { "HEARTAPP" },
                color = HeartColors.TextWhite,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Secure Messaging",
                color = HeartColors.CyanGlow,
                fontSize = 13.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(24.dp))

            val showRegisterDisabled =
                state.mode == AuthMode.REGISTER && !registrationEnabled

            if (showRegisterDisabled) {
                HeartGlassCard(contentPadding = 20) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Registration Disabled",
                            color = HeartColors.ErrorRed,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "New account sign-up is paused by the administrator. Please sign in with an existing account or try again later.",
                            color = HeartColors.TextSoftGrey,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(
                            onClick = { onSwitchMode(AuthMode.LOGIN) },
                            enabled = !state.isLoading
                        ) {
                            Text(
                                text = "Back to sign in",
                                color = HeartColors.CyanGlow,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                HeartGlassCard(contentPadding = 20) {
                    Text(
                        text = when (state.mode) {
                            AuthMode.LOGIN -> "Sign in to your account"
                            AuthMode.REGISTER -> "Create your account"
                            AuthMode.FORGOT_PASSWORD -> "Reset your password"
                        },
                        color = HeartColors.TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.mode == AuthMode.REGISTER) {
                        HeartField(
                            value = state.fullName,
                            onValueChange = onFullNameChange,
                            label = "Full name"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        HeartField(
                            value = state.username,
                            onValueChange = onUsernameChange,
                            label = "Username"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    HeartField(
                        value = state.email,
                        onValueChange = onEmailChange,
                        label = "Email address",
                        keyboardType = KeyboardType.Email
                    )

                    if (state.mode == AuthMode.REGISTER) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CountryCodeSelector(
                                selectedCountry = state.phoneCountry,
                                onCountrySelected = onPhoneCountryChange,
                                modifier = Modifier.width(120.dp)
                            )
                            HeartField(
                                value = state.phone,
                                onValueChange = onPhoneChange,
                                label = "Phone number",
                                keyboardType = KeyboardType.Phone,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (state.mode != AuthMode.FORGOT_PASSWORD) {
                        Spacer(modifier = Modifier.height(12.dp))
                        var passwordVisible by remember { mutableStateOf(false) }
                        HeartField(
                            value = state.password,
                            onValueChange = onPasswordChange,
                            label = "Password",
                            keyboardType = KeyboardType.Password,
                            visualTransformation = if (passwordVisible)
                                VisualTransformation.None else PasswordVisualTransformation()
                        )
                        TextButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                text = if (passwordVisible) "Hide password" else "Show password",
                                color = HeartColors.CyanGlow,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (state.errorMessage != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.errorMessage,
                            color = HeartColors.ErrorRed,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (state.successMessage != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.successMessage,
                            color = HeartColors.OnlineGreen,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    HeartGlowButton(
                        text = if (state.isLoading) {
                            "PLEASE WAIT..."
                        } else {
                            when (state.mode) {
                                AuthMode.LOGIN -> "SIGN IN"
                                AuthMode.REGISTER -> "CREATE ACCOUNT"
                                AuthMode.FORGOT_PASSWORD -> "SEND RESET EMAIL"
                            }
                        },
                        onClick = onSubmit,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        filled = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    when (state.mode) {
                        AuthMode.LOGIN -> {
                            TextButton(
                                onClick = { onSwitchMode(AuthMode.FORGOT_PASSWORD) },
                                enabled = !state.isLoading,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = "Forgot password?",
                                    color = HeartColors.CyanGlow
                                )
                            }

                            TextButton(
                                onClick = onResendVerification,
                                enabled = !state.isLoading,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = "Resend verification email",
                                    color = HeartColors.TextSoftGrey,
                                    fontSize = 13.sp
                                )
                            }

                            if (registrationEnabled) {
                                TextButton(
                                    onClick = { onSwitchMode(AuthMode.REGISTER) },
                                    enabled = !state.isLoading,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text(
                                        text = "New to HEARTAPP? Create an account",
                                        color = HeartColors.ElectricBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        AuthMode.REGISTER -> {
                            TextButton(
                                onClick = { onSwitchMode(AuthMode.LOGIN) },
                                enabled = !state.isLoading,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = "Already have an account? Sign in",
                                    color = HeartColors.ElectricBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        AuthMode.FORGOT_PASSWORD -> {
                            TextButton(
                                onClick = { onSwitchMode(AuthMode.LOGIN) },
                                enabled = !state.isLoading,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = "Back to sign in",
                                    color = HeartColors.ElectricBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Protected by Supabase Auth and Row Level Security",
                color = HeartColors.TextMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HeartField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = HeartColors.TextWhite,
            unfocusedTextColor = HeartColors.TextWhite,
            focusedContainerColor = HeartColors.GlassNavy,
            unfocusedContainerColor = HeartColors.GlassNavy,
            focusedBorderColor = HeartColors.CyanGlow,
            unfocusedBorderColor = HeartColors.NeonPurple,
            focusedLabelColor = HeartColors.CyanGlow,
            unfocusedLabelColor = HeartColors.TextSoftGrey,
            cursorColor = HeartColors.CyanGlow
        )
    )
}
