package com.heartapp.messaging.presentation.main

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.heartapp.messaging.models.ConversationSummary
import com.heartapp.messaging.models.RemoteConfigData
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.presentation.chat.ConversationsUiState
import com.heartapp.messaging.presentation.contacts.ContactsUiState
import com.heartapp.messaging.presentation.theme.HeartBackground
import com.heartapp.messaging.presentation.theme.HeartBrushes
import com.heartapp.messaging.presentation.theme.HeartCircleIconButton
import com.heartapp.messaging.presentation.theme.HeartColors
import com.heartapp.messaging.presentation.theme.HeartGlassCard
import com.heartapp.messaging.presentation.theme.HeartGlowButton
import com.heartapp.messaging.presentation.theme.HeartSectionHeader
import com.heartapp.messaging.presentation.theme.PillShape

@Composable
fun MainScreen(
    contactsState: ContactsUiState,
    conversationsState: ConversationsUiState,
    remoteConfig: RemoteConfigData = RemoteConfigData(),
    isAdmin: Boolean = false,
    onLoadContacts: () -> Unit,
    onLoadConversations: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onAddContact: (UserProfile) -> Unit,
    onRemoveContact: (UserProfile) -> Unit,
    onOpenChat: (UserProfile) -> Unit,
    onOpenConversation: (ConversationSummary) -> Unit,
    onOpenOtherProfile: (UserProfile) -> Unit = {},
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAdmin: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    HeartBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Top glowing header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Glowing heart badge
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(HeartColors.GlassNavy)
                            .border(1.5.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "HEARTAPP Logo",
                            tint = HeartColors.ElectricBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = remoteConfig.appName.uppercase().ifBlank { "HEARTAPP" },
                        color = HeartColors.TextWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeartCircleIconButton(
                        icon = Icons.Filled.Search,
                        contentDescription = "Search",
                        onClick = { selectedTab = 0 }
                    )

                    if (isAdmin) {
                        HeartCircleIconButton(
                            icon = Icons.Filled.Lock,
                            contentDescription = "Admin Control Centre",
                            onClick = onOpenAdmin
                        )
                    }

                    HeartCircleIconButton(
                        icon = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        onClick = onOpenSettings
                    )

                    HeartCircleIconButton(
                        icon = Icons.Filled.Person,
                        contentDescription = "Profile",
                        onClick = onOpenProfile,
                        showOnlineDot = true
                    )
                }
            }

            // Announcement banner (remote config)
            if (remoteConfig.announcement.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(PillShape)
                        .background(HeartColors.GlassNavy)
                        .border(1.dp, HeartBrushes.cyanToPurpleBorder, PillShape)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = remoteConfig.announcement,
                        color = HeartColors.CyanGlow,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Main content per tab
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (selectedTab) {
                    0 -> ChatsTabContent(
                        contactsState = contactsState,
                        conversationsState = conversationsState,
                        onLoadContacts = onLoadContacts,
                        onLoadConversations = onLoadConversations,
                        onSearchQueryChange = onSearchQueryChange,
                        onSearch = onSearch,
                        onAddContact = onAddContact,
                        onRemoveContact = onRemoveContact,
                        onOpenChat = onOpenChat,
                        onOpenConversation = onOpenConversation,
                        onOpenOtherProfile = onOpenOtherProfile
                    )
                    1 -> FeaturePlaceholderTab(
                        title = "UPDATES",
                        subtitle = if (remoteConfig.features.statusUpdates) {
                            "24-hour status updates will appear here in Stage 8."
                        } else {
                            "Status updates are currently disabled by the administrator."
                        },
                        icon = Icons.Filled.Refresh
                    )
                    2 -> FeaturePlaceholderTab(
                        title = "COMMUNITIES",
                        subtitle = if (remoteConfig.features.communities) {
                            "Communities and Channels will appear here in Stage 10."
                        } else {
                            "Communities are currently disabled by the administrator."
                        },
                        icon = Icons.Filled.Face
                    )
                    3 -> FeaturePlaceholderTab(
                        title = "CALLS",
                        subtitle = if (remoteConfig.features.calls) {
                            "Voice and video calls will appear here in Stage 9."
                        } else {
                            "Calls are currently disabled by the administrator."
                        },
                        icon = Icons.Filled.Call
                    )
                }
            }

            // Floating glowing bottom bar
            HeartFloatingBottomBar(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it }
            )
        }
    }
}

@Composable
private fun ChatsTabContent(
    contactsState: ContactsUiState,
    conversationsState: ConversationsUiState,
    onLoadContacts: () -> Unit,
    onLoadConversations: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onAddContact: (UserProfile) -> Unit,
    onRemoveContact: (UserProfile) -> Unit,
    onOpenChat: (UserProfile) -> Unit,
    onOpenConversation: (ConversationSummary) -> Unit,
    onOpenOtherProfile: (UserProfile) -> Unit
) {
    LaunchedEffect(Unit) {
        onLoadContacts()
        onLoadConversations()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Glowing pill search bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PillShape)
                .background(HeartColors.GlassNavy)
                .border(1.4.dp, HeartBrushes.cyanToPurpleBorder, PillShape)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = HeartColors.TextWhite,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))

                Box(modifier = Modifier.weight(1f)) {
                    if (contactsState.searchQuery.isEmpty()) {
                        Text(
                            text = "Search by username, name or phone...",
                            color = HeartColors.TextSoftGrey,
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = contactsState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = HeartColors.TextWhite,
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(HeartColors.CyanGlow),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                IconButton(
                    onClick = onSearch,
                    enabled = !contactsState.isSearching,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.List,
                        contentDescription = "Run search",
                        tint = HeartColors.CyanGlow,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (contactsState.errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = contactsState.errorMessage,
                color = HeartColors.ErrorRed,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }

        if (contactsState.successMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = contactsState.successMessage,
                color = HeartColors.OnlineGreen,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search loading
            if (contactsState.isSearching) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = HeartColors.ElectricBlue)
                    }
                }
            }

            // Search results
            if (contactsState.searchResults.isNotEmpty()) {
                item {
                    HeartSectionHeader(
                        title = "SEARCH RESULTS",
                        actionText = "Tap to view profile"
                    )
                }

                items(contactsState.searchResults, key = { it.id }) { profile ->
                    val alreadyAdded = contactsState.contacts.any { it.id == profile.id }
                    ContactSearchGlassRow(
                        profile = profile,
                        alreadyAdded = alreadyAdded,
                        onAdd = { onAddContact(profile) },
                        onOpenProfile = { onOpenOtherProfile(profile) }
                    )
                }

                item { Spacer(modifier = Modifier.height(4.dp)) }
            }

            // RECENT CHATS section (matches screenshot 1)
            item {
                HeartSectionHeader(
                    title = "RECENT CHATS",
                    actionText = "See all  →",
                    onActionClick = { onLoadConversations() }
                )
            }

            if (conversationsState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = HeartColors.ElectricBlue)
                    }
                }
            } else if (conversationsState.conversations.isEmpty()) {
                item {
                    HeartGlassCard {
                        Text(
                            text = "No recent chats yet",
                            color = HeartColors.TextSoftGrey,
                            fontSize = 14.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            } else {
                items(
                    conversationsState.conversations,
                    key = { it.conversationId }
                ) { summary ->
                    ConversationGlassCard(
                        summary = summary,
                        onClick = { onOpenConversation(summary) }
                    )
                }
            }

            // MY CONTACTS section (matches screenshot 1 empty card)
            item {
                Spacer(modifier = Modifier.height(4.dp))
                HeartSectionHeader(title = "MY CONTACTS")
            }

            if (contactsState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = HeartColors.ElectricBlue)
                    }
                }
            } else if (contactsState.contacts.isEmpty()) {
                item {
                    HeartGlassCard(
                        contentPadding = 28
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(HeartColors.GlassNavyLight)
                                    .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "No contacts",
                                    tint = HeartColors.ElectricBlue,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "No contacts yet",
                                color = HeartColors.TextWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Search for a user above to add them.",
                                color = HeartColors.TextSoftGrey,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(contactsState.contacts, key = { it.id }) { profile ->
                    ContactGlassRow(
                        profile = profile,
                        onOpenChat = { onOpenChat(profile) },
                        onRemove = { onRemoveContact(profile) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(90.dp)) }
        }
    }
}

@Composable
private fun ConversationGlassCard(
    summary: ConversationSummary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(HeartBrushes.glassCardFill)
            .border(1.4.dp, HeartBrushes.cyanToPurpleBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar with glowing ring + online dot
        Box(modifier = Modifier.size(56.dp)) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(HeartColors.CardSurface)
                    .border(1.5.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (!summary.otherAvatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = summary.otherAvatarUrl,
                        contentDescription = "Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Text(
                        text = summary.otherFullName
                            .trim()
                            .take(1)
                            .uppercase()
                            .ifBlank {
                                summary.otherUsername
                                    .trim()
                                    .take(1)
                                    .uppercase()
                                    .ifBlank { "H" }
                            },
                        color = HeartColors.CyanGlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(HeartColors.OnlineGreen)
                    .border(2.dp, HeartColors.MidnightBlack, CircleShape)
                    .align(Alignment.BottomEnd)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = summary.otherFullName.ifBlank { "@${summary.otherUsername}" },
                color = HeartColors.TextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = summary.lastMessage ?: "Tap to start chatting",
                color = HeartColors.TextSoftGrey,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatShortTime(summary.lastMessageAt),
                color = HeartColors.TextSoftGrey,
                fontSize = 11.sp
            )
            if (summary.unreadCount > 0L) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(HeartColors.ElectricBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = summary.unreadCount.toString(),
                        color = HeartColors.TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactSearchGlassRow(
    profile: UserProfile,
    alreadyAdded: Boolean,
    onAdd: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(HeartBrushes.glassCardFill)
            .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenProfile)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(HeartColors.CardSurface)
                .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!profile.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = profile.avatarUrl,
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
            } else {
                Text(
                    text = profile.fullName
                        .trim()
                        .take(1)
                        .uppercase()
                        .ifBlank { profile.username.take(1).uppercase().ifBlank { "H" } },
                    color = HeartColors.CyanGlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = profile.fullName.ifBlank { "@${profile.username}" },
                color = HeartColors.TextWhite,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Text(
                text = "@${profile.username}",
                color = HeartColors.TextSoftGrey,
                fontSize = 13.sp
            )
        }

        HeartGlowButton(
            text = if (alreadyAdded) "ADDED" else "ADD",
            onClick = onAdd,
            enabled = !alreadyAdded,
            filled = !alreadyAdded
        )
    }
}

@Composable
private fun ContactGlassRow(
    profile: UserProfile,
    onOpenChat: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(HeartBrushes.glassCardFill)
            .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenChat)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(HeartColors.CardSurface)
                .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!profile.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = profile.avatarUrl,
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                )
            } else {
                Text(
                    text = profile.fullName
                        .trim()
                        .take(1)
                        .uppercase()
                        .ifBlank { profile.username.take(1).uppercase().ifBlank { "H" } },
                    color = HeartColors.CyanGlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = profile.fullName.ifBlank { "@${profile.username}" },
                color = HeartColors.TextWhite,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Text(
                text = "@${profile.username}",
                color = HeartColors.TextSoftGrey,
                fontSize = 13.sp
            )
        }

        Text(
            text = "REMOVE",
            color = HeartColors.ErrorRed,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(PillShape)
                .clickable(onClick = onRemove)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun FeaturePlaceholderTab(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        HeartGlassCard(contentPadding = 24) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(HeartColors.GlassNavyLight)
                        .border(1.5.dp, HeartBrushes.cyanToPurpleBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = HeartColors.ElectricBlue,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = title,
                    color = HeartColors.TextWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = subtitle,
                    color = HeartColors.TextSoftGrey,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun HeartFloatingBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp, top = 6.dp)
            .clip(PillShape)
            .background(HeartColors.GlassNavy)
            .border(1.6.dp, HeartBrushes.cyanToPurpleBorder, PillShape)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomBarItem(
                label = "CHATS",
                icon = Icons.Filled.Email,
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) }
            )
            BottomBarItem(
                label = "UPDATES",
                icon = Icons.Filled.Refresh,
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) }
            )
            BottomBarItem(
                label = "COMMUNITIES",
                icon = Icons.Filled.Face,
                selected = selectedTab == 2,
                onClick = { onSelectTab(2) }
            )
            BottomBarItem(
                label = "CALLS",
                icon = Icons.Filled.Call,
                selected = selectedTab == 3,
                onClick = { onSelectTab(3) }
            )
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) HeartColors.CyanGlow else HeartColors.TextSoftGrey,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = if (selected) HeartColors.TextWhite else HeartColors.TextSoftGrey,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 22.dp else 0.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(HeartBrushes.cyanToPurpleBorder)
        )
    }
}

private fun formatShortTime(isoTimestamp: String?): String {
    if (isoTimestamp == null) return ""
    return try {
        val datePart = isoTimestamp.substringBefore("T")
        val timePart = isoTimestamp.substringAfter("T").take(5)
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            .format(java.util.Date())
        if (datePart == today) timePart else datePart
    } catch (_: Exception) {
        ""
    }
}
