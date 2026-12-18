package com.heartapp.messaging.repositories

import com.heartapp.messaging.models.ProfileUpdateResult
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ProfileRepository {

    private val postgrest get() = SupabaseClientProvider.client.postgrest
    private val storage get() = SupabaseClientProvider.client.storage
    private val realtime get() = SupabaseClientProvider.client.realtime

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

    suspend fun getProfileByUsername(username: String): UserProfile? {
        val clean = username.trim()
        if (clean.isEmpty()) return null
        return try {
            postgrest["profiles"]
                .select {
                    filter { ilike("username", clean) }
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

    suspend fun updatePrivacy(
        userId: String,
        showOnline: Boolean,
        showLastSeen: Boolean,
        showAvatar: Boolean,
        showAbout: Boolean
    ): ProfileUpdateResult {
        return try {
            postgrest["profiles"].update(
                {
                    set("show_online", showOnline)
                    set("show_last_seen", showLastSeen)
                    set("show_avatar", showAvatar)
                    set("show_about", showAbout)
                }
            ) {
                filter { eq("id", userId) }
            }
            val updated = getMyProfile(userId)
            if (updated != null) {
                ProfileUpdateResult.Success(updated)
            } else {
                ProfileUpdateResult.Error("Privacy settings updated but could not reload")
            }
        } catch (e: Exception) {
            ProfileUpdateResult.Error(e.message ?: "Could not update privacy settings")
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

    suspend fun setOnlineStatus(userId: String, online: Boolean) {
        try {
            val timestamp = currentUtcIso()
            postgrest["profiles"].update(
                {
                    set("online", online)
                    set("last_seen", timestamp)
                    if (!online) {
                        set("typing_conversation_id", "")
                    }
                }
            ) {
                filter { eq("id", userId) }
            }
        } catch (_: Exception) {
        }
    }

    suspend fun setTyping(userId: String, conversationId: String) {
        try {
            val timestamp = currentUtcIso()
            postgrest["profiles"].update(
                {
                    set("typing_conversation_id", conversationId)
                    set("typing_at", timestamp)
                }
            ) {
                filter { eq("id", userId) }
            }
        } catch (_: Exception) {
        }
    }

    suspend fun clearTyping(userId: String) {
        try {
            postgrest["profiles"].update(
                {
                    set("typing_conversation_id", "")
                }
            ) {
                filter { eq("id", userId) }
            }
        } catch (_: Exception) {
        }
    }

    fun subscribeToProfileUpdates(
        channelName: String,
        scope: CoroutineScope,
        onProfileUpdated: (UserProfile) -> Unit
    ): Job {
        val channel = realtime.channel(channelName)
        val job = channel
            .postgresChangeFlow<PostgresAction.Update>(schema = "public") {
                table = "profiles"
            }
            .onEach { action ->
                try {
                    val profile = action.decodeRecord<UserProfile>()
                    onProfileUpdated(profile)
                } catch (_: Exception) {
                }
            }
            .launchIn(scope)

        scope.launch {
            try {
                channel.subscribe()
            } catch (_: Exception) {
            }
        }

        return job
    }

    private fun currentUtcIso(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(Date())
    }
}
