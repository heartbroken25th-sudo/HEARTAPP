package com.heartapp.messaging.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heartapp.messaging.models.AuthResult
import com.heartapp.messaging.models.LoginRequest
import com.heartapp.messaging.models.RegisterRequest
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.presentation.components.Countries
import com.heartapp.messaging.presentation.components.Country
import com.heartapp.messaging.repositories.AuthRepository
import com.heartapp.messaging.repositories.ProfileRepository
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AuthMode {
    LOGIN,
    REGISTER,
    FORGOT_PASSWORD
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val phoneCountry: Country = Countries.default,
    val password: String = "",
    val isLoading: Boolean = true,
    val isSignedIn: Boolean = false,
    val signedInEmail: String? = null,
    val profile: UserProfile? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository(),
    private val profileRepository: ProfileRepository = ProfileRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                SupabaseClientProvider.client.auth.awaitInitialization()
            } catch (_: Exception) {
            }
            val signedIn = repository.isSignedIn()
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                isSignedIn = signedIn,
                signedInEmail = repository.currentUserEmail()
            )
            if (signedIn) {
                loadProfile()
            }
        }

        viewModelScope.launch {
            repository.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.Initializing -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }
                    is SessionStatus.Authenticated -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isSignedIn = true,
                            signedInEmail = status.session.user?.email
                                ?: repository.currentUserEmail(),
                            errorMessage = null
                        )
                        loadProfile()
                    }
                    is SessionStatus.NotAuthenticated -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isSignedIn = false,
                            signedInEmail = null,
                            profile = null
                        )
                    }
                    is SessionStatus.RefreshFailure -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Session expired. Please sign in again."
                        )
                    }
                }
            }
        }
    }

    private suspend fun loadProfile() {
        val userId = SupabaseClientProvider.client.auth.currentUserOrNull()?.id ?: return
        val profile = profileRepository.getMyProfile(userId)
        _uiState.value = _uiState.value.copy(profile = profile)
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

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(
            email = value,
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

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(
            password = value,
            errorMessage = null,
            successMessage = null
        )
    }

    fun switchMode(mode: AuthMode) {
        _uiState.value = _uiState.value.copy(
            mode = mode,
            errorMessage = null,
            successMessage = null
        )
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        _uiState.value = state.copy(
            isLoading = true,
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            when (state.mode) {
                AuthMode.LOGIN -> performLogin(state)
                AuthMode.REGISTER -> performRegister(state)
                AuthMode.FORGOT_PASSWORD -> performPasswordReset(state)
            }
        }
    }

    fun resendVerification() {
        val state = _uiState.value
        if (state.email.isBlank()) {
            _uiState.value = state.copy(
                errorMessage = "Enter your email address first"
            )
            return
        }
        _uiState.value = state.copy(
            isLoading = true,
            errorMessage = null,
            successMessage = null
        )
        viewModelScope.launch {
            when (val result = repository.resendVerificationEmail(state.email)) {
                is AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = result.message
                    )
                }
                is AuthResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    private suspend fun performLogin(state: AuthUiState) {
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = "Email and password are required"
            )
            return
        }

        when (val result = repository.login(LoginRequest(state.email, state.password))) {
            is AuthResult.Success -> {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSignedIn = true,
                    signedInEmail = repository.currentUserEmail(),
                    successMessage = result.message
                )
                loadProfile()
            }
            is AuthResult.Error -> {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.message
                )
            }
        }
    }

    private suspend fun performRegister(state: AuthUiState) {
        if (state.fullName.isBlank() ||
            state.username.isBlank() ||
            state.email.isBlank() ||
            state.phone.isBlank() ||
            state.password.length < 6
        ) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = "Fill all fields. Password must be at least 6 characters."
            )
            return
        }

        val fullPhone = "${state.phoneCountry.dialCode} ${state.phone.trim()}".trim()

        val request = RegisterRequest(
            fullName = state.fullName,
            username = state.username,
            email = state.email,
            phone = fullPhone,
            password = state.password
        )

        when (val result = repository.register(request)) {
            is AuthResult.Success -> {
                val signedInNow = repository.isSignedIn()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSignedIn = signedInNow,
                    signedInEmail = repository.currentUserEmail(),
                    successMessage = result.message,
                    mode = if (signedInNow) state.mode else AuthMode.LOGIN
                )
                if (signedInNow) {
                    loadProfile()
                }
            }
            is AuthResult.Error -> {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.message
                )
            }
        }
    }

    private suspend fun performPasswordReset(state: AuthUiState) {
        if (state.email.isBlank()) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = "Enter your email address"
            )
            return
        }

        when (val result = repository.sendPasswordReset(state.email)) {
            is AuthResult.Success -> {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = result.message
                )
            }
            is AuthResult.Error -> {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.message
                )
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = _uiState.value.copy(
                isSignedIn = false,
                signedInEmail = null,
                profile = null,
                password = "",
                successMessage = "Signed out"
            )
        }
    }
}
