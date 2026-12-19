package com.heartapp.messaging.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Conversation(
    val id: String,
    @SerialName("user_a") val userA: String,
    @SerialName("user_b") val userB: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("last_message_at") val lastMessageAt: String? = null
)

@Serializable
data class ConversationSummary(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("other_user_id") val otherUserId: String,
    @SerialName("other_username") val otherUsername: String,
    @SerialName("other_full_name") val otherFullName: String = "",
    @SerialName("other_avatar_url") val otherAvatarUrl: String? = null,
    @SerialName("last_message") val lastMessage: String? = null,
    @SerialName("last_message_at") val lastMessageAt: String? = null,
    @SerialName("last_sender_id") val lastSenderId: String? = null,
    @SerialName("unread_count") val unreadCount: Long = 0L
)

@Serializable
data class Message(
    val id: String,
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    val content: String = "",
    @SerialName("message_type") val messageType: String = "text",
    @SerialName("media_url") val mediaUrl: String? = null,
    @SerialName("media_mime") val mediaMime: String? = null,
    @SerialName("media_name") val mediaName: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("read_at") val readAt: String? = null
)

@Serializable
data class OwnerChatRow(
    @SerialName("owner_id") val ownerId: String,
    @SerialName("owner_username") val ownerUsername: String? = null,
    @SerialName("owner_full_name") val ownerFullName: String? = null,
    @SerialName("owner_avatar_url") val ownerAvatarUrl: String? = null,
    @SerialName("conversation_id") val conversationId: String? = null
)

sealed class ChatOperationResult {
    data class Success(val message: String) : ChatOperationResult()
    data class Error(val message: String) : ChatOperationResult()
}
