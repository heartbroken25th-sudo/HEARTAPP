package com.heartapp.messaging.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heartapp.messaging.models.ConversationSummary
import com.heartapp.messaging.repositories.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ConversationsUiState(
    val isLoading: Boolean = false,
    val conversations: List<ConversationSummary> = emptyList(),
    val errorMessage: String? = null
)

class ConversationsViewModel(
    private val chatRepository: ChatRepository = ChatRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConversationsUiState())
    val uiState: StateFlow<ConversationsUiState> = _uiState.asStateFlow()

    private var insertSubscription: Job? = null

    init {
        subscribeToInserts()
    }

    private fun subscribeToInserts() {
        insertSubscription = chatRepository.subscribeToAllMessageInserts(viewModelScope) {
            loadConversations()
        }
    }

    fun reset() {
        _uiState.value = ConversationsUiState()
    }

    fun loadConversations() {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null
        )

        viewModelScope.launch {
            val list = chatRepository.getMyConversations()
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                conversations = list
            )
        }
    }

    override fun onCleared() {
        insertSubscription?.cancel()
        super.onCleared()
    }
}
