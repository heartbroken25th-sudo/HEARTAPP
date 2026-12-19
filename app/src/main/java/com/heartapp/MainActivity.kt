package com.heartapp.messaging

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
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
import com.heartapp.messaging.presentation.security.BiometricLockScreen
import com.heartapp.messaging.presentation.settings.SettingsScreen
import com.heartapp.messaging.presentation.settings.SettingsViewModel
import com.heartapp.messaging.presentation.theme.HeartBackground
import com.heartapp.messaging.presentation.theme.HeartBrushes
import com.heartapp.messaging.presentation.theme.HeartColors
import com.heartapp.messaging.presentation.theme.HeartGlassCard
import com.heartapp.messaging.presentation.theme.HeartGlowButton
import com.heartapp.messaging.repositories.ProfileRepository
import com.heartapp.messaging.services.AppSettingsCache
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {

    private lateinit var settingsCache: AppSettingsCache
    private val presenceRepository = ProfileRepository()
    private val deepLinkUsername = mutableStateOf<String?>(null)
    private val lockedState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settingsCache = AppSettingsCache(this)
        if (settingsCache.biometricLockEnabled) {
            lockedState.value = true
        }
        handleIncomingIntent(intent)
        setContent {
            Box(modifier = Modifier.fillMaxSize()) {
                HeartAppRoot(
                    deepLinkUsername = deepLinkUsername.value,
                    onDeepLinkConsumed = { deepLinkUsername.value = null }
                )
                if (lockedState.value) {
                    BackHandler { }
                    BiometricLockScreen(
                        appName = "HEARTAPP",
                        onAuthenticated = { lockedState.value = false },
                        onDisableLock = {
                            settingsCache.biometricLockEnabled = false
                            lockedState.value = false
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        updatePresence(online = true)
    }

    override fun onStop() {
        super.onStop()
        if (settingsCache.biometricLockEnabled) {
            lockedState.value = true
        }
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
    otherProfileViewModel: OtherProfileViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val context = LocalContext.current

    val authState by authViewModel.uiState.collectAsState()
    val profileState by profileViewModel.uiState.collectAsState()
    val contactsState by contactsViewModel.uiState.collectAsState()
    val chatState by chatViewModel.uiState.collectAsState()
    val conversationsState by conversationsViewModel.uiState.collectAsState()
    val remoteConfigState by remoteConfigViewModel.uiState.collectAsState()
    val otherProfileState by otherProfileViewModel.uiState.collectAsState()
    val settingsState by settingsViewModel.uiState.collectAsState()

    var showProfile by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showAdmin by rememberSaveable { mutableStateOf(false) }
    var bypassMaintenanceLogin by rememberSaveable { mutableStateOf(false) }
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
            showSettings = false
            showProfile = false
            showAdmin = false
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
                BackHandler { bypassMaintenanceLogin = false }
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
                showAdmin && remoteConfigState.isAdmin -> {
                    BackHandler { showAdmin = false }
                    AdminScreen(
                        state = remoteConfigState,
                        onPublish = remoteConfigViewModel::publishConfig,
                        onRollback = remoteConfigViewModel::rollbackToVersion,
                        onLoadHistory = remoteConfigViewModel::loadHistory,
                        onRefresh = remoteConfigViewModel::refreshConfig,
                        onClearMessages = remoteConfigViewModel::clearMessages,
                        onBack = { showAdmin = false }
                    )
                }

                showSettings -> {
                    BackHandler { showSettings = false }
                    SettingsScreen(
                        appName = config.appName.ifBlank { "HEARTAPP" },
                        appVersion = BuildConfig.VERSION_NAME,
                        isAdmin = remoteConfigState.isAdmin,
                        fullName = profileState.fullName.ifBlank { null },
                        username = profileState.username.ifBlank { null },
                        email = profileState.email,
                        avatarUrl = profileState.avatarUrl,
                        settingsState = settingsState,
                        onWallpaperChange = settingsViewModel::setWallpaper,
                        onFontSizeChange = settingsViewModel::setFontSize,
                        onBiometricChange = settingsViewModel::setBiometricLock,
                        onChatWithOwner = {
                            chatViewModel.openOwnerChat(
                                onFailure = { message ->
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                },
                                onSuccess = {
                                    showSettings = false
                                }
                            )
                        },
                        onOpenProfile = {
                            showSettings = false
                            showProfile = true
                        },
                        onOpenAdmin = {
                            showSettings = false
                            showAdmin = true
                        },
                        onBack = { showSettings = false },
                        onSignOut = {
                            showSettings = false
                            showProfile = false
                            showAdmin = false
                            chatViewModel.closeChat()
                            otherUsernameToView = null
                            otherProfileViewModel.clear()
                            contactsViewModel.reset()
                            conversationsViewModel.reset()
                            authViewModel.signOut()
                        }
                    )
                }

                showProfile -> {
                    BackHandler { showProfile = false }
                    ProfileScreen(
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
                            showSettings = false
                            showAdmin = false
                            chatViewModel.closeChat()
                            otherUsernameToView = null
                            otherProfileViewModel.clear()
                            contactsViewModel.reset()
                            conversationsViewModel.reset()
                            authViewModel.signOut()
                        },
                        onBack = { showProfile = false }
                    )
                }

                otherUsernameToView != null -> {
                    BackHandler {
                        otherUsernameToView = null
                        otherProfileViewModel.clear()
                    }
                    OtherProfileScreen(
                        state = otherProfileState,
                        onMessage = { profile ->
                            chatViewModel.openChat(profile)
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
                }

                chatState.otherUser != null -> {
                    BackHandler {
                        chatViewModel.closeChat()
                        conversationsViewModel.loadConversations()
                    }
                    ChatScreen(
                        state = chatState,
                        mediaEnabled = config.features.mediaMessages,
                        wallpaperStyle = settingsState.wallpaperStyle,
                        fontSizeSp = settingsState.chatFontSizeSp,
                        onOpenOtherProfile = openOtherProfile,
                        onInputChange = chatViewModel::onInputChange,
                        onSend = chatViewModel::sendMessage,
                        onImagePicked = chatViewModel::sendImage,
                        onBack = {
                            chatViewModel.closeChat()
                            conversationsViewModel.loadConversations()
                        }
                    )
                }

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
                    },
                    onOpenConversation = { summary ->
                        val profile = UserProfile(
                            id = summary.otherUserId,
                            username = summary.otherUsername,
                            fullName = summary.otherFullName,
                            avatarUrl = summary.otherAvatarUrl
                        )
                        chatViewModel.openChat(profile)
                    },
                    onOpenOtherProfile = openOtherProfile,
                    onOpenProfile = { showProfile = true },
                    onOpenSettings = { showSettings = true },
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
    HeartBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(HeartColors.GlassNavy)
                        .border(2.5.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "HEARTAPP",
                        tint = HeartColors.ElectricBlue,
                        modifier = Modifier.size(46.dp)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "HEARTAPP",
                    color = HeartColors.TextWhite,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Secure Messaging",
                    color = HeartColors.CyanGlow,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(26.dp))

                CircularProgressIndicator(
                    color = HeartColors.ElectricBlue,
                    strokeWidth = 3.dp
                )
            }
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
    HeartBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            HeartGlassCard(contentPadding = 24) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(HeartColors.GlassNavyLight)
                            .border(2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Maintenance",
                            tint = HeartColors.CyanGlow,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = appName.uppercase().ifBlank { "HEARTAPP" },
                        color = HeartColors.TextWhite,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "MAINTENANCE MODE",
                        color = HeartColors.NeonPurple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = message,
                        color = HeartColors.TextSoftGrey,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    HeartGlowButton(
                        text = if (isRefreshing) "CHECKING..." else "RETRY",
                        icon = Icons.Filled.Refresh,
                        onClick = onRetry,
                        enabled = !isRefreshing,
                        modifier = Modifier.fillMaxWidth(),
                        filled = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isSignedIn) {
                        TextButton(onClick = onSignOut) {
                            Text(
                                text = "Sign out",
                                color = HeartColors.ErrorRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        TextButton(onClick = onAdminLogin) {
                            Text(
                                text = "Admin sign in",
                                color = HeartColors.CyanGlow,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
