package com.heartapp.messaging

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import com.heartapp.messaging.presentation.auth.AuthScreen
import com.heartapp.messaging.presentation.auth.AuthViewModel
import com.heartapp.messaging.presentation.profile.ProfileScreen
import com.heartapp.messaging.presentation.profile.ProfileViewModel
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
            }
        }
    }
}

@Composable
private fun HeartAppRoot(
    authViewModel: AuthViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()
    val profileState by profileViewModel.uiState.collectAsState()

    when {
        authState.isLoading -> SplashLoadingScreen()
        authState.isSignedIn -> ProfileScreen(
            state = profileState,
            onLoadProfile = profileViewModel::loadProfile,
            onFullNameChange = profileViewModel::onFullNameChange,
            onUsernameChange = profileViewModel::onUsernameChange,
            onAboutChange = profileViewModel::onAboutChange,
            onPhoneChange = profileViewModel::onPhoneChange,
            onPhoneCountryChange = profileViewModel::onPhoneCountryChange,
            onSave = profileViewModel::saveProfile,
            onResetFields = profileViewModel::resetEditFields,
            onAvatarPicked = profileViewModel::uploadAvatar,
            onSignOut = { authViewModel.signOut() }
        )
        else -> AuthScreen(
            state = authState,
            onFullNameChange = authViewModel::onFullNameChange,
            onUsernameChange = authViewModel::onUsernameChange,
            onEmailChange = authViewModel::onEmailChange,
            onPhoneChange = authViewModel::onPhoneChange,
            onPhoneCountryChange = authViewModel::onPhoneCountryChange,
            onPasswordChange = authViewModel::onPasswordChange,
            onSwitchMode = authViewModel::switchMode,
            onSubmit = authViewModel::submit,
            onResendVerification = authViewModel::resendVerification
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
