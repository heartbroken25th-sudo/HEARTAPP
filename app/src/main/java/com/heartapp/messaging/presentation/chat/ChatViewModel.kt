package com.heartapp.messaging.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heartapp.messaging.models.ChatOperationResult
import com.heartapp.messaging.models.Message
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.repositories.ChatRepository
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatUiState(
    val isLoading: Boolean = false,
    val currentUserId: String? = null,
    val otherUser: UserProfile? = null,
    val conversationId: String? = null,
    val messages: List<Message> = emptyList(),
    val inputText: String = "",
    val isSending: Boolean = false,
    val errorMessage: String? = null
)

class ChatViewModel(
    private val chatRepository: ChatRepository = ChatRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var insertJob: Job? = null
    private var updateJob: Job? = null
    private var subscribedConversationId: String? = null

    fun openChat(otherUser: UserProfile) {
        cleanupSubscription()
        val currentUserId = SupabaseClientProvider.client.auth.currentUserOrNull()?.id ?: return

        _uiState.value = ChatUiState(
            isLoading = true,
            currentUserId = currentUserId,
            otherUser = otherUser
        )

        viewModelScope.launch {
            val conversation = chatRepository.getOrCreateConversation(currentUserId, otherUser.id)
            if (conversation == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Could not start conversation"
                )
                return@launch
            }

            val messages = chatRepository.getMessages(conversation.id)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                conversationId = conversation.id,
                messages = messages
            )

            chatRepository.markMessagesRead(conversation.id, currentUserId)
            subscribe(conversation.id)
        }
    }

    fun closeChat() {
        cleanupSubscription()
        _uiState.value = ChatUiState()
    }

    private fun subscribe(conversationId: String) {
        insertJob = chatRepository.subscribeToMessages(
            conversationId = conversationId,
            scope = viewModelScope
        ) { newMessage ->
            addMessage(newMessage)
        }

        updateJob = chatRepository.subscribeToMessageUpdates(
            conversationId = conversationId,
            scope = viewModelScope
        ) { updatedMessage ->
            replaceMessage(updatedMessage)
        }

        subscribedConversationId = conversationId
    }

    private fun cleanupSubscription() {
        insertJob?.cancel()
        updateJob?.cancel()
        insertJob = null
        updateJob = null

        subscribedConversationId?.let { convId ->
            viewModelScope.launch {
                try {
                    SupabaseClientProvider.client.realtime
                        .channel("messages:$convId")
                        .unsubscribe()
                } catch (_: Exception) {
                }
                try {
                    SupabaseClientProvider.client.realtime
                        .channel("messages-updates:$convId")
                        .unsubscribe()
                } catch (_: Exception) {
                }
            }
        }
        subscribedConversationId = null
    }

    private fun addMessage(message: Message) {
        val current = _uiState.value.messages
        if (current.none { it.id == message.id }) {
            val updated = (current + message).sortedBy { it.createdAt ?: "" }
            _uiState.value = _uiState.value.copy(messages = updated)
        }
    }

    private fun replaceMessage(updatedMessage: Message) {
        val current = _uiState.value.messages
        val newList = current.map { msg ->
            if (msg.id == updatedMessage.id) updatedMessage else msg
        }
        _uiState.value = _uiState.value.copy(messages = newList)
    }

    fun onInputChange(value: String) {
        _uiState.value = _uiState.value.copy(
            inputText = value,
            errorMessage = null
        )
    }

    fun sendMessage() {
        val state = _uiState.value
        val conversationId = state.conversationId ?: return
        val senderId = state.currentUserId ?: return
        val content = state.inputText.trim()
        if (content.isEmpty()) return
        if (state.isSending) return

        _uiState.value = state.copy(
            isSending = true,
            inputText = "",
            errorMessage = null
        )

        viewModelScope.launch {
            when (val result = chatRepository.sendMessage(conversationId, senderId, content)) {
                is ChatOperationResult.Success -> {
                    val messages = chatRepository.getMessages(conversationId)
                    _uiState.value = _uiState.value.copy(
                        isSending = false,
                        messages = messages
                    )
                }
                is ChatOperationResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSending = false,
                        errorMessage = result.message,
                        inputText = content
                    )
                }
            }
        }
    }

    override fun onCleared() {
        cleanupSubscription()
        super.onCleared()
    }
}
