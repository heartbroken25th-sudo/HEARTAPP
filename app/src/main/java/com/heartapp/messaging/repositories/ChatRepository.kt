package com.heartapp.messaging.repositories

import com.heartapp.messaging.models.ChatOperationResult
import com.heartapp.messaging.models.Conversation
import com.heartapp.messaging.models.Message
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ChatRepository {

    private val postgrest get() = SupabaseClientProvider.client.postgrest
    private val realtime get() = SupabaseClientProvider.client.realtime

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
                    order("created_at", ascending = true)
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

            postgrest["conversations"].update(
                {
                    set("last_message_at", "now()")
                }
            ) {
                filter { eq("id", conversationId) }
            }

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
            postgrest["messages"].update(
                {
                    set("read_at", "now()")
                }
            ) {
                filter {
                    eq("conversation_id", conversationId)
                    neq("sender_id", currentUserId)
                    exact("read_at", null)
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
        val job = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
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
}
