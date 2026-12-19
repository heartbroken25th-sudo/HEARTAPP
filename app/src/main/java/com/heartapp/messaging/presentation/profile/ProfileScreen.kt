package com.heartapp.messaging.presentation.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.heartapp.messaging.presentation.components.Country
import com.heartapp.messaging.presentation.components.CountryCodeSelector
import com.heartapp.messaging.presentation.components.generateQrCodeBitmap
import com.heartapp.messaging.presentation.theme.HeartBackground
import com.heartapp.messaging.presentation.theme.HeartBrushes
import com.heartapp.messaging.presentation.theme.HeartColors
import com.heartapp.messaging.presentation.theme.HeartGlassCard
import com.heartapp.messaging.presentation.theme.HeartGlowButton
import com.heartapp.messaging.presentation.theme.HeartSectionHeader
import com.heartapp.messaging.presentation.theme.HeartToggle
import com.heartapp.messaging.presentation.theme.PillShape

private const val PROFILE_BASE_URL = "heartapp://u/"

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onLoadProfile: () -> Unit,
    onFullNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onAboutChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPhoneCountryChange: (Country) -> Unit,
    onUpdatePrivacy: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onSave: () -> Unit,
    onResetFields: () -> Unit,
    onAvatarPicked: (ByteArray, String) -> Unit,
    onSignOut: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    var editing by remember { mutableStateOf(false) }
    var copyFeedback by remember { mutableStateOf<String?>(null) }
    var showQrDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val bytes = readUriBytes(context, uri)
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            if (bytes != null && bytes.isNotEmpty()) {
                onAvatarPicked(bytes, mimeType)
            }
        }
    }

    LaunchedEffect(Unit) {
        onLoadProfile()
    }

    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            editing = false
        }
    }

    val cleanUsername = state.username.trim().lowercase()
    val profileLink = if (cleanUsername.isNotBlank()) {
        "$PROFILE_BASE_URL$cleanUsername"
    } else {
        ""
    }

    if (showQrDialog && profileLink.isNotBlank()) {
        val qrBitmap = remember(profileLink) {
            generateQrCodeBitmap(profileLink)
        }

        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            containerColor = HeartColors.CardSurface,
            title = {
                Text(
                    text = "HEARTAPP QR Code",
                    color = HeartColors.CyanGlow,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "@$cleanUsername",
                        color = HeartColors.ElectricBlue,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(260.dp)
                                .background(Color.White, RoundedCornerShape(14.dp))
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qrBitmap,
                                contentDescription = "Profile QR code",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Text(
                            text = "Could not generate QR code",
                            color = HeartColors.ErrorRed,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = profileLink,
                        color = HeartColors.TextSoftGrey,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrDialog = false }) {
                    Text("Close", color = HeartColors.CyanGlow, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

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
                        .clickable(enabled = onBack != null) { onBack?.invoke() }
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
                    text = "HEARTAPP",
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
                        .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape)
                        .clickable(enabled = !state.isLoading) {
                            copyFeedback = null
                            editing = !editing
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (editing) Icons.Filled.Check else Icons.Filled.Edit,
                        contentDescription = "Edit",
                        tint = HeartColors.TextWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = HeartColors.ElectricBlue)
                }
            } else if (!editing) {
                // ===== VIEW MODE (Reference Image 2) =====

                // Avatar + identity row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clickable { imagePicker.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(HeartColors.CardSurface)
                                .border(2.5.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!state.avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = state.avatarUrl,
                                    contentDescription = "Profile picture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(88.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                Text(
                                    text = state.fullName
                                        .trim()
                                        .take(1)
                                        .uppercase()
                                        .ifBlank { "H" },
                                    color = HeartColors.CyanGlow,
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Online dot
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(HeartColors.OnlineGreen)
                                .border(2.5.dp, HeartColors.MidnightBlack, CircleShape)
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                        )

                        if (state.isUploadingAvatar) {
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x88000000)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = HeartColors.CyanGlow,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = state.fullName.ifBlank { "HEARTAPP User" },
                                color = HeartColors.TextWhite,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Verified",
                                tint = HeartColors.ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = "@${state.username.ifBlank { "username" }}",
                            color = HeartColors.ElectricBlue,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Online pill
                        Row(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(HeartColors.GlassNavy)
                                .border(1.dp, HeartColors.OnlineGreen, PillShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(HeartColors.OnlineGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Online",
                                color = HeartColors.OnlineGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "\"${state.about.ifBlank { "No bio yet" }}\"",
                                color = HeartColors.TextSoftGrey,
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit bio",
                                tint = HeartColors.ElectricBlue,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        copyFeedback = null
                                        editing = true
                                    }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Stats glass card
                HeartGlassCard(contentPadding = 14) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatColumn(icon = Icons.Filled.Person, value = "0", label = "Friends")
                        StatColumn(icon = Icons.Filled.Star, value = "0", label = "Followers")
                        StatColumn(icon = Icons.Filled.ThumbUp, value = "0", label = "Following")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2x2 glowing action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeartGlowButton(
                        text = "Edit Profile",
                        icon = Icons.Filled.Edit,
                        onClick = {
                            copyFeedback = null
                            editing = true
                        },
                        modifier = Modifier.weight(1f),
                        filled = false
                    )
                    HeartGlowButton(
                        text = "Share Profile",
                        icon = Icons.Filled.Share,
                        onClick = {
                            copyFeedback = null
                            shareProfile(context, state.fullName, cleanUsername, profileLink)
                        },
                        enabled = profileLink.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        filled = false
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeartGlowButton(
                        text = "Copy Link",
                        icon = Icons.Filled.List,
                        onClick = {
                            clipboardManager.setText(AnnotatedString(profileLink))
                            copyFeedback = "Profile link copied"
                        },
                        enabled = profileLink.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        filled = false
                    )
                    HeartGlowButton(
                        text = "Show QR Code",
                        icon = Icons.Filled.Search,
                        onClick = {
                            copyFeedback = null
                            showQrDialog = true
                        },
                        enabled = profileLink.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        filled = false
                    )
                }

                if (copyFeedback != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = copyFeedback!!,
                        color = HeartColors.OnlineGreen,
                        fontSize = 13.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Account Information glass card
                HeartGlassCard(contentPadding = 16) {
                    HeartSectionHeader(title = "Account Information")
                    Spacer(modifier = Modifier.height(12.dp))

                    InfoRow(
                        icon = Icons.Filled.Email,
                        label = "Email",
                        value = state.email ?: "—"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoRow(
                        icon = Icons.Filled.Phone,
                        label = "Phone",
                        value = if (state.phone.isNotBlank()) {
                            "${state.phoneCountry.flag} ${state.phoneCountry.dialCode} ${state.phone}"
                        } else {
                            "Not set"
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoRow(
                        icon = Icons.Filled.Person,
                        label = "Username",
                        value = "@${state.username.ifBlank { "username" }}"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoRow(
                        icon = Icons.Filled.Lock,
                        label = "Profile Link",
                        value = profileLink.ifBlank { "—" },
                        valueColor = HeartColors.ElectricBlue
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Privacy & Visibility glass card
                HeartGlassCard(contentPadding = 16) {
                    HeartSectionHeader(title = "Privacy & Visibility")
                    Spacer(modifier = Modifier.height(12.dp))

                    PrivacyRow(
                        icon = Icons.Filled.Search,
                        title = "Show Online Status",
                        subtitle = "Let others see when you are online",
                        checked = state.showOnline,
                        onCheckedChange = {
                            onUpdatePrivacy(
                                it,
                                state.showLastSeen,
                                state.showAvatar,
                                state.showAbout
                            )
                        }
                    )
                    PrivacyRow(
                        icon = Icons.Filled.RefreshIconFallback(),
                        title = "Show Last Seen",
                        subtitle = "Let others see your last seen time",
                        checked = state.showLastSeen,
                        onCheckedChange = {
                            onUpdatePrivacy(
                                state.showOnline,
                                it,
                                state.showAvatar,
                                state.showAbout
                            )
                        }
                    )
                    PrivacyRow(
                        icon = Icons.Filled.Person,
                        title = "Show Profile Picture",
                        subtitle = "Let others see your profile picture",
                        checked = state.showAvatar,
                        onCheckedChange = {
                            onUpdatePrivacy(
                                state.showOnline,
                                state.showLastSeen,
                                it,
                                state.showAbout
                            )
                        }
                    )
                    PrivacyRow(
                        icon = Icons.Filled.Info,
                        title = "Show About / Bio",
                        subtitle = "Let others see your about section",
                        checked = state.showAbout,
                        onCheckedChange = {
                            onUpdatePrivacy(
                                state.showOnline,
                                state.showLastSeen,
                                state.showAvatar,
                                it
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Sign out glowing button
                HeartGlowButton(
                    text = "Sign Out",
                    icon = Icons.Filled.ExitToApp,
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth(),
                    filled = false
                )

                Spacer(modifier = Modifier.height(28.dp))
            } else {
                // ===== EDIT MODE =====
                Text(
                    text = "EDIT PROFILE",
                    color = HeartColors.CyanGlow,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 6.dp, bottom = 14.dp)
                )

                ProfileField(
                    value = state.fullName,
                    onValueChange = onFullNameChange,
                    label = "Full name"
                )
                Spacer(modifier = Modifier.height(12.dp))
                ProfileField(
                    value = state.username,
                    onValueChange = onUsernameChange,
                    label = "Username"
                )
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
                    ProfileField(
                        value = state.phone,
                        onValueChange = onPhoneChange,
                        label = "Phone number",
                        keyboardType = KeyboardType.Phone,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                ProfileField(
                    value = state.about,
                    onValueChange = onAboutChange,
                    label = "About / bio"
                )

                Spacer(modifier = Modifier.height(18.dp))

                HeartGlowButton(
                    text = if (state.isSaving) "SAVING..." else "SAVE PROFILE",
                    icon = Icons.Filled.Check,
                    onClick = onSave,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    filled = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        onResetFields()
                        editing = false
                    },
                    enabled = !state.isSaving,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Cancel", color = HeartColors.TextSoftGrey)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.errorMessage,
                    color = HeartColors.ErrorRed,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            if (state.successMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.successMessage,
                    color = HeartColors.OnlineGreen,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatColumn(
    icon: ImageVector,
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = HeartColors.ElectricBlue,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = HeartColors.TextWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = HeartColors.TextSoftGrey,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = HeartColors.TextWhite
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = HeartColors.ElectricBlue,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            color = HeartColors.TextSoftGrey,
            fontSize = 13.sp,
            modifier = Modifier.width(85.dp)
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PrivacyRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = HeartColors.CyanGlow,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = HeartColors.TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = HeartColors.TextSoftGrey,
                fontSize = 11.sp
            )
        }
        HeartToggle(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

private fun shareProfile(
    context: Context,
    fullName: String,
    username: String,
    profileLink: String
) {
    val shareText = buildString {
        appendLine("Connect with me on HEARTAPP")
        if (fullName.isNotBlank()) appendLine("Name: ${fullName.trim()}")
        if (username.isNotBlank()) appendLine("Username: @$username")
        append(profileLink)
    }

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "HEARTAPP Profile")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }

    context.startActivity(Intent.createChooser(sendIntent, "Share HEARTAPP profile"))
}

private fun readUriBytes(context: Context, uri: Uri): ByteArray? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.readBytes()
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun ProfileField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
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
