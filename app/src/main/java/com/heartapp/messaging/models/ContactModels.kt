package com.heartapp.messaging.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContactRow(
    @SerialName("owner_id") val ownerId: String,
    @SerialName("contact_id") val contactId: String
)

sealed class ContactOperationResult {
    data class Success(val message: String) : ContactOperationResult()
    data class Error(val message: String) : ContactOperationResult()
}
