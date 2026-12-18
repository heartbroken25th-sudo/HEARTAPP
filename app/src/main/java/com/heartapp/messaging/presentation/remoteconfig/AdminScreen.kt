package com.heartapp.messaging.presentation.remoteconfig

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartapp.messaging.models.RemoteConfigHistoryRow

private val ObsidianBlack = Color(0xFF000000)
private val SurfaceBlack = Color(0xFF121212)
private val MetallicGold = Color(0xFFFFD700)
private val NeonGreen = Color(0xFF39FF14)
private val ErrorRed = Color(0xFFFF5252)
private val MutedText = Color(0xFFAAAAAA)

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

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(ObsidianBlack, Color(0xFF0A0A0A), ObsidianBlack)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("← Back", color = NeonGreen, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = {
                    onClearMessages()
                    onRefresh()
                }) {
                    Text("Refresh", color = MetallicGold, fontWeight = FontWeight.SemiBold)
                }
            }

            Text(
                text = "ADMIN CONTROL CENTRE",
                color = MetallicGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "Active Remote Config: v${state.version}",
                color = MutedText,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            SectionTitle("APPLICATION SETTINGS")

            AdminField(value = appName, onValueChange = { appName = it }, label = "App name")
            Spacer(modifier = Modifier.height(10.dp))
            AdminField(value = announcement, onValueChange = { announcement = it }, label = "Announcement")
            Spacer(modifier = Modifier.height(10.dp))
            AdminField(value = maintenanceMessage, onValueChange = { maintenanceMessage = it }, label = "Maintenance message")
            Spacer(modifier = Modifier.height(10.dp))
            AdminField(value = minAppVersion, onValueChange = { minAppVersion = it }, label = "Min app version")

            Spacer(modifier = Modifier.height(14.dp))

            ToggleRow(
                title = "Maintenance Mode",
                subtitle = "Blocks non-admin users while active",
                checked = maintenanceMode,
                onCheckedChange = { maintenanceMode = it }
            )

            ToggleRow(
                title = "Registration Enabled",
                subtitle = "Allow new users to create accounts",
                checked = registrationEnabled,
                onCheckedChange = { registrationEnabled = it }
            )

            Spacer(modifier = Modifier.height(16.dp))
            SectionTitle("FEATURE FLAGS")

            ToggleRow(
                title = "Media Messages",
                subtitle = "Allow photo sending in chats",
                checked = mediaMessages,
                onCheckedChange = { mediaMessages = it }
            )
            ToggleRow(
                title = "Voice Messages",
                subtitle = "Voice note capability",
                checked = voiceMessages,
                onCheckedChange = { voiceMessages = it }
            )
            ToggleRow(
                title = "Calls",
                subtitle = "Voice and video calls",
                checked = calls,
                onCheckedChange = { calls = it }
            )
            ToggleRow(
                title = "Groups",
                subtitle = "Group chats",
                checked = groups,
                onCheckedChange = { groups = it }
            )
            ToggleRow(
                title = "Status Updates",
                subtitle = "24-hour status updates",
                checked = statusUpdates,
                onCheckedChange = { statusUpdates = it }
            )
            ToggleRow(
                title = "Communities",
                subtitle = "Communities and Channels",
                checked = communities,
                onCheckedChange = { communities = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            AdminField(
                value = note,
                onValueChange = { note = it },
                label = "Publish note (optional)"
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MetallicGold,
                    contentColor = ObsidianBlack
                )
            ) {
                Text("PUBLISH REMOTE CONFIG", fontWeight = FontWeight.Bold)
            }

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = state.errorMessage, color = ErrorRed, fontSize = 13.sp)
            }
            if (state.successMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = state.successMessage, color = NeonGreen, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle("CONFIG HISTORY & ROLLBACK")

            if (state.history.isEmpty()) {
                Text(
                    text = "No history loaded yet.",
                    color = MutedText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                state.history.forEach { row ->
                    HistoryRow(
                        row = row,
                        onRollback = { onRollback(row.version) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = MetallicGold,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun ToggleRow(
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
            Text(text = title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(text = subtitle, color = MutedText, fontSize = 12.sp)
        }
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
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = SurfaceBlack,
            unfocusedContainerColor = SurfaceBlack,
            focusedBorderColor = MetallicGold,
            unfocusedBorderColor = Color(0xFF333333),
            focusedLabelColor = MetallicGold,
            unfocusedLabelColor = MutedText,
            cursorColor = MetallicGold
        )
    )
}

@Composable
private fun HistoryRow(
    row: RemoteConfigHistoryRow,
    onRollback: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceBlack, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "v${row.version}",
                color = MetallicGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            OutlinedButton(
                onClick = onRollback,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen)
            ) {
                Text("ROLLBACK", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(
            text = "By: ${row.updatedBy}",
            color = MutedText,
            fontSize = 12.sp
        )
        if (row.note.isNotBlank()) {
            Text(
                text = "Note: ${row.note}",
                color = Color(0xFFCCCCCC),
                fontSize = 12.sp
            )
        }
        if (!row.createdAt.isNullOrBlank()) {
            Text(
                text = row.createdAt,
                color = Color(0xFF777777),
                fontSize = 11.sp
            )
        }
    }
}
