package com.heartapp.messaging.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartapp.messaging.presentation.components.Country
import com.heartapp.messaging.presentation.components.CountryCodeSelector

private val ObsidianBlack = Color(0xFF000000)
private val SurfaceBlack = Color(0xFF121212)
private val MetallicGold = Color(0xFFFFD700)
private val NeonGreen = Color(0xFF39FF14)
private val ErrorRed = Color(0xFFFF5252)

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
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(ObsidianBlack, Color(0xFF0A0A0A), ObsidianBlack)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = appName.uppercase(),
                color = MetallicGold,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp
            )
            Text(
                text = "Secure messaging",
                color = NeonGreen,
                fontSize = 13.sp,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            val showRegisterDisabled = state.mode == AuthMode.REGISTER && !registrationEnabled

            if (showRegisterDisabled) {
                Text(
                    text = "Registration is currently disabled",
                    color = ErrorRed,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "New account sign-up is paused by the administrator. Please sign in with an existing account or try again later.",
                    color = Color(0xFFAAAAAA),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                TextButton(
                    onClick = { onSwitchMode(AuthMode.LOGIN) },
                    enabled = !state.isLoading
                ) {
                    Text(
                        text = "Back to sign in",
                        color = NeonGreen
                    )
                }
                return@Column
            }

            Text(
                text = when (state.mode) {
                    AuthMode.LOGIN -> "Sign in to your account"
                    AuthMode.REGISTER -> "Create your account"
                    AuthMode.FORGOT_PASSWORD -> "Reset your password"
                },
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(18.dp))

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
                        color = MetallicGold
                    )
                }
            }

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage,
                    color = ErrorRed,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            if (state.successMessage != null) {
                Text(
                    text = state.successMessage,
                    color = NeonGreen,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSubmit,
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MetallicGold,
                    contentColor = ObsidianBlack
                )
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = ObsidianBlack,
                        strokeWidth = 2.dp,
                        modifier = Modifier.height(22.dp)
                    )
                } else {
                    Text(
                        text = when (state.mode) {
                            AuthMode.LOGIN -> "SIGN IN"
                            AuthMode.REGISTER -> "CREATE ACCOUNT"
                            AuthMode.FORGOT_PASSWORD -> "SEND RESET EMAIL"
                        },
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (state.mode) {
                AuthMode.LOGIN -> {
                    TextButton(
                        onClick = { onSwitchMode(AuthMode.FORGOT_PASSWORD) },
                        enabled = !state.isLoading
                    ) {
                        Text("Forgot password?", color = MetallicGold)
                    }
                    TextButton(
                        onClick = onResendVerification,
                        enabled = !state.isLoading
                    ) {
                        Text("Resend verification email", color = Color(0xFFAAAAAA))
                    }
                    if (registrationEnabled) {
                        TextButton(
                            onClick = { onSwitchMode(AuthMode.REGISTER) },
                            enabled = !state.isLoading
                        ) {
                            Text(
                                text = "New to HEARTAPP? Create an account",
                                color = NeonGreen
                            )
                        }
                    }
                }
                AuthMode.REGISTER -> {
                    TextButton(
                        onClick = { onSwitchMode(AuthMode.LOGIN) },
                        enabled = !state.isLoading
                    ) {
                        Text(
                            text = "Already have an account? Sign in",
                            color = NeonGreen
                        )
                    }
                }
                AuthMode.FORGOT_PASSWORD -> {
                    TextButton(
                        onClick = { onSwitchMode(AuthMode.LOGIN) },
                        enabled = !state.isLoading
                    ) {
                        Text(
                            text = "Back to sign in",
                            color = NeonGreen
                        )
                    }
                }
            }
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
        modifier = modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = SurfaceBlack,
            unfocusedContainerColor = SurfaceBlack,
            focusedBorderColor = MetallicGold,
            unfocusedBorderColor = Color(0xFF333333),
            focusedLabelColor = MetallicGold,
            unfocusedLabelColor = Color(0xFFAAAAAA),
            cursorColor = MetallicGold
        )
    )
}
