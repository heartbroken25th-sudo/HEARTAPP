package com.heartapp.messaging.presentation.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heartapp.messaging.models.ContactOperationResult
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.repositories.ContactRepository
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ContactsUiState(
    val isLoading: Boolean = false,
    val isSearching: Boolean = false,
    val searchQuery: String = "",
    val contacts: List<UserProfile> = emptyList(),
    val searchResults: List<UserProfile> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ContactsViewModel(
    private val contactRepository: ContactRepository = ContactRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactsUiState())
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    private fun currentUserId(): String? =
        SupabaseClientProvider.client.auth.currentUserOrNull()?.id

    fun reset() {
        _uiState.value = ContactsUiState()
    }

    fun loadContacts() {
        val ownerId = currentUserId() ?: return
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null
        )

        viewModelScope.launch {
            val list = contactRepository.getMyContacts(ownerId)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                contacts = list
            )
        }
    }

    fun onSearchQueryChange(value: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = value,
            errorMessage = null,
            successMessage = null
        )
    }

    fun searchUsers() {
        val ownerId = currentUserId() ?: return
        val query = _uiState.value.searchQuery.trim()

        if (query.length < 2) {
            _uiState.value = _uiState.value.copy(
                searchResults = emptyList(),
                errorMessage = "Type at least 2 characters to search"
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            isSearching = true,
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            val results = contactRepository.searchUsers(query, ownerId)
            _uiState.value = _uiState.value.copy(
                isSearching = false,
                searchResults = results,
                errorMessage = if (results.isEmpty()) "No users found" else null
            )
        }
    }

    fun addContact(profile: UserProfile) {
        val ownerId = currentUserId() ?: return
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            when (val result = contactRepository.addContact(ownerId, profile.id)) {
                is ContactOperationResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Added @${profile.username}"
                    )
                    loadContacts()
                }
                is ContactOperationResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun removeContact(profile: UserProfile) {
        val ownerId = currentUserId() ?: return
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            when (val result = contactRepository.removeContact(ownerId, profile.id)) {
                is ContactOperationResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Removed @${profile.username}"
                    )
                    loadContacts()
                }
                is ContactOperationResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = result.message
                    )
                }
            }
        }
    }
}
