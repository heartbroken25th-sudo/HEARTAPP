package com.heartapp.messaging.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class RemoteFeatures(
    @SerialName("media_messages") val mediaMessages: Boolean = true,
    @SerialName("voice_messages") val voiceMessages: Boolean = true,
    val calls: Boolean = true,
    val groups: Boolean = true,
    @SerialName("status_updates") val statusUpdates: Boolean = true,
    val communities: Boolean = true
)

@Serializable
data class RemoteConfigData(
    @SerialName("app_name") val appName: String = "HEARTAPP",
    val announcement: String = "",
    @SerialName("maintenance_mode") val maintenanceMode: Boolean = false,
    @SerialName("maintenance_message") val maintenanceMessage: String =
        "HEARTAPP is undergoing scheduled maintenance. Please try again shortly.",
    @SerialName("registration_enabled") val registrationEnabled: Boolean = true,
    @SerialName("min_app_version") val minAppVersion: String = "1.0.0",
    val features: RemoteFeatures = RemoteFeatures()
)

@Serializable
data class RemoteConfigRow(
    val id: Int = 1,
    val version: Int = 1,
    val config: JsonObject,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("updated_by") val updatedBy: String? = null
)

@Serializable
data class RemoteConfigHistoryRow(
    val id: String,
    val version: Int,
    val config: JsonObject,
    val note: String = "",
    @SerialName("updated_by") val updatedBy: String = "system",
    @SerialName("created_at") val createdAt: String? = null
)
