package com.heartapp.messaging.presentation.profile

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.heartapp.messaging.models.UserProfile

private val ObsidianBlack = Color(0xFF000000)
private val SurfaceBlack = Color(0xFF121212)
private val MetallicGold = Color(0xFFFFD700)
private val NeonGreen = Color(0xFF39FF14)
private val ErrorRed = Color(0xFFFF5252)

@Composable
fun OtherProfileScreen(
    state: OtherProfileUiState,
    onMessage: (UserProfile) -> Unit,
    onBack: () -> Unit
) {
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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

            Text(
                text = "HEARTAPP",
                color = MetallicGold,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp
            )
            Text(
                text = "User Profile",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            when {
                state.isLoading -> {
                    CircularProgressIndicator(color = NeonGreen)
                }
                state.errorMessage != null -> {
                    Text(
                        text = state.errorMessage,
                        color = ErrorRed,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
                state.profile == null -> {
                    Text(
                        text = "No profile loaded",
                        color = Color(0xFFAAAAAA),
                        fontSize = 14.sp
                    )
                }
                else -> {
                    val profile = state.profile
                    if (profile != null) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(SurfaceBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profile.showAvatar && !profile.avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = profile.avatarUrl,
                                    contentDescription = "Profile picture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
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
                                    color = MetallicGold,
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = profile.fullName.ifBlank { "@${profile.username}" },
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "@${profile.username}",
                            color = MetallicGold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        val presenceLine = when {
                            profile.showOnline && profile.online -> "Online"
                            profile.showLastSeen && !profile.lastSeen.isNullOrBlank() -> "Last seen recently"
                            else -> ""
                        }

                        if (presenceLine.isNotBlank()) {
                            Text(
                                text = presenceLine,
                                color = if (profile.online) NeonGreen else Color(0xFFAAAAAA),
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (profile.showAbout) {
                            Text(
                                text = profile.about.ifBlank { "No bio yet" },
                                color = Color(0xFFCCCCCC),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        } else {
                            Text(
                                text = "About hidden by privacy settings",
                                color = Color(0xFF888888),
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { onMessage(profile) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MetallicGold,
                                contentColor = ObsidianBlack
                            )
                        ) {
                            Text("MESSAGE", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White
                            )
                        ) {
                            Text("BACK")
                        }
                    }
                }
            }
        }
    }
}
