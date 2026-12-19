package com.heartapp.messaging.presentation.remoteconfig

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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartapp.messaging.models.RemoteConfigHistoryRow
import com.heartapp.messaging.presentation.theme.HeartBackground
import com.heartapp.messaging.presentation.theme.HeartBrushes
import com.heartapp.messaging.presentation.theme.HeartColors
import com.heartapp.messaging.presentation.theme.HeartGlassCard
import com.heartapp.messaging.presentation.theme.HeartGlowButton
import com.heartapp.messaging.presentation.theme.HeartSectionHeader
import com.heartapp.messaging.presentation.theme.HeartToggle
import com.heartapp.messaging.presentation.theme.PillShape

@Composable
fun AdminScreen(
    state: RemoteConfigUiState,
    onPublish: (
        appName: String,
        announcement: String,
        maintenanceMode: Boolean,
        maintenanceMessage: String,
        registrationEnabled: Boolean,
        minAppVersion: String,
        mediaMessages: Boolean,
        voiceMessages: Boolean,
        calls: Boolean,
        groups: Boolean,
        statusUpdates: Boolean,
        communities: Boolean,
        note: String
    ) -> Unit,
    onRollback: (Int) -> Unit,
    onLoadHistory: () -> Unit,
    onRefresh: () -> Unit,
    onClearMessages: () -> Unit,
    onBack: () -> Unit
) {
    var appName by remember { mutableStateOf(state.config.appName) }
    var announcement by remember { mutableStateOf(state.config.announcement) }
    var maintenanceMode by remember { mutableStateOf(state.config.maintenanceMode) }
    var maintenanceMessage by remember { mutableStateOf(state.config.maintenanceMessage) }
    var registrationEnabled by remember { mutableStateOf(state.config.registrationEnabled) }
    var minAppVersion by remember { mutableStateOf(state.config.minAppVersion) }

    var mediaMessages by remember { mutableStateOf(state.config.features.mediaMessages) }
    var voiceMessages by remember { mutableStateOf(state.config.features.voiceMessages) }
    var calls by remember { mutableStateOf(state.config.features.calls) }
    var groups by remember { mutableStateOf(state.config.features.groups) }
    var statusUpdates by remember { mutableStateOf(state.config.features.statusUpdates) }
    var communities by remember { mutableStateOf(state.config.features.communities) }
    var note by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        onLoadHistory()
    }

    LaunchedEffect(state.config, state.version) {
        appName = state.config.appName
        announcement = state.config.announcement
        maintenanceMode = state.config.maintenanceMode
        maintenanceMessage = state.config.maintenanceMessage
        registrationEnabled = state.config.registrationEnabled
        minAppVersion = state.config.minAppVersion

        mediaMessages = state.config.features.mediaMessages
        voiceMessages = state.config.features.voiceMessages
        calls = state.config.features.calls
        groups = state.config.features.groups
        statusUpdates = state.config.features.statusUpdates
        communities = state.config.features.communities
    }

    HeartBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Top header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 12.dp),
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

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(HeartColors.GlassNavy)
                            .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Admin",
                            tint = HeartColors.CyanGlow,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ADMIN",
                        color = HeartColors.TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(HeartColors.GlassNavy)
                        .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape)
                        .clickable {
                            onClearMessages()
                            onRefresh()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh config",
                        tint = HeartColors.TextWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Active version pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(PillShape)
                    .background(HeartColors.GlassNavy)
                    .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, PillShape)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ADMIN CONTROL CENTRE",
                    color = HeartColors.CyanGlow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Config v${state.version}",
                    color = HeartColors.TextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Application settings card
            HeartGlassCard(contentPadding = 16) {
                HeartSectionHeader(title = "Application Settings")
                Spacer(modifier = Modifier.height(12.dp))

                AdminField(value = appName, onValueChange = { appName = it }, label = "App name")
                Spacer(modifier = Modifier.height(10.dp))
                AdminField(value = announcement, onValueChange = { announcement = it }, label = "Announcement")
                Spacer(modifier = Modifier.height(10.dp))
                AdminField(
                    value = maintenanceMessage,
                    onValueChange = { maintenanceMessage = it },
                    label = "Maintenance message"
                )
                Spacer(modifier = Modifier.height(10.dp))
                AdminField(
                    value = minAppVersion,
                    onValueChange = { minAppVersion = it },
                    label = "Min app version"
                )

                Spacer(modifier = Modifier.height(12.dp))

                AdminToggleRow(
                    title = "Maintenance Mode",
                    subtitle = "Blocks non-admin users while active",
                    checked = maintenanceMode,
                    onCheckedChange = { maintenanceMode = it }
                )

                AdminToggleRow(
                    title = "Registration Enabled",
                    subtitle = "Allow new users to create accounts",
                    checked = registrationEnabled,
                    onCheckedChange = { registrationEnabled = it }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Feature flags card
            HeartGlassCard(contentPadding = 16) {
                HeartSectionHeader(title = "Feature Flags")
                Spacer(modifier = Modifier.height(10.dp))

                AdminToggleRow(
                    title = "Media Messages",
                    subtitle = "Allow photo sending in chats",
                    checked = mediaMessages,
                    onCheckedChange = { mediaMessages = it }
                )
                AdminToggleRow(
                    title = "Voice Messages",
                    subtitle = "Voice note capability",
                    checked = voiceMessages,
                    onCheckedChange = { voiceMessages = it }
                )
                AdminToggleRow(
                    title = "Calls",
                    subtitle = "Voice and video calls",
                    checked = calls,
                    onCheckedChange = { calls = it }
                )
                AdminToggleRow(
                    title = "Groups",
                    subtitle = "Group chats",
                    checked = groups,
                    onCheckedChange = { groups = it }
                )
                AdminToggleRow(
                    title = "Status Updates",
                    subtitle = "24-hour status updates",
                    checked = statusUpdates,
                    onCheckedChange = { statusUpdates = it }
                )
                AdminToggleRow(
                    title = "Communities",
                    subtitle = "Communities and Channels",
                    checked = communities,
                    onCheckedChange = { communities = it }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Publish card
            HeartGlassCard(contentPadding = 16) {
                HeartSectionHeader(title = "Publish Remote Config")
                Spacer(modifier = Modifier.height(10.dp))

                AdminField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Publish note (optional)"
                )

                Spacer(modifier = Modifier.height(12.dp))

                HeartGlowButton(
                    text = "PUBLISH REMOTE CONFIG",
                    icon = Icons.Filled.Check,
                    onClick = {
                        onPublish(
                            appName,
                            announcement,
                            maintenanceMode,
                            maintenanceMessage,
                            registrationEnabled,
                            minAppVersion,
                            mediaMessages,
                            voiceMessages,
                            calls,
                            groups,
                            statusUpdates,
                            communities,
                            note
                        )
                        note = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    filled = true
                )
            }

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.errorMessage,
                    color = HeartColors.ErrorRed,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            if (state.successMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.successMessage,
                    color = HeartColors.OnlineGreen,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // History & rollback
            HeartSectionHeader(title = "Config History & Rollback")

            Spacer(modifier = Modifier.height(10.dp))

            if (state.history.isEmpty()) {
                HeartGlassCard(contentPadding = 16) {
                    Text(
                        text = "No history loaded yet.",
                        color = HeartColors.TextSoftGrey,
                        fontSize = 13.sp
                    )
                }
            } else {
                state.history.forEach { row ->
                    HistoryGlassRow(
                        row = row,
                        onRollback = { onRollback(row.version) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun AdminToggleRow(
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
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = HeartColors.TextWhite,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = HeartColors.TextSoftGrey,
                fontSize = 12.sp
            )
        }
        HeartToggle(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun AdminField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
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
}

@Composable
private fun HistoryGlassRow(
    row: RemoteConfigHistoryRow,
    onRollback: () -> Unit
) {
    HeartGlassCard(
        contentPadding = 14,
        borderBrush = HeartBrushes.purpleToCyanBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "v${row.version}",
                    color = HeartColors.CyanGlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "By: ${row.updatedBy}",
                    color = HeartColors.TextSoftGrey,
                    fontSize = 12.sp
                )
                if (row.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Note: ${row.note}",
                        color = HeartColors.TextWhite,
                        fontSize = 12.sp
                    )
                }
                if (!row.createdAt.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = row.createdAt,
                        color = HeartColors.TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            HeartGlowButton(
                text = "ROLLBACK",
                onClick = onRollback,
                filled = false
            )
        }
    }
}
