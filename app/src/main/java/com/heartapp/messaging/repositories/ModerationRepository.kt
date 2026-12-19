package com.heartapp.messaging.repositories

import com.heartapp.messaging.models.ModerationResult
import com.heartapp.messaging.models.UserBlock
import com.heartapp.messaging.models.UserReport
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest

class ModerationRepository {

    private val postgrest get() = SupabaseClientProvider.client.postgrest

    suspend fun isBlockedByMe(
        currentUserId: String,
        otherUserId: String
    ): Boolean {
        return try {
            val rows = postgrest["user_blocks"]
                .select {
                    filter {
                        eq("blocker_id", currentUserId)
                        eq("blocked_id", otherUserId)
                    }
                }
                .decodeList<UserBlock>()
            rows.isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun isBlockedBetween(
        userA: String,
        userB: String
    ): Boolean {
        return try {
            val rows = postgrest["user_blocks"]
                .select {
                    filter {
                        or {
                            and {
                                eq("blocker_id", userA)
                                eq("blocked_id", userB)
                            }
                            and {
                                eq("blocker_id", userB)
                                eq("blocked_id", userA)
                            }
                        }
                    }
                }
                .decodeList<UserBlock>()
            rows.isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun blockUser(
        currentUserId: String,
        otherUserId: String
    ): ModerationResult {
        if (currentUserId == otherUserId) {
            return ModerationResult.Error("You cannot block yourself")
        }
        return try {
            postgrest["user_blocks"].insert(
                UserBlock(
                    blockerId = currentUserId,
                    blockedId = otherUserId
                )
            )
            ModerationResult.Success("User blocked")
        } catch (e: Exception) {
            ModerationResult.Error(e.message ?: "Could not block user")
        }
    }

    suspend fun unblockUser(
        currentUserId: String,
        otherUserId: String
    ): ModerationResult {
        return try {
            postgrest["user_blocks"].delete {
                filter {
                    eq("blocker_id", currentUserId)
                    eq("blocked_id", otherUserId)
                }
            }
            ModerationResult.Success("User unblocked")
        } catch (e: Exception) {
            ModerationResult.Error(e.message ?: "Could not unblock user")
        }
    }

    suspend fun reportUser(
        currentUserId: String,
        reportedUserId: String,
        reason: String,
        details: String
    ): ModerationResult {
        val cleanReason = reason.trim()
        if (cleanReason.isBlank()) {
            return ModerationResult.Error("Report reason is required")
        }
        if (currentUserId == reportedUserId) {
            return ModerationResult.Error("You cannot report yourself")
        }
        return try {
            postgrest["user_reports"].insert(
                UserReport(
                    reporterId = currentUserId,
                    reportedId = reportedUserId,
                    reason = cleanReason,
                    details = details.trim(),
                    status = "open"
                )
            )
            ModerationResult.Success("Report submitted to HEARTAPP moderation")
        } catch (e: Exception) {
            ModerationResult.Error(e.message ?: "Could not submit report")
        }
    }
}
