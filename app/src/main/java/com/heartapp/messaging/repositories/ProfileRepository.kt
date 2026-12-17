package com.heartapp.messaging.repositories

import com.heartapp.messaging.models.ProfileUpdateResult
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ProfileRepository {

    private val postgrest get() = SupabaseClientProvider.client.postgrest
    private val storage get() = SupabaseClientProvider.client.storage

    suspend fun isUsernameAvailable(username: String): Boolean {
        return try {
            postgrest.rpc(
                function = "is_username_available",
                parameters = buildJsonObject {
                    put("candidate", username.trim().lowercase())
                }
            ).decodeAs<Boolean>()
        } catch (_: Exception) {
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
        about: String,
        phone: String
    ): ProfileUpdateResult {
        return try {
            postgrest["profiles"].update(
                {
                    set("full_name", fullName.trim())
                    set("username", username.trim().lowercase())
                    set("about", about.trim())
                    set("phone", phone.trim())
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

    suspend fun uploadAvatar(
        userId: String,
        bytes: ByteArray,
        extension: String
    ): ProfileUpdateResult {
        return try {
            val bucket = storage.from(SupabaseClientProvider.AVATAR_BUCKET)
            val path = "$userId/avatar.$extension"
            val contentType = when (extension.lowercase()) {
                "png" -> ContentType.Image.PNG
                "webp" -> ContentType("image", "webp")
                else -> ContentType.Image.JPEG
            }

            bucket.upload(
                path = path,
                data = bytes
            ) {
                upsert = true
                this.contentType = contentType
            }

            val publicUrl = bucket.publicUrl(path)

            postgrest["profiles"].update(
                {
                    set("avatar_url", publicUrl)
                }
            ) {
                filter { eq("id", userId) }
            }

            val updated = getMyProfile(userId)
            if (updated != null) {
                ProfileUpdateResult.Success(updated)
            } else {
                ProfileUpdateResult.Error("Avatar uploaded but profile could not be reloaded")
            }
        } catch (e: Exception) {
            ProfileUpdateResult.Error(e.message ?: "Could not upload profile picture")
        }
    }
}
