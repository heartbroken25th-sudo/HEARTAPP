package com.heartapp.messaging.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heartapp.messaging.models.ChatOperationResult
import com.heartapp.messaging.models.Message
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.repositories.ChatRepository
import com.heartapp.messaging.repositories.ModerationRepository
import com.heartapp.messaging.repositories.ProfileRepository
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.realtime
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ChatUiState(
    val isLoading: Boolean = false,
    val currentUserId: String? = null,
    val otherUser: UserProfile? = null,
    val otherIsOnline: Boolean = false,
    val otherLastSeen: String? = null,
    val otherIsTyping: Boolean = false,
    val isBlocked: Boolean = false,
    val conversationId: String? = null,
    val messages: List<Message> = emptyList(),
    val inputText: String = "",
    val isSending: Boolean = false,
    val errorMessage: String? = null
)

class ChatViewModel(
    private val chatRepository: ChatRepository = ChatRepository(),
    private val profileRepository: ProfileRepository = ProfileRepository(),
    private val moderationRepository: ModerationRepository = ModerationRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var insertJob: Job? = null
    private var updateJob: Job? = null
    private var profileJob: Job? = null
    private var typingExpiryJob: Job? = null
    private var subscribedConversationId: String? = null
    private var lastTypingSentAt: Long = 0L

    fun openChat(otherUser: UserProfile) {
        cleanupSubscription()
        val currentUserId = SupabaseClientProvider.client.auth.currentUserOrNull()?.id ?: return

        _uiState.value = ChatUiState(
            isLoading = true,
            currentUserId = currentUserId,
            otherUser = otherUser,
            otherIsOnline = otherUser.online && otherUser.showOnline,
            otherLastSeen = otherUser.lastSeen
        )

        viewModelScope.launch {
            profileRepository.setOnlineStatus(currentUserId, true)

            val blocked = moderationRepository.isBlockedBetween(currentUserId, otherUser.id)

            val conversation = chatRepository.getOrCreateConversation(currentUserId, otherUser.id)
            if (conversation == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isBlocked = blocked,
                    errorMessage = "Could not start conversation"
                )
                return@launch
            }

            val messages = chatRepository.getMessages(conversation.id)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                isBlocked = blocked,
                conversationId = conversation.id,
                messages = messages
            )

            if (!blocked) {
                chatRepository.markMessagesRead(conversation.id, currentUserId)
            }

            subscribe(conversation.id, otherUser.id)
            startTypingExpiryLoop()
        }
    }

    fun closeChat() {
        val state = _uiState.value
        val currentUserId = state.currentUserId
        cleanupSubscription()
        if (currentUserId != null) {
            viewModelScope.launch {
                profileRepository.clearTyping(currentUserId)
            }
        }
        _uiState.value = ChatUiState()
    }

    private fun subscribe(conversationId: String, otherUserId: String) {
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

        profileJob = profileRepository.subscribeToProfileUpdates(
            channelName = "profile:$otherUserId",
            scope = viewModelScope
        ) { updatedProfile ->
            handleOtherProfileUpdate(updatedProfile, conversationId, otherUserId)
        }

        subscribedConversationId = conversationId
    }

    private fun handleOtherProfileUpdate(
        updatedProfile: UserProfile,
        conversationId: String,
        otherUserId: String
    ) {
        if (updatedProfile.id != otherUserId) return
        val isTyping = updatedProfile.typingConversationId == conversationId &&
            isRecentTimestamp(updatedProfile.typingAt)

        _uiState.value = _uiState.value.copy(
            otherUser = updatedProfile,
            otherIsOnline = updatedProfile.online && updatedProfile.showOnline,
            otherLastSeen = updatedProfile.lastSeen,
            otherIsTyping = isTyping
        )
    }

    private fun startTypingExpiryLoop() {
        typingExpiryJob?.cancel()
        typingExpiryJob = viewModelScope.launch {
            while (isActive) {
                delay(2000L)
                val state = _uiState.value
                if (state.otherIsTyping) {
                    val typingAt = state.otherUser?.typingAt
                    if (!isRecentTimestamp(typingAt)) {
                        _uiState.value = state.copy(otherIsTyping = false)
                    }
                }
            }
        }
    }

    private fun cleanupSubscription() {
        insertJob?.cancel()
        updateJob?.cancel()
        profileJob?.cancel()
        typingExpiryJob?.cancel()
        insertJob = null
        updateJob = null
        profileJob = null
        typingExpiryJob = null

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

        if (_uiState.value.isBlocked) return

        val conversationId = _uiState.value.conversationId ?: return
        val currentUserId = _uiState.value.currentUserId ?: return

        viewModelScope.launch {
            if (value.isBlank()) {
                lastTypingSentAt = 0L
                profileRepository.clearTyping(currentUserId)
            } else {
                val now = System.currentTimeMillis()
                if (now - lastTypingSentAt > 2000L) {
                    lastTypingSentAt = now
                    profileRepository.setTyping(currentUserId, conversationId)
                }
            }
        }
    }

    fun sendMessage() {
        val state = _uiState.value
        if (state.isBlocked) {
            _uiState.value = state.copy(
                errorMessage = "You cannot send messages while blocked"
            )
            return
        }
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
            profileRepository.clearTyping(senderId)
            lastTypingSentAt = 0L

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

    fun sendImage(
        bytes: ByteArray,
        mimeType: String,
        fileName: String
    ) {
        val state = _uiState.value
        if (state.isBlocked) {
            _uiState.value = state.copy(
                errorMessage = "You cannot send media while blocked"
            )
            return
        }
        val conversationId = state.conversationId ?: return
        val senderId = state.currentUserId ?: return
        if (state.isSending) return
        if (bytes.isEmpty()) return

        val extension = when (mimeType.lowercase()) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }

        _uiState.value = state.copy(
            isSending = true,
            errorMessage = null
        )

        viewModelScope.launch {
            profileRepository.clearTyping(senderId)
            lastTypingSentAt = 0L

            val mediaUrl = chatRepository.uploadChatMedia(senderId, bytes, extension)
            if (mediaUrl == null) {
                _uiState.value = _uiState.value.copy(
                    isSending = false,
                    errorMessage = "Could not upload photo"
                )
                return@launch
            }

            when (val result = chatRepository.sendMediaMessage(
                conversationId = conversationId,
                senderId = senderId,
                mediaUrl = mediaUrl,
                mediaMime = mimeType,
                mediaName = fileName,
                caption = "",
                messageType = "image"
            )) {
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
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    private fun isRecentTimestamp(isoTimestamp: String?): Boolean {
        if (isoTimestamp == null) return false
        return try {
            val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            formatter.timeZone = TimeZone.getTimeZone("UTC")
            val date = formatter.parse(isoTimestamp) ?: return false
            val diff = System.currentTimeMillis() - date.time
            diff in 0..6000L
        } catch (_: Exception) {
            false
        }
    }

    override fun onCleared() {
        cleanupSubscription()
        super.onCleared()
    }
}
