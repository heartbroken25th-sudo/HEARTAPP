package com.heartapp.messaging.repositories

import com.heartapp.messaging.models.ChatOperationResult
import com.heartapp.messaging.models.Conversation
import com.heartapp.messaging.models.ConversationSummary
import com.heartapp.messaging.models.Message
import com.heartapp.messaging.models.OwnerChatRow
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ChatRepository {

    private val postgrest get() = SupabaseClientProvider.client.postgrest
    private val realtime get() = SupabaseClientProvider.client.realtime
    private val storage get() = SupabaseClientProvider.client.storage

    suspend fun chatWithOwner(): UserProfile? {
        return try {
            val rows = postgrest.rpc("chat_with_owner").decodeList<OwnerChatRow>()
            val row = rows.firstOrNull() ?: return null
            UserProfile(
                id = row.ownerId,
                username = row.ownerUsername?.takeIf { it.isNotBlank() } ?: "heartapp_owner",
                fullName = row.ownerFullName?.takeIf { it.isNotBlank() } ?: "HEARTAPP Owner",
                avatarUrl = row.ownerAvatarUrl
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getMyConversations(): List<ConversationSummary> {
        return try {
            postgrest.rpc("get_my_conversations")
                .decodeList<ConversationSummary>()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getOrCreateConversation(
        currentUserId: String,
        otherUserId: String
    ): Conversation? {
        if (currentUserId == otherUserId) return null

        val userA = if (currentUserId < otherUserId) currentUserId else otherUserId
        val userB = if (currentUserId < otherUserId) otherUserId else currentUserId

        return try {
            val existing = postgrest["conversations"]
                .select {
                    filter {
                        eq("user_a", userA)
                        eq("user_b", userB)
                    }
                }
                .decodeSingleOrNull<Conversation>()

            if (existing != null) {
                existing
            } else {
                postgrest["conversations"].insert(
                    buildJsonObject {
                        put("user_a", userA)
                        put("user_b", userB)
                    }
                ) {
                    select()
                }.decodeSingle<Conversation>()
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getMessages(conversationId: String): List<Message> {
        return try {
            postgrest["messages"]
                .select {
                    filter { eq("conversation_id", conversationId) }
                    order("created_at", Order.ASCENDING)
                }
                .decodeList<Message>()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun sendMessage(
        conversationId: String,
        senderId: String,
        content: String
    ): ChatOperationResult {
        val clean = content.trim()
        if (clean.isEmpty()) {
            return ChatOperationResult.Error("Message cannot be empty")
        }

        return try {
            postgrest["messages"].insert(
                buildJsonObject {
                    put("conversation_id", conversationId)
                    put("sender_id", senderId)
                    put("content", clean)
                    put("message_type", "text")
                }
            )
            ChatOperationResult.Success("Sent")
        } catch (e: Exception) {
            ChatOperationResult.Error(e.message ?: "Could not send message")
        }
    }

    suspend fun uploadChatMedia(
        userId: String,
        bytes: ByteArray,
        extension: String
    ): String? {
        return try {
            val bucket = storage.from(SupabaseClientProvider.CHAT_MEDIA_BUCKET)
            val fileName = "${UUID.randomUUID()}.$extension"
            val path = "$userId/$fileName"

            val contentType = when (extension.lowercase()) {
                "png" -> ContentType.Image.PNG
                "webp" -> ContentType("image", "webp")
                "m4a" -> ContentType("audio", "mp4")
                "mp3" -> ContentType("audio", "mpeg")
                "aac" -> ContentType("audio", "aac")
                else -> ContentType.Image.JPEG
            }

            bucket.upload(
                path = path,
                data = bytes
            ) {
                upsert = true
                this.contentType = contentType
            }

            bucket.publicUrl(path)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun sendMediaMessage(
        conversationId: String,
        senderId: String,
        mediaUrl: String,
        mediaMime: String,
        mediaName: String,
        caption: String,
        messageType: String
    ): ChatOperationResult {
        return try {
            postgrest["messages"].insert(
                buildJsonObject {
                    put("conversation_id", conversationId)
                    put("sender_id", senderId)
                    put("content", caption)
                    put("message_type", messageType)
                    put("media_url", mediaUrl)
                    put("media_mime", mediaMime)
                    put("media_name", mediaName)
                }
            )
            ChatOperationResult.Success("Sent")
        } catch (e: Exception) {
            ChatOperationResult.Error(e.message ?: "Could not send media message")
        }
    }

    suspend fun markMessagesRead(
        conversationId: String,
        currentUserId: String
    ) {
        try {
            val readTimestamp = currentUtcIso()
            postgrest["messages"].update(
                {
                    set("read_at", readTimestamp)
                }
            ) {
                filter {
                    eq("conversation_id", conversationId)
                    neq("sender_id", currentUserId)
                }
            }
        } catch (_: Exception) {
        }
    }

    fun subscribeToMessages(
        conversationId: String,
        scope: CoroutineScope,
        onNewMessage: (Message) -> Unit
    ): Job {
        val channel = realtime.channel("messages:$conversationId")
        val job = channel
            .postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
                table = "messages"
            }
            .onEach { action ->
                try {
                    val message = action.decodeRecord<Message>()
                    if (message.conversationId == conversationId) {
                        onNewMessage(message)
                    }
                } catch (_: Exception) {
                }
            }
            .launchIn(scope)

        scope.launch {
            try {
                channel.subscribe()
            } catch (_: Exception) {
            }
        }

        return job
    }

    fun subscribeToMessageUpdates(
        conversationId: String,
        scope: CoroutineScope,
        onUpdatedMessage: (Message) -> Unit
    ): Job {
        val channel = realtime.channel("messages-updates:$conversationId")
        val job = channel
            .postgresChangeFlow<PostgresAction.Update>(schema = "public") {
                table = "messages"
            }
            .onEach { action ->
                try {
                    val message = action.decodeRecord<Message>()
                    if (message.conversationId == conversationId) {
                        onUpdatedMessage(message)
                    }
                } catch (_: Exception) {
                }
            }
            .launchIn(scope)

        scope.launch {
            try {
                channel.subscribe()
            } catch (_: Exception) {
            }
        }

        return job
    }

    fun subscribeToAllMessageInserts(
        scope: CoroutineScope,
        onAnyInsert: () -> Unit
    ): Job {
        val channel = realtime.channel("all-messages-inserts")
        val job = channel
            .postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
                table = "messages"
            }
            .onEach {
                onAnyInsert()
            }
            .launchIn(scope)

        scope.launch {
            try {
                channel.subscribe()
            } catch (_: Exception) {
            }
        }

        return job
    }

    private fun currentUtcIso(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(Date())
    }
}
