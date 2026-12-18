package com.heartapp.messaging.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.repositories.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OtherProfileUiState(
    val isLoading: Boolean = false,
    val usernameQuery: String = "",
    val profile: UserProfile? = null,
    val errorMessage: String? = null
)

class OtherProfileViewModel(
    private val profileRepository: ProfileRepository = ProfileRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(OtherProfileUiState())
    val uiState: StateFlow<OtherProfileUiState> = _uiState.asStateFlow()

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
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    profile = profile,
                    errorMessage = null
                )
            }
        }
    }

    fun clear() {
        _uiState.value = OtherProfileUiState()
    }
}
