package com.heartapp.messaging.repositories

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
            // If the check cannot run, let the database trigger enforce uniqueness.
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
}
