package com.heartapp.messaging.repositories

import com.heartapp.messaging.models.AuthResult
import com.heartapp.messaging.models.LoginRequest
import com.heartapp.messaging.models.RegisterRequest
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository {

    private val auth get() = SupabaseClientProvider.client.auth
    private val profileRepository = ProfileRepository()

    val sessionStatus: StateFlow<SessionStatus>
        get() = auth.sessionStatus

    fun currentUserEmail(): String? =
        auth.currentUserOrNull()?.email

    fun isSignedIn(): Boolean =
        auth.currentSessionOrNull() != null

    suspend fun register(request: RegisterRequest): AuthResult {
        val normalizedUsername = request.username.trim().lowercase()

        if (!normalizedUsername.matches(Regex("^[a-z0-9_]{3,20}$"))) {
            return AuthResult.Error(
                "Username must be 3-20 characters: letters, numbers, underscores"
            )
        }

        if (!profileRepository.isUsernameAvailable(normalizedUsername)) {
            return AuthResult.Error("That username is already taken")
        }

        return try {
            auth.signUpWith(
                provider = Email,
                redirectTo = SupabaseClientProvider.AUTH_REDIRECT_URL
            ) {
                email = request.email.trim()
                password = request.password
                data = buildJsonObject {
                    put("full_name", request.fullName.trim())
                    put("username", normalizedUsername)
                    put("phone", request.phone.trim())
                }
            }
            AuthResult.Success(
                "Account created. Check your email to verify your address."
            )
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Registration failed")
        }
    }

    suspend fun login(request: LoginRequest): AuthResult {
        return try {
            auth.signInWith(Email) {
                email = request.email.trim()
                password = request.password
            }
            AuthResult.Success("Signed in")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Login failed")
        }
    }

    suspend fun logout(): AuthResult {
        return try {
            auth.signOut()
            AuthResult.Success("Signed out")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Sign out failed")
        }
    }

    suspend fun sendPasswordReset(email: String): AuthResult {
        return try {
            auth.resetPasswordForEmail(
                email = email.trim(),
                redirectTo = SupabaseClientProvider.AUTH_REDIRECT_URL
            )
            AuthResult.Success("Password reset email sent")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Could not send reset email")
        }
    }

    suspend fun resendVerificationEmail(email: String): AuthResult {
        return try {
            auth.resendEmail(
                type = OtpType.Email.SIGNUP,
                email = email.trim(),
                redirectTo = SupabaseClientProvider.AUTH_REDIRECT_URL
            )
            AuthResult.Success("Verification email sent")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Could not resend verification email")
        }
    }
}
