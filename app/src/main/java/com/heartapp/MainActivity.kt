package com.heartapp.messaging

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.heartapp.messaging.presentation.chat.ChatScreen
import com.heartapp.messaging.presentation.chat.ChatViewModel
import com.heartapp.messaging.presentation.chat.ConversationsViewModel
import com.heartapp.messaging.presentation.contacts.ContactsViewModel
import com.heartapp.messaging.presentation.main.MainScreen
import com.heartapp.messaging.presentation.profile.ProfileScreen
import com.heartapp.messaging.presentation.profile.ProfileViewModel
import com.heartapp.messaging.repositories.ProfileRepository
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val presenceRepository = ProfileRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)
        setContent {
            HeartAppRoot()
        }
    }

    override fun onStart() {
        super.onStart()
        updatePresence(online = true)
    }

    override fun onStop() {
        super.onStop()
        updatePresence(online = false)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun updatePresence(online: Boolean) {
        val userId = SupabaseClientProvider.client.auth.currentUserOrNull()?.id ?: return
        lifecycleScope.launch {
            try {
                presenceRepository.setOnlineStatus(userId, online)
            } catch (_: Exception) {
            }
        }
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val data = intent?.data ?: return

        when {
            data.scheme == SupabaseClientProvider.AUTH_SCHEME &&
                data.host == SupabaseClientProvider.AUTH_HOST -> {
                lifecycleScope.launch {
                    try {
                        SupabaseClientProvider.client.auth.awaitInitialization()
                        SupabaseClientProvider.client.handleDeeplinks(intent)
                    } catch (_: Exception) {
                    }
                }
            }

            data.scheme == "heartapp" && data.host == "u" -> {
                val username = data.lastPathSegment?.trim().orEmpty()
                if (username.isNotBlank()) {
                    Toast.makeText(
                        this,
                        "HEARTAPP profile link: @$username",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}

@Composable
private fun HeartAppRoot(
    authViewModel: AuthViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
    contactsViewModel: ContactsViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel(),
    conversationsViewModel: ConversationsViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()
    val profileState by profileViewModel.uiState.collectAsState()
    val contactsState by contactsViewModel.uiState.collectAsState()
    val chatState by chatViewModel.uiState.collectAsState()
    val conversationsState by conversationsViewModel.uiState.collectAsState()
    var showProfile by rememberSaveable { mutableStateOf(false) }
    var chatPartner by remember { mutableStateOf<UserProfile?>(null) }

    when {
        authState.isLoading -> SplashLoadingScreen()

        authState.isSignedIn -> {
            when {
                showProfile -> ProfileScreen(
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
                    onSignOut = {
                        showProfile = false
                        chatViewModel.closeChat()
                        chatPartner = null
                        contactsViewModel.reset()
                        conversationsViewModel.reset()
                        authViewModel.signOut()
                    },
                    onBack = { showProfile = false }
                )

                chatPartner != null -> ChatScreen(
                    state = chatState,
                    onInputChange = chatViewModel::onInputChange,
                    onSend = chatViewModel::sendMessage,
                    onImagePicked = chatViewModel::sendImage,
                    onBack = {
                        chatViewModel.closeChat()
                        chatPartner = null
                        conversationsViewModel.loadConversations()
                    }
                )

                else -> MainScreen(
                    contactsState = contactsState,
                    conversationsState = conversationsState,
                    onLoadContacts = contactsViewModel::loadContacts,
                    onLoadConversations = conversationsViewModel::loadConversations,
                    onSearchQueryChange = contactsViewModel::onSearchQueryChange,
                    onSearch = contactsViewModel::searchUsers,
                    onAddContact = contactsViewModel::addContact,
                    onRemoveContact = contactsViewModel::removeContact,
                    onOpenChat = { profile ->
                        chatViewModel.openChat(profile)
                        chatPartner = profile
                    },
                    onOpenConversation = { summary ->
                        val profile = UserProfile(
                            id = summary.otherUserId,
                            username = summary.otherUsername,
                            fullName = summary.otherFullName,
                            avatarUrl = summary.otherAvatarUrl
                        )
                        chatViewModel.openChat(profile)
                        chatPartner = profile
                    },
                    onOpenProfile = { showProfile = true },
                    onOpenSettings = { showProfile = true }
                )
            }
        }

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
