package com.heartapp.messaging.presentation.main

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.presentation.contacts.ContactsUiState

private val ObsidianBlack = Color(0xFF000000)
private val SurfaceBlack = Color(0xFF121212)
private val MetallicGold = Color(0xFFFFD700)
private val NeonGreen = Color(0xFF39FF14)
private val ErrorRed = Color(0xFFFF5252)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    contactsState: ContactsUiState,
    onLoadContacts: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onAddContact: (UserProfile) -> Unit,
    onRemoveContact: (UserProfile) -> Unit,
    onOpenChat: (UserProfile) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "HEARTAPP",
                        color = MetallicGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                },
                actions = {
                    IconButton(onClick = { selectedTab = 0 }) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Profile",
                            tint = NeonGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBlack
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceBlack) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Email, contentDescription = "Chats") },
                    label = { Text("CHATS") },
                    colors = heartNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.Refresh, contentDescription = "Updates") },
                    label = { Text("UPDATES") },
                    colors = heartNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.Face, contentDescription = "Communities") },
                    label = { Text("COMMUNITIES") },
                    colors = heartNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Filled.Call, contentDescription = "Calls") },
                    label = { Text("CALLS") },
                    colors = heartNavItemColors()
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> ChatsTab(
                    state = contactsState,
                    onLoadContacts = onLoadContacts,
                    onSearchQueryChange = onSearchQueryChange,
                    onSearch = onSearch,
                    onAddContact = onAddContact,
                    onRemoveContact = onRemoveContact,
                    onOpenChat = onOpenChat
                )
                1 -> TabPlaceholder(
                    title = "UPDATES",
                    subtitle = "Status updates will appear here in Stage 8."
                )
                2 -> TabPlaceholder(
                    title = "COMMUNITIES",
                    subtitle = "Communities and Channels will appear here in Stage 10."
                )
                3 -> TabPlaceholder(
                    title = "CALLS",
                    subtitle = "Voice and video call history will appear here in Stage 9."
                )
            }
        }
    }
}

@Composable
private fun heartNavItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = ObsidianBlack,
    selectedTextColor = MetallicGold,
    indicatorColor = MetallicGold,
    unselectedIconColor = Color(0xFFAAAAAA),
    unselectedTextColor = Color(0xFFAAAAAA)
)

@Composable
private fun ChatsTab(
    state: ContactsUiState,
    onLoadContacts: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onAddContact: (UserProfile) -> Unit,
    onRemoveContact: (UserProfile) -> Unit,
    onOpenChat: (UserProfile) -> Unit
) {
    LaunchedEffect(Unit) {
        onLoadContacts()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = "Search by username, name or phone…",
                    color = Color(0xFF888888)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = MetallicGold
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = onSearch,
                    enabled = !state.isSearching
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Run search",
                        tint = NeonGreen
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = SurfaceBlack,
                unfocusedContainerColor = SurfaceBlack,
                focusedBorderColor = MetallicGold,
                unfocusedBorderColor = Color(0xFF333333),
                cursorColor = MetallicGold
            )
        )

        if (state.errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.errorMessage,
                color = ErrorRed,
                fontSize = 13.sp
            )
        }

        if (state.successMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.successMessage,
                color = NeonGreen,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.isSearching) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NeonGreen)
                    }
                }
            }

            if (state.searchResults.isNotEmpty()) {
                item {
                    Text(
                        text = "SEARCH RESULTS",
                        color = MetallicGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(state.searchResults, key = { it.id }) { profile ->
                    val alreadyAdded = state.contacts.any { it.id == profile.id }
                    UserRow(
                        profile = profile,
                        actionLabel = if (alreadyAdded) "ADDED" else "ADD",
                        actionEnabled = !alreadyAdded,
                        actionColor = NeonGreen,
                        onAction = { onAddContact(profile) },
                        onRowClick = if (alreadyAdded) {
                            { onOpenChat(profile) }
                        } else null
                    )
                }
            }

            item {
                Text(
                    text = "MY CONTACTS",
                    color = MetallicGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            when {
                state.isLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonGreen)
                        }
                    }
                }

                state.contacts.isEmpty() -> {
                    item {
                        Text(
                            text = "No contacts yet. Search for a user above to add them.",
                            color = Color(0xFFAAAAAA),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        )
                    }
                }

                else -> {
                    items(state.contacts, key = { it.id }) { profile ->
                        UserRow(
                            profile = profile,
                            actionLabel = "REMOVE",
                            actionEnabled = true,
                            actionColor = ErrorRed,
                            onAction = { onRemoveContact(profile) },
                            onRowClick = { onOpenChat(profile) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserRow(
    profile: UserProfile,
    actionLabel: String,
    actionEnabled: Boolean,
    actionColor: Color,
    onAction: () -> Unit,
    onRowClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceBlack, RoundedCornerShape(12.dp))
            .let { base ->
                if (onRowClick != null) base.clickable(onClick = onRowClick) else base
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E1E1E)),
            contentAlignment = Alignment.Center
        ) {
            if (!profile.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = profile.avatarUrl,
                    contentDescription = "Avatar",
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
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = profile.fullName.ifBlank { "@${profile.username}" },
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Text(
                text = "@${profile.username}",
                color = Color(0xFFAAAAAA),
                fontSize = 13.sp
            )
        }

        TextButton(
            onClick = onAction,
            enabled = actionEnabled
        ) {
            Text(
                text = actionLabel,
                color = if (actionEnabled) actionColor else Color(0xFF666666),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun TabPlaceholder(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            color = MetallicGold,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = subtitle,
            color = Color(0xFFAAAAAA),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}
