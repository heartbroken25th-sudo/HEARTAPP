package com.heartapp.messaging.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heartapp.messaging.models.ProfileUpdateResult
import com.heartapp.messaging.presentation.components.Countries
import com.heartapp.messaging.presentation.components.Country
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
    val originalPhone: String = "",
    val originalPhoneCountry: Country = Countries.default,
    val fullName: String = "",
    val username: String = "",
    val about: String = "",
    val phone: String = "",
    val phoneCountry: Country = Countries.default,
    val showOnline: Boolean = true,
    val showLastSeen: Boolean = true,
    val showAvatar: Boolean = true,
    val showAbout: Boolean = true,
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
            val fullPhone = profile?.phone ?: ""
            val (country, localNumber) = Countries.splitFullPhone(fullPhone)

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                avatarUrl = profile?.avatarUrl,
                fullName = fullName,
                username = username,
                about = about,
                phone = localNumber,
                phoneCountry = country,
                showOnline = profile?.showOnline ?: true,
                showLastSeen = profile?.showLastSeen ?: true,
                showAvatar = profile?.showAvatar ?: true,
                showAbout = profile?.showAbout ?: true,
                originalFullName = fullName,
                originalUsername = username,
                originalAbout = about,
                originalPhone = localNumber,
                originalPhoneCountry = country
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

    fun onPhoneChange(value: String) {
        _uiState.value = _uiState.value.copy(
            phone = value,
            errorMessage = null,
            successMessage = null
        )
    }

    fun onPhoneCountryChange(country: Country) {
        _uiState.value = _uiState.value.copy(
            phoneCountry = country,
            errorMessage = null,
            successMessage = null
        )
    }

    fun updatePrivacy(
        showOnline: Boolean,
        showLastSeen: Boolean,
        showAvatar: Boolean,
        showAbout: Boolean
    ) {
        val user = SupabaseClientProvider.client.auth.currentUserOrNull()
        if (user == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "You are not signed in"
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            when (val result = profileRepository.updatePrivacy(
                userId = user.id,
                showOnline = showOnline,
                showLastSeen = showLastSeen,
                showAvatar = showAvatar,
                showAbout = showAbout
            )) {
                is ProfileUpdateResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        showOnline = result.profile.showOnline,
                        showLastSeen = result.profile.showLastSeen,
                        showAvatar = result.profile.showAvatar,
                        showAbout = result.profile.showAbout,
                        successMessage = "Privacy settings updated"
                    )
                }
                is ProfileUpdateResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun resetEditFields() {
        val state = _uiState.value
        _uiState.value = state.copy(
            fullName = state.originalFullName,
            username = state.originalUsername,
            about = state.originalAbout,
            phone = state.originalPhone,
            phoneCountry = state.originalPhoneCountry,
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
        val normalizedLocalPhone = state.phone.trim()
        val fullPhone = if (normalizedLocalPhone.isBlank()) {
            ""
        } else {
            "${state.phoneCountry.dialCode} $normalizedLocalPhone".trim()
        }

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
                about = normalizedAbout,
                phone = fullPhone
            )) {
                is ProfileUpdateResult.Success -> {
                    val (savedCountry, savedLocal) = Countries.splitFullPhone(result.profile.phone)
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        fullName = result.profile.fullName,
                        username = result.profile.username,
                        about = result.profile.about,
                        phone = savedLocal,
                        phoneCountry = savedCountry,
                        originalFullName = result.profile.fullName,
                        originalUsername = result.profile.username,
                        originalAbout = result.profile.about,
                        originalPhone = savedLocal,
                        originalPhoneCountry = savedCountry,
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
