package com.heartapp.messaging.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heartapp.messaging.models.ProfileUpdateResult
import com.heartapp.messaging.repositories.ProfileRepository
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isUploadingAvatar: Boolean = false,
    val email: String? = null,
    val avatarUrl: String? = null,
    val originalFullName: String = "",
    val originalUsername: String = "",
    val originalAbout: String = "",
    val fullName: String = "",
    val username: String = "",
    val about: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository = ProfileRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile() {
        val user = SupabaseClientProvider.client.auth.currentUserOrNull() ?: return
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            email = user.email,
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            val profile = profileRepository.getMyProfile(user.id)
            val fullName = profile?.fullName ?: ""
            val username = profile?.username ?: ""
            val about = profile?.about ?: ""

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                avatarUrl = profile?.avatarUrl,
                fullName = fullName,
                username = username,
                about = about,
                originalFullName = fullName,
                originalUsername = username,
                originalAbout = about
            )
        }
    }

    fun onFullNameChange(value: String) {
        _uiState.value = _uiState.value.copy(
            fullName = value,
            errorMessage = null,
            successMessage = null
        )
    }

    fun onUsernameChange(value: String) {
        _uiState.value = _uiState.value.copy(
            username = value,
            errorMessage = null,
            successMessage = null
        )
    }

    fun onAboutChange(value: String) {
        _uiState.value = _uiState.value.copy(
            about = value,
            errorMessage = null,
            successMessage = null
        )
    }

    fun resetEditFields() {
        val state = _uiState.value
        _uiState.value = state.copy(
            fullName = state.originalFullName,
            username = state.originalUsername,
            about = state.originalAbout,
            errorMessage = null,
            successMessage = null
        )
    }

    fun uploadAvatar(bytes: ByteArray, mimeType: String) {
        val user = SupabaseClientProvider.client.auth.currentUserOrNull()
        if (user == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "You are not signed in"
            )
            return
        }

        val extension = when (mimeType.lowercase()) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }

        _uiState.value = _uiState.value.copy(
            isUploadingAvatar = true,
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            when (val result = profileRepository.uploadAvatar(user.id, bytes, extension)) {
                is ProfileUpdateResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isUploadingAvatar = false,
                        avatarUrl = result.profile.avatarUrl,
                        successMessage = "Profile picture updated"
                    )
                }
                is ProfileUpdateResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isUploadingAvatar = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        val user = SupabaseClientProvider.client.auth.currentUserOrNull()
        if (user == null) {
            _uiState.value = state.copy(errorMessage = "You are not signed in")
            return
        }

        val normalizedFullName = state.fullName.trim()
        val normalizedUsername = state.username.trim().lowercase()
        val normalizedAbout = state.about.trim()

        if (normalizedFullName.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Full name is required")
            return
        }

        if (!normalizedUsername.matches(Regex("^[a-z0-9_]{3,20}$"))) {
            _uiState.value = state.copy(
                errorMessage = "Username must be 3-20 characters: letters, numbers, underscores"
            )
            return
        }

        _uiState.value = state.copy(
            isSaving = true,
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            val usernameChanged =
                normalizedUsername != state.originalUsername.trim().lowercase()

            if (usernameChanged) {
                if (!profileRepository.isUsernameAvailable(normalizedUsername)) {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = "That username is already taken"
                    )
                    return@launch
                }
            }

            when (val result = profileRepository.updateProfile(
                userId = user.id,
                fullName = normalizedFullName,
                username = normalizedUsername,
                about = normalizedAbout
            )) {
                is ProfileUpdateResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        fullName = result.profile.fullName,
                        username = result.profile.username,
                        about = result.profile.about,
                        originalFullName = result.profile.fullName,
                        originalUsername = result.profile.username,
                        originalAbout = result.profile.about,
                        successMessage = "Profile updated"
                    )
                }
                is ProfileUpdateResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }
}
