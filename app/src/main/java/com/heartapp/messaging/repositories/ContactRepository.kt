package com.heartapp.messaging.repositories

import com.heartapp.messaging.models.ContactOperationResult
import com.heartapp.messaging.models.ContactRow
import com.heartapp.messaging.models.UserProfile
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest

class ContactRepository {

    private val postgrest get() = SupabaseClientProvider.client.postgrest

    suspend fun searchUsers(
        query: String,
        currentUserId: String
    ): List<UserProfile> {
        val clean = query.trim()
        if (clean.length < 2) return emptyList()

        return try {
            val pattern = "%$clean%"
            val results = postgrest["profiles"]
                .select {
                    filter {
                        or {
                            ilike("username", pattern)
                            ilike("phone", pattern)
                            ilike("full_name", pattern)
                        }
                    }
                }
                .decodeList<UserProfile>()

            results
                .filter { it.id != currentUserId }
                .take(30)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getMyContacts(ownerId: String): List<UserProfile> {
        return try {
            val rows = postgrest["contacts"]
                .select {
                    filter { eq("owner_id", ownerId) }
                }
                .decodeList<ContactRow>()

            val ids = rows.map { it.contactId }.distinct()
            if (ids.isEmpty()) return emptyList()

            postgrest["profiles"]
                .select {
                    filter { isIn("id", ids) }
                }
                .decodeList<UserProfile>()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun addContact(
        ownerId: String,
        contactId: String
    ): ContactOperationResult {
        return try {
            postgrest["contacts"].insert(
                ContactRow(
                    ownerId = ownerId,
                    contactId = contactId
                )
            )
            ContactOperationResult.Success("Contact added")
        } catch (e: Exception) {
            ContactOperationResult.Error(e.message ?: "Could not add contact")
        }
    }

    suspend fun removeContact(
        ownerId: String,
        contactId: String
    ): ContactOperationResult {
        return try {
            postgrest["contacts"].delete {
                filter {
                    eq("owner_id", ownerId)
                    eq("contact_id", contactId)
                }
            }
            ContactOperationResult.Success("Contact removed")
        } catch (e: Exception) {
            ContactOperationResult.Error(e.message ?: "Could not remove contact")
        }
    }
}
