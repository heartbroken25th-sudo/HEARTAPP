package com.heartapp.messaging.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heartapp.messaging.models.ModerationResult
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.repositories.ModerationRepository
import com.heartapp.messaging.repositories.ProfileRepository
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OtherProfileUiState(
    val isLoading: Boolean = false,
    val isBusy: Boolean = false,
    val usernameQuery: String = "",
    val profile: UserProfile? = null,
    val isSelfProfile: Boolean = false,
    val isBlockedByMe: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class OtherProfileViewModel(
    private val profileRepository: ProfileRepository = ProfileRepository(),
    private val moderationRepository: ModerationRepository = ModerationRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(OtherProfileUiState())
    val uiState: StateFlow<OtherProfileUiState> = _uiState.asStateFlow()

    private fun currentUserId(): String? =
        SupabaseClientProvider.client.auth.currentUserOrNull()?.id

    fun loadByUsername(username: String) {
        val clean = username.trim().removePrefix("@")
        if (clean.isBlank()) {
            _uiState.value = OtherProfileUiState(errorMessage = "Username is required")
            return
        }

        _uiState.value = OtherProfileUiState(
            isLoading = true,
            usernameQuery = clean,
            errorMessage = null
        )

        viewModelScope.launch {
            val profile = profileRepository.getProfileByUsername(clean)
            if (profile == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "No HEARTAPP user found for @$clean"
                )
                return@launch
            }

            val myId = currentUserId()
            val isSelf = myId != null && myId == profile.id
            var blockedByMe = false
            if (myId != null && !isSelf) {
                blockedByMe = moderationRepository.isBlockedByMe(myId, profile.id)
            }

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                profile = profile,
                isSelfProfile = isSelf,
                isBlockedByMe = blockedByMe,
                errorMessage = null
            )
        }
    }

    fun blockUser() {
        val profile = _uiState.value.profile ?: return
        val myId = currentUserId() ?: return
        _uiState.value = _uiState.value.copy(
            isBusy = true,
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            when (val result = moderationRepository.blockUser(myId, profile.id)) {
                is ModerationResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isBusy = false,
                        isBlockedByMe = true,
                        successMessage = "User blocked"
                    )
                }
                is ModerationResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isBusy = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun unblockUser() {
        val profile = _uiState.value.profile ?: return
        val myId = currentUserId() ?: return
        _uiState.value = _uiState.value.copy(
            isBusy = true,
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            when (val result = moderationRepository.unblockUser(myId, profile.id)) {
                is ModerationResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isBusy = false,
                        isBlockedByMe = false,
                        successMessage = "User unblocked"
                    )
                }
                is ModerationResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isBusy = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun reportUser(reason: String, details: String) {
        val profile = _uiState.value.profile ?: return
        val myId = currentUserId() ?: return
        _uiState.value = _uiState.value.copy(
            isBusy = true,
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            when (val result = moderationRepository.reportUser(myId, profile.id, reason, details)) {
                is ModerationResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isBusy = false,
                        successMessage = result.message
                    )
                }
                is ModerationResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isBusy = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun clear() {
        _uiState.value = OtherProfileUiState()
    }
}
