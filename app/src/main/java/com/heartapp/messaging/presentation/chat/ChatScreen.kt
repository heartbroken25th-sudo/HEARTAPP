package com.heartapp.messaging.presentation.chat

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.heartapp.messaging.models.Message
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.presentation.theme.HeartBrushes
import com.heartapp.messaging.presentation.theme.HeartColors
import com.heartapp.messaging.presentation.theme.HeartDefaultAvatar
import com.heartapp.messaging.presentation.theme.PillShape
import com.heartapp.messaging.services.AppSettingsCache
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun ChatScreen(
    state: ChatUiState,
    mediaEnabled: Boolean = true,
    wallpaperStyle: String = AppSettingsCache.WALLPAPER_DEFAULT,
    fontSizeSp: Int = 15,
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

    HeartChatWallpaper(style = wallpaperStyle) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(HeartColors.GlassNavy)
                        .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = HeartColors.TextWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(PillShape)
                        .background(HeartColors.GlassNavy)
                        .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, PillShape)
                        .clickable(enabled = otherUser != null) {
                            otherUser?.let { onOpenOtherProfile(it) }
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(40.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(HeartColors.CardSurface)
                                .border(1.5.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!otherUser?.avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = otherUser?.avatarUrl,
                                    contentDescription = "Avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                HeartDefaultAvatar(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }

                        if (state.otherIsOnline) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(HeartColors.OnlineGreen)
                                    .border(2.dp, HeartColors.MidnightBlack, CircleShape)
                                    .align(Alignment.BottomEnd)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = otherUser?.fullName?.ifBlank { "@${otherUser.username}" } ?: "",
                            color = HeartColors.TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                        Text(
                            text = presenceSubtitle(
                                otherUsername = otherUser?.username ?: "",
                                isTyping = state.otherIsTyping,
                                isOnline = state.otherIsOnline,
                                lastSeen = state.otherLastSeen
                            ),
                            color = when {
                                state.otherIsTyping -> HeartColors.CyanGlow
                                state.otherIsOnline -> HeartColors.OnlineGreen
                                else -> HeartColors.TextSoftGrey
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
                        CircularProgressIndicator(color = HeartColors.ElectricBlue)
                    }
                } else if (state.messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No messages yet. Say hello to @${otherUser?.username ?: "user"}!",
                            color = HeartColors.TextSoftGrey,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.messages, key = { it.id }) { message ->
                            MessageBubble(
                                message = message,
                                isMine = message.senderId == state.currentUserId,
                                fontSizeSp = fontSizeSp
                            )
                        }
                    }
                }
            }

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage,
                    color = HeartColors.ErrorRed,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mediaEnabled) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(HeartColors.GlassNavy)
                            .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape)
                            .clickable(enabled = !state.isSending) {
                                imagePicker.launch("image/*")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Attach photo",
                            tint = if (state.isSending) HeartColors.TextMuted else HeartColors.CyanGlow,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(PillShape)
                        .background(HeartColors.GlassNavy)
                        .border(1.4.dp, HeartBrushes.cyanToPurpleBorder, PillShape)
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    if (state.inputText.isEmpty()) {
                        Text(
                            text = "Message…",
                            color = HeartColors.TextSoftGrey,
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = state.inputText,
                        onValueChange = onInputChange,
                        maxLines = 4,
                        textStyle = TextStyle(
                            color = HeartColors.TextWhite,
                            fontSize = 15.sp
                        ),
                        cursorBrush = SolidColor(HeartColors.CyanGlow),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSend() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val canSend = state.inputText.isNotBlank() && !state.isSending

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) HeartBrushes.primaryButtonFill
                            else SolidColor(HeartColors.GlassNavy)
                        )
                        .border(
                            1.2.dp,
                            HeartBrushes.cyanToPurpleBorder,
                            CircleShape
                        )
                        .clickable(enabled = canSend, onClick = onSend),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isSending) {
                        CircularProgressIndicator(
                            color = HeartColors.CyanGlow,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = "Send",
                            tint = if (canSend) HeartColors.TextWhite else HeartColors.TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeartChatWallpaper(
    style: String,
    content: @Composable BoxScope.() -> Unit
) {
    val backgroundModifier = when (style) {
        AppSettingsCache.WALLPAPER_NEBULA -> Modifier.background(
            Brush.verticalGradient(
                listOf(
                    Color(0xFF0A0525),
                    Color(0xFF1A0A3E),
                    Color(0xFF0D0520)
                )
            )
        )
        AppSettingsCache.WALLPAPER_OCEAN -> Modifier.background(
            Brush.verticalGradient(
                listOf(
                    Color(0xFF041224),
                    Color(0xFF0A2A4D),
                    Color(0xFF041628)
                )
            )
        )
        AppSettingsCache.WALLPAPER_MIDNIGHT -> Modifier.background(Color(0xFF030408))
        AppSettingsCache.WALLPAPER_AURORA -> Modifier.background(
            Brush.verticalGradient(
                listOf(
                    Color(0xFF021B1C),
                    Color(0xFF0A3A3D),
                    Color(0xFF062024)
                )
            )
        )
        else -> Modifier.background(HeartBrushes.ambientBackground)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(backgroundModifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HeartBrushes.softBlueGlow)
        )
        content()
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
    isMine: Boolean,
    fontSizeSp: Int
) {
    val isImage = message.messageType == "image" && !message.mediaUrl.isNullOrBlank()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        val bubbleShape = RoundedCornerShape(
            topStart = 18.dp,
            topEnd = 18.dp,
            bottomStart = if (isMine) 18.dp else 6.dp,
            bottomEnd = if (isMine) 6.dp else 18.dp
        )

        val bubbleModifier = if (isMine) {
            Modifier
                .widthIn(max = 300.dp)
                .clip(bubbleShape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            HeartColors.ElectricBlue,
                            HeartColors.NeonPurple
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 9.dp)
        } else {
            Modifier
                .widthIn(max = 300.dp)
                .clip(bubbleShape)
                .background(HeartColors.GlassNavy)
                .border(1.dp, HeartBrushes.cyanToPurpleBorder, bubbleShape)
                .padding(horizontal = 12.dp, vertical = 9.dp)
        }

        Column(modifier = bubbleModifier) {
            if (isImage) {
                AsyncImage(
                    model = message.mediaUrl,
                    contentDescription = "Photo message",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .widthIn(max = 240.dp)
                        .heightIn(min = 120.dp, max = 260.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                if (message.content.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = message.content,
                        color = HeartColors.TextWhite,
                        fontSize = fontSizeSp.sp
                    )
                }
            } else {
                Text(
                    text = message.content,
                    color = HeartColors.TextWhite,
                    fontSize = fontSizeSp.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatTime(message.createdAt),
                    color = Color(0xCCFFFFFF),
                    fontSize = 10.sp
                )
                if (isMine) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "✓✓",
                        color = if (message.readAt != null) {
                            HeartColors.CyanGlow
                        } else {
                            Color(0x99FFFFFF)
                        },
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
