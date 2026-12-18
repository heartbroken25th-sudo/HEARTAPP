package com.heartapp.messaging.repositories

import com.heartapp.messaging.models.ChatOperationResult
import com.heartapp.messaging.models.Conversation
import com.heartapp.messaging.models.ConversationSummary
import com.heartapp.messaging.models.Message
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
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
                }
            )
            ChatOperationResult.Success("Sent")
        } catch (e: Exception) {
            ChatOperationResult.Error(e.message ?: "Could not send message")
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
