package com.heartapp.messaging.presentation.chat

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.heartapp.messaging.models.Message
import com.heartapp.messaging.models.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val ObsidianBlack = Color(0xFF000000)
private val SurfaceBlack = Color(0xFF121212)
private val BubbleDark = Color(0xFF1E1E1E)
private val MetallicGold = Color(0xFFFFD700)
private val NeonGreen = Color(0xFF39FF14)
private val ErrorRed = Color(0xFFFF5252)
private val TickBlue = Color(0xFF34B7F1)
private val TickGrey = Color(0xFF666666)

@Composable
fun ChatScreen(
    state: ChatUiState,
    mediaEnabled: Boolean = true,
    onOpenOtherProfile: (UserProfile) -> Unit = {},
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onImagePicked: (ByteArray, String, String) -> Unit,
    onBack: () -> Unit
) {
    val otherUser = state.otherUser
    val listState = rememberLazyListState()
    val context = LocalContext.current

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val bytes = readUriBytes(context, uri)
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "image"
            if (bytes != null && bytes.isNotEmpty()) {
                onImagePicked(bytes, mimeType, fileName)
            }
        }
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceBlack)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = otherUser != null) {
                        otherUser?.let { onOpenOtherProfile(it) }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BubbleDark),
                    contentAlignment = Alignment.Center
                ) {
                    if (!otherUser?.avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = otherUser?.avatarUrl,
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = (
                                otherUser?.fullName?.trim()?.take(1)
                                    ?: otherUser?.username?.trim()?.take(1)
                                    ?: "H"
                                ).uppercase(),
                            color = MetallicGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = otherUser?.fullName?.ifBlank { "@${otherUser.username}" } ?: "",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = presenceSubtitle(
                            otherUsername = otherUser?.username ?: "",
                            isTyping = state.otherIsTyping,
                            isOnline = state.otherIsOnline,
                            lastSeen = state.otherLastSeen
                        ),
                        color = when {
                            state.otherIsTyping -> NeonGreen
                            state.otherIsOnline -> NeonGreen
                            else -> Color(0xFFAAAAAA)
                        },
                        fontSize = 12.sp
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NeonGreen)
                }
            } else if (state.messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (state.isBlocked) {
                            "Messaging is disabled because of a block."
                        } else {
                            "No messages yet. Say hello to @${otherUser?.username ?: "user"}!"
                        },
                        color = Color(0xFFAAAAAA),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(state.messages, key = { it.id }) { message ->
                        MessageBubble(
                            message = message,
                            isMine = message.senderId == state.currentUserId
                        )
                    }
                }
            }
        }

        if (state.isBlocked) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2A0000))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "You cannot send messages while blocked. Open the profile to unblock.",
                    color = ErrorRed,
                    fontSize = 12.sp
                )
            }
        }

        if (state.errorMessage != null) {
            Text(
                text = state.errorMessage,
                color = ErrorRed,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceBlack)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (mediaEnabled && !state.isBlocked) {
                IconButton(
                    onClick = { imagePicker.launch("image/*") },
                    enabled = !state.isSending
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Attach photo",
                        tint = if (state.isSending) Color(0xFF555555) else MetallicGold
                    )
                }
            }

            OutlinedTextField(
                value = state.inputText,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        text = if (state.isBlocked) "Blocked" else "Message…",
                        color = Color(0xFF888888)
                    )
                },
                singleLine = false,
                maxLines = 4,
                enabled = !state.isBlocked,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    disabledTextColor = Color(0xFF777777),
                    focusedContainerColor = BubbleDark,
                    unfocusedContainerColor = BubbleDark,
                    disabledContainerColor = BubbleDark,
                    focusedBorderColor = MetallicGold,
                    unfocusedBorderColor = Color(0xFF333333),
                    disabledBorderColor = Color(0xFF333333),
                    cursorColor = MetallicGold
                )
            )

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = onSend,
                enabled = state.inputText.isNotBlank() && !state.isSending && !state.isBlocked
            ) {
                if (state.isSending) {
                    CircularProgressIndicator(
                        color = NeonGreen,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Send,
                        contentDescription = "Send",
                        tint = if (state.inputText.isNotBlank() && !state.isBlocked) {
                            NeonGreen
                        } else {
                            Color(0xFF555555)
                        }
                    )
                }
            }
        }
    }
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
private fun MessageBubble(
    message: Message,
    isMine: Boolean
) {
    val isImage = message.messageType == "image" && !message.mediaUrl.isNullOrBlank()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(
                    color = if (isMine) MetallicGold else BubbleDark,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isMine) 16.dp else 4.dp,
                        bottomEnd = if (isMine) 4.dp else 16.dp
                    )
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            if (isImage) {
                AsyncImage(
                    model = message.mediaUrl,
                    contentDescription = "Photo message",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .widthIn(max = 240.dp)
                        .heightIn(min = 120.dp, max = 260.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                if (message.content.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = message.content,
                        color = if (isMine) ObsidianBlack else Color.White,
                        fontSize = 15.sp
                    )
                }
            } else {
                Text(
                    text = message.content,
                    color = if (isMine) ObsidianBlack else Color.White,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatTime(message.createdAt),
                    color = if (isMine) Color(0xFF555555) else Color(0xFF888888),
                    fontSize = 10.sp
                )
                if (isMine) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "✓✓",
                        color = if (message.readAt != null) TickBlue else TickGrey,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun presenceSubtitle(
    otherUsername: String,
    isTyping: Boolean,
    isOnline: Boolean,
    lastSeen: String?
): String {
    if (isTyping) return "typing…"
    if (isOnline) return "Online"
    if (!lastSeen.isNullOrBlank()) {
        return formatLastSeen(lastSeen)
    }
    return "@$otherUsername"
}

private fun formatTime(isoTimestamp: String?): String {
    if (isoTimestamp == null) return ""
    return try {
        val timePart = isoTimestamp.substringAfter("T").take(5)
        if (timePart.length == 5 && timePart.contains(":")) timePart else ""
    } catch (_: Exception) {
        ""
    }
}

private fun formatLastSeen(isoTimestamp: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        parser.timeZone = TimeZone.getTimeZone("UTC")
        val date = parser.parse(isoTimestamp) ?: return "Last seen recently"
        val timeFormat = SimpleDateFormat("HH:mm", Locale.US)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val today = dateFormat.format(Date())
        val seenDay = dateFormat.format(date)
        val seenTime = timeFormat.format(date)
        if (seenDay == today) "Last seen today at $seenTime" else "Last seen $seenDay at $seenTime"
    } catch (_: Exception) {
        "Last seen recently"
    }
}
