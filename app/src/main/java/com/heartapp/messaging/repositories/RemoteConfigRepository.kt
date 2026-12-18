package com.heartapp.messaging.repositories

import com.heartapp.messaging.models.RemoteConfigData
import com.heartapp.messaging.models.RemoteConfigHistoryRow
import com.heartapp.messaging.models.RemoteConfigRow
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class RemoteConfigRepository {

    private val postgrest get() = SupabaseClientProvider.client.postgrest
    private val realtime get() = SupabaseClientProvider.client.realtime

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    suspend fun fetchRemoteConfig(): Pair<RemoteConfigData, Int>? {
        return try {
            val row = postgrest["remote_config"]
                .select {
                    filter { eq("id", 1) }
                }
                .decodeSingleOrNull<RemoteConfigRow>() ?: return null

            val decoded = json.decodeFromJsonElement(
                RemoteConfigData.serializer(),
                row.config
            )
            decoded to row.version
        } catch (_: Exception) {
            null
        }
    }

    suspend fun isAdmin(): Boolean {
        return try {
            postgrest.rpc("is_admin").decodeAs<Boolean>()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun publishConfig(
        configJson: JsonObject,
        note: String
    ): Result<Int> {
        return try {
            val newVersion = postgrest.rpc(
                function = "admin_publish_remote_config",
                parameters = buildJsonObject {
                    put("p_config", configJson)
                    put("p_note", note)
                }
            ).decodeAs<Int>()
            Result.success(newVersion)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rollbackConfig(targetVersion: Int): Result<Int> {
        return try {
            val newVersion = postgrest.rpc(
                function = "admin_rollback_remote_config",
                parameters = buildJsonObject {
                    put("p_target_version", targetVersion)
                }
            ).decodeAs<Int>()
            Result.success(newVersion)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getConfigHistory(): List<RemoteConfigHistoryRow> {
        return try {
            postgrest["remote_config_history"]
                .select {
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<RemoteConfigHistoryRow>()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun subscribeToRemoteConfigUpdates(
        scope: CoroutineScope,
        onConfigUpdated: (RemoteConfigData, Int) -> Unit
    ): Job {
        val channel = realtime.channel("remote-config-updates")
        val job = channel
            .postgresChangeFlow<PostgresAction.Update>(schema = "public") {
                table = "remote_config"
            }
            .onEach { action ->
                try {
                    val row = action.decodeRecord<RemoteConfigRow>()
                    if (row.id == 1) {
                        val decoded = json.decodeFromJsonElement(
                            RemoteConfigData.serializer(),
                            row.config
                        )
                        onConfigUpdated(decoded, row.version)
                    }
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
}
