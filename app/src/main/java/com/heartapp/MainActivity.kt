package com.heartapp.messaging

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.presentation.auth.AuthScreen
import com.heartapp.messaging.presentation.auth.AuthViewModel
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleAuthDeepLink(intent)
        setContent {
            HeartAppRoot()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthDeepLink(intent)
    }

    private fun handleAuthDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme != SupabaseClientProvider.AUTH_SCHEME ||
            data.host != SupabaseClientProvider.AUTH_HOST
        ) {
            return
        }

        lifecycleScope.launch {
            try {
                SupabaseClientProvider.client.auth.awaitInitialization()
                SupabaseClientProvider.client.handleDeeplinks(intent)
            } catch (_: Exception) {
                // Ignore if intent is not a valid auth deep link
            }
        }
    }
}

@Composable
private fun HeartAppRoot(viewModel: AuthViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    when {
        state.isLoading -> SplashLoadingScreen()
        state.isSignedIn -> SignedInScreen(
            email = state.signedInEmail ?: "Signed in",
            profile = state.profile,
            onSignOut = { viewModel.signOut() }
        )
        else -> AuthScreen(
            state = state,
            onFullNameChange = viewModel::onFullNameChange,
            onUsernameChange = viewModel::onUsernameChange,
            onEmailChange = viewModel::onEmailChange,
            onPhoneChange = viewModel::onPhoneChange,
            onPasswordChange = viewModel::onPasswordChange,
            onSwitchMode = viewModel::switchMode,
            onSubmit = viewModel::submit,
            onResendVerification = viewModel::resendVerification
        )
    }
}

@Composable
private fun SplashLoadingScreen() {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF000000), Color(0xFF0A0A0A), Color(0xFF000000))
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "HEARTAPP",
                color = Color(0xFFFFD700),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator(color = Color(0xFF39FF14))
        }
    }
}

@Composable
private fun SignedInScreen(
    email: String,
    profile: UserProfile?,
    onSignOut: () -> Unit
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF000000), Color(0xFF0A0A0A), Color(0xFF000000))
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "HEARTAPP",
                color = Color(0xFFFFD700),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp
            )
            Text(
                text = "Secure messaging",
                color = Color(0xFF39FF14),
                fontSize = 13.sp,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = profile?.fullName?.ifBlank { "HEARTAPP User" } ?: "HEARTAPP User",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "@${profile?.username ?: "loading"}",
                color = Color(0xFFFFD700),
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = email,
                color = Color(0xFFAAAAAA),
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFD700),
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = "SIGN OUT",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
