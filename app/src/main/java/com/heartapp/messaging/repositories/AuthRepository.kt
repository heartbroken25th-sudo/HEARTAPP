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

    val sessionStatus: StateFlow<SessionStatus>
        get() = auth.sessionStatus

    fun currentUserEmail(): String? =
        auth.currentUserOrNull()?.email

    fun isSignedIn(): Boolean =
        auth.currentSessionOrNull() != null

    suspend fun register(request: RegisterRequest): AuthResult {
        return try {
            auth.signUpWith(Email) {
                email = request.email.trim()
                password = request.password
                data = buildJsonObject {
                    put("full_name", request.fullName.trim())
                    put("username", request.username.trim())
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
            auth.resetPasswordForEmail(email.trim())
            AuthResult.Success("Password reset email sent")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Could not send reset email")
        }
    }

    suspend fun resendVerificationEmail(email: String): AuthResult {
        return try {
            auth.resendEmail(
                type = OtpType.Signup,
                email = email.trim()
            )
            AuthResult.Success("Verification email sent")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Could not resend verification email")
        }
    }
}
