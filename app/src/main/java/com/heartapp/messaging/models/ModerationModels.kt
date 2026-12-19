package com.heartapp.messaging.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserBlock(
    @SerialName("blocker_id") val blockerId: String,
    @SerialName("blocked_id") val blockedId: String,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class UserReport(
    val id: String? = null,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("reported_id") val reportedId: String,
    val reason: String,
    val details: String = "",
    val status: String = "open",
    @SerialName("created_at") val createdAt: String? = null
)

sealed class ModerationResult {
    data class Success(val message: String) : ModerationResult()
    data class Error(val message: String) : ModerationResult()
}
