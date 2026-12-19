package com.heartapp.messaging.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartapp.messaging.presentation.theme.HeartBackground
import com.heartapp.messaging.presentation.theme.HeartBrushes
import com.heartapp.messaging.presentation.theme.HeartColors
import com.heartapp.messaging.presentation.theme.HeartDefaultAvatar
import com.heartapp.messaging.presentation.theme.HeartGlassCard
import com.heartapp.messaging.presentation.theme.HeartGlowButton
import com.heartapp.messaging.presentation.theme.HeartSectionHeader
import com.heartapp.messaging.presentation.theme.HeartToggle
import com.heartapp.messaging.presentation.theme.PillShape
import com.heartapp.messaging.services.AppSettingsCache

private data class WallpaperOption(
    val key: String,
    val label: String,
    val gradient: Brush
)

private val wallpaperOptions = listOf(
    WallpaperOption(
        AppSettingsCache.WALLPAPER_DEFAULT,
        "Midnight Blue",
        Brush.verticalGradient(
            listOf(
                Color(0xFF04060D),
                Color(0xFF070D20),
                Color(0xFF0A1230),
                Color(0xFF05070E)
            )
        )
    ),
    WallpaperOption(
        AppSettingsCache.WALLPAPER_NEBULA,
        "Nebula Purple",
        Brush.verticalGradient(
            listOf(
                Color(0xFF0A0525),
                Color(0xFF1A0A3E),
                Color(0xFF0D0520)
            )
        )
    ),
    WallpaperOption(
        AppSettingsCache.WALLPAPER_OCEAN,
        "Ocean Blue",
        Brush.verticalGradient(
            listOf(
                Color(0xFF041224),
                Color(0xFF0A2A4D),
                Color(0xFF041628)
            )
        )
    ),
    WallpaperOption(
        AppSettingsCache.WALLPAPER_MIDNIGHT,
        "Pure Midnight",
        Brush.verticalGradient(
            listOf(
                Color(0xFF020305),
                Color(0xFF030408),
                Color(0xFF020305)
            )
        )
    ),
    WallpaperOption(
        AppSettingsCache.WALLPAPER_AURORA,
        "Aurora Green",
        Brush.verticalGradient(
            listOf(
                Color(0xFF021B1C),
                Color(0xFF0A3A3D),
                Color(0xFF062024)
            )
        )
    )
)

private val fontSizeOptions = listOf(
    13 to "Small",
    15 to "Normal",
    17 to "Large",
    19 to "Extra Large"
)

@Composable
fun SettingsScreen(
    appName: String,
    appVersion: String,
    isAdmin: Boolean,
    fullName: String?,
    username: String?,
    email: String?,
    avatarUrl: String?,
    settingsState: SettingsUiState,
    onWallpaperChange: (String) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAdmin: () -> Unit,
    onBack: () -> Unit,
    onSignOut: () -> Unit
) {
    var showWallpaperDialog by remember { mutableStateOf(false) }
    var showFontSizeDialog by remember { mutableStateOf(false) }
    var showOwnerDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showBiometricInfoDialog by remember { mutableStateOf(false) }

    // ---- Dialogs ----

    if (showWallpaperDialog) {
        AlertDialog(
            onDismissRequest = { showWallpaperDialog = false },
            containerColor = HeartColors.CardSurface,
            title = {
                Text("Chat Wallpaper", color = HeartColors.CyanGlow, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    wallpaperOptions.forEach { option ->
                        val selected = option.key == settingsState.wallpaperStyle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onWallpaperChange(option.key)
                                    showWallpaperDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(option.gradient)
                                    .border(1.5.dp, HeartBrushes.cyanToPurpleBorder, RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = option.label,
                                color = HeartColors.TextWhite,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = HeartColors.OnlineGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWallpaperDialog = false }) {
                    Text("Close", color = HeartColors.CyanGlow, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showFontSizeDialog) {
        AlertDialog(
            onDismissRequest = { showFontSizeDialog = false },
            containerColor = HeartColors.CardSurface,
            title = {
                Text("Chat Text Size", color = HeartColors.CyanGlow, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    fontSizeOptions.forEach { (size, label) ->
                        val selected = size == settingsState.chatFontSizeSp
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onFontSizeChange(size)
                                    showFontSizeDialog = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                color = HeartColors.TextWhite,
                                fontSize = size.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = HeartColors.OnlineGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontSizeDialog = false }) {
                    Text("Close", color = HeartColors.CyanGlow, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showOwnerDialog) {
        AlertDialog(
            onDismissRequest = { showOwnerDialog = false },
            containerColor = HeartColors.CardSurface,
            title = {
                Text("Chat with Owner", color = HeartColors.CyanGlow, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Chat with the HEARTAPP owner is coming in the next update. You will be able to message the owner directly inside the app, and replies will arrive in your HEARTAPP inbox.",
                    color = HeartColors.TextSoftGrey,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showOwnerDialog = false }) {
                    Text("OK", color = HeartColors.CyanGlow, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = HeartColors.CardSurface,
            title = {
                Text("Help & About", color = HeartColors.CyanGlow, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text = "$appName $appVersion",
                        color = HeartColors.TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "HEARTAPP is a native Android secure messaging app built with Kotlin and Jetpack Compose, backed by Supabase Authentication, PostgreSQL, Storage, and Realtime.",
                        color = HeartColors.TextSoftGrey,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Privacy settings, blocked users, chat wallpapers, text size and more live in this Settings screen and inside your Profile.",
                        color = HeartColors.TextSoftGrey,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Close", color = HeartColors.CyanGlow, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showBiometricInfoDialog) {
        AlertDialog(
            onDismissRequest = { showBiometricInfoDialog = false },
            containerColor = HeartColors.CardSurface,
            title = {
                Text("Biometric App Lock", color = HeartColors.CyanGlow, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "When enabled, HEARTAPP will ask for your fingerprint or face every time the app is opened. The actual fingerprint/face prompt will be added in the next update. Your preference is already saved.",
                    color = HeartColors.TextSoftGrey,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showBiometricInfoDialog = false }) {
                    Text("OK", color = HeartColors.CyanGlow, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = HeartColors.CardSurface,
            title = {
                Text("Sign Out", color = HeartColors.CyanGlow, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Are you sure you want to sign out of HEARTAPP?",
                    color = HeartColors.TextSoftGrey,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSignOutDialog = false
                    onSignOut()
                }) {
                    Text("SIGN OUT", color = HeartColors.ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel", color = HeartColors.TextSoftGrey)
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = HeartColors.CardSurface,
            title = {
                Text("Delete Account", color = HeartColors.ErrorRed, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Permanent account deletion will be available in an upcoming update. For now, please contact the HEARTAPP owner to request deletion. You can sign out at any time using the button below.",
                    color = HeartColors.TextSoftGrey,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("OK", color = HeartColors.CyanGlow, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // ---- Screen ----

    HeartBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(PillShape)
                        .clickable(onClick = onBack)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = HeartColors.CyanGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Back",
                        color = HeartColors.TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "SETTINGS",
                    color = HeartColors.TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(HeartColors.GlassNavy)
                        .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = HeartColors.CyanGlow,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Account card
            HeartGlassCard(contentPadding = 14) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenProfile),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(HeartColors.CardSurface)
                            .border(1.8.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!avatarUrl.isNullOrBlank()) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(
                                    id = com.heartapp.messaging.R.drawable.ic_heartapp_mark
                                ),
                                contentDescription = null,
                                modifier = Modifier.size(0.dp)
                            )
                            coil.compose.AsyncImage(
                                model = avatarUrl,
                                contentDescription = "Profile picture",
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            HeartDefaultAvatar(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fullName?.ifBlank { "HEARTAPP User" } ?: "HEARTAPP User",
                            color = HeartColors.TextWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "@${username?.ifBlank { "username" } ?: "username"}",
                            color = HeartColors.ElectricBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!email.isNullOrBlank()) {
                            Text(
                                text = email,
                                color = HeartColors.TextSoftGrey,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit profile",
                        tint = HeartColors.CyanGlow,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Privacy & Security
            HeartSectionHeader(title = "Privacy & Security")
            Spacer(modifier = Modifier.height(10.dp))

            HeartGlassCard(contentPadding = 14) {
                SettingRow(
                    icon = Icons.Filled.Lock,
                    title = "Privacy Settings",
                    subtitle = "Online status, last seen, profile picture, bio",
                    onClick = onOpenProfile
                )
                SettingDivider()
                SettingRow(
                    icon = Icons.Filled.Person,
                    title = "Blocked Contacts",
                    subtitle = "Manage blocked users",
                    onClick = { showHelpDialog = true }
                )
                SettingDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Biometric lock",
                        tint = HeartColors.CyanGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Biometric App Lock",
                            color = HeartColors.TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Ask for fingerprint or face every time",
                            color = HeartColors.TextSoftGrey,
                            fontSize = 12.sp
                        )
                    }
                    HeartToggle(
                        checked = settingsState.biometricLockEnabled,
                        onCheckedChange = {
                            onBiometricChange(it)
                            if (it) showBiometricInfoDialog = true
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chats
            HeartSectionHeader(title = "Chats")
            Spacer(modifier = Modifier.height(10.dp))

            HeartGlassCard(contentPadding = 14) {
                SettingRow(
                    icon = Icons.Filled.Refresh,
                    title = "Chat Wallpaper",
                    subtitle = wallpaperLabel(settingsState.wallpaperStyle),
                    onClick = { showWallpaperDialog = true }
                )
                SettingDivider()
                SettingRow(
                    icon = Icons.Filled.List,
                    title = "Text Size",
                    subtitle = fontSizeLabel(settingsState.chatFontSizeSp),
                    onClick = { showFontSizeDialog = true }
                )
                SettingDivider()
                SettingRow(
                    icon = Icons.Filled.Email,
                    title = "Chat with Owner",
                    subtitle = "Message the HEARTAPP owner directly",
                    onClick = { showOwnerDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // About
            HeartSectionHeader(title = "About")
            Spacer(modifier = Modifier.height(10.dp))

            HeartGlassCard(contentPadding = 14) {
                SettingRow(
                    icon = Icons.Filled.Info,
                    title = "$appName",
                    subtitle = "Version $appVersion",
                    onClick = { showHelpDialog = true }
                )

                if (isAdmin) {
                    SettingDivider()
                    SettingRow(
                        icon = Icons.Filled.Settings,
                        title = "Admin Control Centre",
                        subtitle = "Remote config, features, maintenance",
                        onClick = onOpenAdmin
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sign out
            HeartGlowButton(
                text = "SIGN OUT",
                icon = Icons.Filled.ExitToApp,
                onClick = { showSignOutDialog = true },
                modifier = Modifier.fillMaxWidth(),
                filled = false
            )

            Spacer(modifier = Modifier.height(10.dp))

            HeartGlowButton(
                text = "DELETE ACCOUNT",
                icon = Icons.Filled.Info,
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth(),
                filled = false
            )

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = HeartColors.CyanGlow,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = HeartColors.TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = HeartColors.TextSoftGrey,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = HeartColors.TextMuted,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun SettingDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .height(1.dp)
            .background(HeartBrushes.cyanToPurpleBorder)
            .clip(RoundedCornerShape(1.dp))
    )
}

private fun wallpaperLabel(key: String): String = when (key) {
    AppSettingsCache.WALLPAPER_NEBULA -> "Nebula Purple"
    AppSettingsCache.WALLPAPER_OCEAN -> "Ocean Blue"
    AppSettingsCache.WALLPAPER_MIDNIGHT -> "Pure Midnight"
    AppSettingsCache.WALLPAPER_AURORA -> "Aurora Green"
    else -> "Midnight Blue (default)"
}

private fun fontSizeLabel(size: Int): String = when (size) {
    13 -> "Small"
    17 -> "Large"
    19 -> "Extra Large"
    else -> "Normal"
}
