package com.heartapp.messaging.presentation.profile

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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.presentation.theme.HeartBackground
import com.heartapp.messaging.presentation.theme.HeartBrushes
import com.heartapp.messaging.presentation.theme.HeartColors
import com.heartapp.messaging.presentation.theme.HeartGlassCard
import com.heartapp.messaging.presentation.theme.HeartGlowButton
import com.heartapp.messaging.presentation.theme.HeartSectionHeader
import com.heartapp.messaging.presentation.theme.PillShape

@Composable
fun OtherProfileScreen(
    state: OtherProfileUiState,
    onMessage: (UserProfile) -> Unit,
    onBlock: () -> Unit = {},
    onUnblock: () -> Unit = {},
    onReport: (String, String) -> Unit = { _, _ -> },
    onBack: () -> Unit
) {
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }
    var reportDetails by remember { mutableStateOf("") }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = HeartColors.CardSurface,
            title = {
                Text(
                    text = "Report User",
                    color = HeartColors.CyanGlow,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Tell HEARTAPP moderation why you are reporting this account.",
                        color = HeartColors.TextSoftGrey,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text("Reason") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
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
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = reportDetails,
                        onValueChange = { reportDetails = it },
                        label = { Text("Details (optional)") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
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
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val reason = reportReason.trim()
                        if (reason.isNotBlank()) {
                            onReport(reason, reportDetails.trim())
                            reportReason = ""
                            reportDetails = ""
                            showReportDialog = false
                        }
                    }
                ) {
                    Text(
                        text = "Submit Report",
                        color = HeartColors.ErrorRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancel", color = HeartColors.TextSoftGrey)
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
                    text = "HEARTAPP",
                    color = HeartColors.TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = HeartColors.ElectricBlue)
                    }
                }

                state.errorMessage != null -> {
                    HeartGlassCard(contentPadding = 20) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Profile not available",
                                color = HeartColors.ErrorRed,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state.errorMessage,
                                color = HeartColors.TextSoftGrey,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            HeartGlowButton(
                                text = "Back",
                                onClick = onBack,
                                modifier = Modifier.fillMaxWidth(),
                                filled = false
                            )
                        }
                    }
                }

                state.profile == null -> {
                    Text(
                        text = "No profile loaded",
                        color = HeartColors.TextSoftGrey,
                        fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                else -> {
                    val profile = state.profile
                    if (profile != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(CircleShape)
                                    .background(HeartColors.CardSurface)
                                    .border(2.5.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (profile.showAvatar && !profile.avatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = profile.avatarUrl,
                                        contentDescription = "Profile picture",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(88.dp)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Text(
                                        text = profile.fullName
                                            .trim()
                                            .take(1)
                                            .uppercase()
                                            .ifBlank {
                                                profile.username
                                                    .trim()
                                                    .take(1)
                                                    .uppercase()
                                                    .ifBlank { "H" }
                                            },
                                        color = HeartColors.CyanGlow,
                                        fontSize = 40.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (profile.showOnline && profile.online) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(HeartColors.OnlineGreen)
                                            .border(2.5.dp, HeartColors.MidnightBlack, CircleShape)
                                            .align(Alignment.BottomEnd)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = profile.fullName.ifBlank { "@${profile.username}" },
                                        color = HeartColors.TextWhite,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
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
                                    text = "@${profile.username}",
                                    color = HeartColors.ElectricBlue,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                PresencePill(profile = profile)
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        HeartGlassCard(contentPadding = 16) {
                            HeartSectionHeader(title = "About")
                            Spacer(modifier = Modifier.height(10.dp))

                            if (profile.showAbout) {
                                Text(
                                    text = profile.about.ifBlank { "No bio yet" },
                                    color = HeartColors.TextWhite,
                                    fontSize = 14.sp
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Hidden",
                                        tint = HeartColors.TextSoftGrey,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "About hidden by privacy settings",
                                        color = HeartColors.TextSoftGrey,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        HeartGlowButton(
                            text = "MESSAGE",
                            icon = Icons.Filled.Email,
                            onClick = { onMessage(profile) },
                            modifier = Modifier.fillMaxWidth(),
                            filled = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeartGlowButton(
                                text = "BLOCK",
                                icon = Icons.Filled.Lock,
                                onClick = onBlock,
                                modifier = Modifier.weight(1f),
                                filled = false
                            )
                            HeartGlowButton(
                                text = "UNBLOCK",
                                icon = Icons.Filled.Check,
                                onClick = onUnblock,
                                modifier = Modifier.weight(1f),
                                filled = false
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        HeartGlowButton(
                            text = "REPORT",
                            onClick = { showReportDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            filled = false
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        HeartGlowButton(
                            text = "BACK",
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth(),
                            filled = false
                        )

                        Spacer(modifier = Modifier.height(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PresencePill(profile: UserProfile) {
    val showOnline = profile.showOnline && profile.online
    val showLastSeen = profile.showLastSeen && !profile.lastSeen.isNullOrBlank()

    if (showOnline || showLastSeen) {
        val text = if (showOnline) "Online" else "Last seen recently"
        val dotColor = if (showOnline) HeartColors.OnlineGreen else HeartColors.TextSoftGrey
        val borderColor = if (showOnline) HeartColors.OnlineGreen else HeartColors.NeonPurple

        Row(
            modifier = Modifier
                .clip(PillShape)
                .background(HeartColors.GlassNavy)
                .border(1.dp, borderColor, PillShape)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                color = dotColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
