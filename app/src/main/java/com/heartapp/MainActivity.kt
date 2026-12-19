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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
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
import com.heartapp.messaging.presentation.profile.OtherProfileScreen
import com.heartapp.messaging.presentation.profile.OtherProfileViewModel
import com.heartapp.messaging.presentation.profile.ProfileScreen
import com.heartapp.messaging.presentation.profile.ProfileViewModel
import com.heartapp.messaging.presentation.remoteconfig.AdminScreen
import com.heartapp.messaging.presentation.remoteconfig.RemoteConfigViewModel
import com.heartapp.messaging.repositories.ProfileRepository
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val presenceRepository = ProfileRepository()
    private val deepLinkUsername = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)
        setContent {
            HeartAppRoot(
                deepLinkUsername = deepLinkUsername.value,
                onDeepLinkConsumed = { deepLinkUsername.value = null }
            )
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
                    deepLinkUsername.value = username
                }
            }
        }
    }
}

@Composable
private fun HeartAppRoot(
    deepLinkUsername: String? = null,
    onDeepLinkConsumed: () -> Unit = {},
    authViewModel: AuthViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
    contactsViewModel: ContactsViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel(),
    conversationsViewModel: ConversationsViewModel = viewModel(),
    remoteConfigViewModel: RemoteConfigViewModel = viewModel(),
    otherProfileViewModel: OtherProfileViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()
    val profileState by profileViewModel.uiState.collectAsState()
    val contactsState by contactsViewModel.uiState.collectAsState()
    val chatState by chatViewModel.uiState.collectAsState()
    val conversationsState by conversationsViewModel.uiState.collectAsState()
    val remoteConfigState by remoteConfigViewModel.uiState.collectAsState()
    val otherProfileState by otherProfileViewModel.uiState.collectAsState()

    var showProfile by rememberSaveable { mutableStateOf(false) }
    var showAdmin by rememberSaveable { mutableStateOf(false) }
    var bypassMaintenanceLogin by rememberSaveable { mutableStateOf(false) }
    var chatPartner by remember { mutableStateOf<UserProfile?>(null) }
    var otherUsernameToView by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        remoteConfigViewModel.initialize()
    }

    LaunchedEffect(deepLinkUsername) {
        if (!deepLinkUsername.isNullOrBlank()) {
            val clean = deepLinkUsername.trim().removePrefix("@")
            otherUsernameToView = clean
            otherProfileViewModel.loadByUsername(clean)
            onDeepLinkConsumed()
        }
    }

    LaunchedEffect(authState.isSignedIn) {
        remoteConfigViewModel.refreshAdminStatus()
        if (authState.isSignedIn) {
            remoteConfigViewModel.refreshConfig()
        } else {
            bypassMaintenanceLogin = false
            otherUsernameToView = null
            otherProfileViewModel.clear()
        }
    }

    val config = remoteConfigState.config

    val openOtherProfile: (UserProfile) -> Unit = { profile ->
        otherUsernameToView = profile.username
        otherProfileViewModel.loadByUsername(profile.username)
    }

    when {
        authState.isLoading || !remoteConfigState.isInitialized -> SplashLoadingScreen()

        config.maintenanceMode && !remoteConfigState.isAdmin -> {
            if (!authState.isSignedIn && bypassMaintenanceLogin) {
                AuthScreen(
                    state = authState,
                    registrationEnabled = config.registrationEnabled,
                    appName = config.appName,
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
            } else {
                MaintenanceScreen(
                    message = config.maintenanceMessage,
                    appName = config.appName,
                    isSignedIn = authState.isSignedIn,
                    isRefreshing = remoteConfigState.isRefreshing,
                    onRetry = { remoteConfigViewModel.refreshConfig() },
                    onAdminLogin = {
                        if (authState.isSignedIn) {
                            authViewModel.signOut()
                        }
                        bypassMaintenanceLogin = true
                    },
                    onSignOut = {
                        bypassMaintenanceLogin = false
                        authViewModel.signOut()
                    }
                )
            }
        }

        authState.isSignedIn -> {
            when {
                showAdmin && remoteConfigState.isAdmin -> AdminScreen(
                    state = remoteConfigState,
                    onPublish = remoteConfigViewModel::publishConfig,
                    onRollback = remoteConfigViewModel::rollbackToVersion,
                    onLoadHistory = remoteConfigViewModel::loadHistory,
                    onRefresh = remoteConfigViewModel::refreshConfig,
                    onClearMessages = remoteConfigViewModel::clearMessages,
                    onBack = { showAdmin = false }
                )

                showProfile -> ProfileScreen(
                    state = profileState,
                    onLoadProfile = profileViewModel::loadProfile,
                    onFullNameChange = profileViewModel::onFullNameChange,
                    onUsernameChange = profileViewModel::onUsernameChange,
                    onAboutChange = profileViewModel::onAboutChange,
                    onPhoneChange = profileViewModel::onPhoneChange,
                    onPhoneCountryChange = profileViewModel::onPhoneCountryChange,
                    onUpdatePrivacy = profileViewModel::updatePrivacy,
                    onSave = profileViewModel::saveProfile,
                    onResetFields = profileViewModel::resetEditFields,
                    onAvatarPicked = profileViewModel::uploadAvatar,
                    onSignOut = {
                        showProfile = false
                        chatViewModel.closeChat()
                        chatPartner = null
                        otherUsernameToView = null
                        otherProfileViewModel.clear()
                        contactsViewModel.reset()
                        conversationsViewModel.reset()
                        authViewModel.signOut()
                    },
                    onBack = { showProfile = false }
                )

                otherUsernameToView != null -> OtherProfileScreen(
                    state = otherProfileState,
                    onMessage = { profile ->
                        chatViewModel.openChat(profile)
                        chatPartner = profile
                        otherUsernameToView = null
                        otherProfileViewModel.clear()
                    },
                    onBlock = otherProfileViewModel::blockUser,
                    onUnblock = otherProfileViewModel::unblockUser,
                    onReport = otherProfileViewModel::reportUser,
                    onBack = {
                        otherUsernameToView = null
                        otherProfileViewModel.clear()
                    }
                )

                chatPartner != null -> ChatScreen(
                    state = chatState,
                    mediaEnabled = config.features.mediaMessages,
                    onOpenOtherProfile = openOtherProfile,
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
                    remoteConfig = config,
                    isAdmin = remoteConfigState.isAdmin,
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
                    onOpenOtherProfile = openOtherProfile,
                    onOpenProfile = { showProfile = true },
                    onOpenSettings = { showProfile = true },
                    onOpenAdmin = { showAdmin = true }
                )
            }
        }

        else -> AuthScreen(
            state = authState,
            registrationEnabled = config.registrationEnabled,
            appName = config.appName,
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

@Composable
private fun MaintenanceScreen(
    message: String,
    appName: String,
    isSignedIn: Boolean,
    isRefreshing: Boolean,
    onRetry: () -> Unit,
    onAdminLogin: () -> Unit,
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
                text = appName.uppercase(),
                color = Color(0xFFFFD700),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp
            )
            Text(
                text = "Maintenance Mode",
                color = Color(0xFFFF5252),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 12.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = message,
                color = Color(0xFFCCCCCC),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRetry,
                enabled = !isRefreshing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFD700),
                    contentColor = Color.Black
                )
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        color = Color.Black,
                        strokeWidth = 2.dp,
                        modifier = Modifier.height(20.dp)
                    )
                } else {
                    Text("RETRY", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isSignedIn) {
                TextButton(onClick = onSignOut) {
                    Text("Sign out", color = Color(0xFFFF5252))
                }
            } else {
                TextButton(onClick = onAdminLogin) {
                    Text("Admin sign in", color = Color(0xFF39FF14))
                }
            }
        }
    }
}
