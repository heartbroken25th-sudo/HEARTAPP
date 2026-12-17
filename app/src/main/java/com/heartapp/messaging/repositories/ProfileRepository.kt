package com.heartapp.messaging.repositories

import com.heartapp.messaging.models.ProfileUpdateResult
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ProfileRepository {

    private val postgrest get() = SupabaseClientProvider.client.postgrest

    suspend fun isUsernameAvailable(username: String): Boolean {
        return try {
            postgrest.rpc(
                function = "is_username_available",
                parameters = buildJsonObject {
                    put("candidate", username.trim().lowercase())
                }
            ).decodeAs<Boolean>()
        } catch (_: Exception) {
            // If the check cannot run, let the database unique index enforce uniqueness.
            true
        }
    }

    suspend fun getMyProfile(userId: String): UserProfile? {
        return try {
            postgrest["profiles"]
                .select {
                    filter { eq("id", userId) }
                }
                .decodeSingleOrNull<UserProfile>()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun updateProfile(
        userId: String,
        fullName: String,
        username: String,
        about: String
    ): ProfileUpdateResult {
        return try {
            postgrest["profiles"].update(
                {
                    set("full_name", fullName.trim())
                    set("username", username.trim().lowercase())
                    set("about", about.trim())
                }
            ) {
                filter { eq("id", userId) }
            }
            val updated = getMyProfile(userId)
            if (updated != null) {
                ProfileUpdateResult.Success(updated)
            } else {
                ProfileUpdateResult.Error("Profile updated but could not reload it")
            }
        } catch (e: Exception) {
            ProfileUpdateResult.Error(e.message ?: "Could not update profile")
        }
    }
}
