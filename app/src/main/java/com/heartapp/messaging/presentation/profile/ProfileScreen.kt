package com.heartapp.messaging.presentation.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.heartapp.messaging.presentation.components.Country
import com.heartapp.messaging.presentation.components.CountryCodeSelector
import com.heartapp.messaging.presentation.components.generateQrCodeBitmap

private val ObsidianBlack = Color(0xFF000000)
private val SurfaceBlack = Color(0xFF121212)
private val MetallicGold = Color(0xFFFFD700)
private val NeonGreen = Color(0xFF39FF14)
private val ErrorRed = Color(0xFFFF5252)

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

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(ObsidianBlack, Color(0xFF0A0A0A), ObsidianBlack)
    )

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
            containerColor = SurfaceBlack,
            title = {
                Text(
                    text = "HEARTAPP QR Code",
                    color = MetallicGold,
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
                        color = NeonGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(260.dp)
                                .background(Color.White, RoundedCornerShape(12.dp))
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
                            color = ErrorRed,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = profileLink,
                        color = Color(0xFFAAAAAA),
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrDialog = false }) {
                    Text("Close", color = MetallicGold, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (onBack != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    TextButton(onClick = onBack) {
                        Text(
                            text = "← Back",
                            color = NeonGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = "HEARTAPP",
                color = MetallicGold,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp
            )
            Text(
                text = "Profile",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (state.isLoading) {
                CircularProgressIndicator(color = NeonGreen)
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(SurfaceBlack),
                    contentAlignment = Alignment.Center
                ) {
                    if (!state.avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = state.avatarUrl,
                            contentDescription = "Profile picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = state.fullName
                                .trim()
                                .take(1)
                                .uppercase()
                                .ifBlank { "H" },
                            color = MetallicGold,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (state.isUploadingAvatar) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x88000000)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = NeonGreen,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = { imagePicker.launch("image/*") },
                    enabled = !state.isUploadingAvatar
                ) {
                    Text(
                        text = if (state.isUploadingAvatar) "UPLOADING..." else "CHANGE PHOTO",
                        color = NeonGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = state.email ?: "",
                    color = Color(0xFFAAAAAA),
                    fontSize = 13.sp
                )

                if (state.phone.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${state.phoneCountry.flag} ${state.phoneCountry.dialCode} ${state.phone}",
                        color = Color(0xFFCCCCCC),
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!editing) {
                    Text(
                        text = state.fullName.ifBlank { "HEARTAPP User" },
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "@${state.username.ifBlank { "username" }}",
                        color = MetallicGold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = state.about.ifBlank { "No bio yet" },
                        color = Color(0xFFCCCCCC),
                        fontSize = 14.sp
                    )

                    if (profileLink.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = profileLink,
                            color = Color(0xFF888888),
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            copyFeedback = null
                            editing = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MetallicGold,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        Text("EDIT PROFILE", fontWeight = FontWeight.Bold)
                    }

                    if (profileLink.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(profileLink))
                                    copyFeedback = "Profile link copied"
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = NeonGreen
                                )
                            ) {
                                Text("COPY LINK", fontWeight = FontWeight.SemiBold)
                            }

                            OutlinedButton(
                                onClick = {
                                    copyFeedback = null
                                    shareProfile(context, state.fullName, cleanUsername, profileLink)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MetallicGold
                                )
                            ) {
                                Text("SHARE", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = {
                                copyFeedback = null
                                showQrDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White
                            )
                        ) {
                            Text("SHOW QR CODE", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (copyFeedback != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = copyFeedback!!,
                            color = NeonGreen,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "PRIVACY SETTINGS",
                        color = MetallicGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    PrivacyToggleRow(
                        title = "Show online status",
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
                    PrivacyToggleRow(
                        title = "Show last seen",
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
                    PrivacyToggleRow(
                        title = "Show profile picture",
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
                    PrivacyToggleRow(
                        title = "Show about / bio",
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
                } else {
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
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onSave,
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MetallicGold,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                color = ObsidianBlack,
                                strokeWidth = 2.dp,
                                modifier = Modifier.height(22.dp)
                            )
                        } else {
                            Text("SAVE PROFILE", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            onResetFields()
                            editing = false
                        },
                        enabled = !state.isSaving
                    ) {
                        Text("Cancel", color = Color(0xFFAAAAAA))
                    }
                }
            }

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = state.errorMessage,
                    color = ErrorRed,
                    fontSize = 13.sp
                )
            }

            if (state.successMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = state.successMessage,
                    color = NeonGreen,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                )
            ) {
                Text("SIGN OUT")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PrivacyToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBlack,
                checkedTrackColor = NeonGreen,
                uncheckedThumbColor = Color(0xFF888888),
                uncheckedTrackColor = SurfaceBlack
            )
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
