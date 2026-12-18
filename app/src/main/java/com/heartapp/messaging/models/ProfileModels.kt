package com.heartapp.messaging.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String,
    val username: String,
    @SerialName("full_name") val fullName: String = "",
    val about: String = "",
    val phone: String = "",
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val online: Boolean = false,
    @SerialName("last_seen") val lastSeen: String? = null,
    @SerialName("typing_conversation_id") val typingConversationId: String? = null,
    @SerialName("typing_at") val typingAt: String? = null,
    @SerialName("show_online") val showOnline: Boolean = true,
    @SerialName("show_last_seen") val showLastSeen: Boolean = true,
    @SerialName("show_avatar") val showAvatar: Boolean = true,
    @SerialName("show_about") val showAbout: Boolean = true,
    @SerialName("created_at") val createdAt: String? = null
)

sealed class ProfileUpdateResult {
    data class Success(val profile: UserProfile) : ProfileUpdateResult()
    data class Error(val message: String) : ProfileUpdateResult()
}
