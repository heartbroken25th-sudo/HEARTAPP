package com.heartapp.messaging.services

import android.content.Context
import com.heartapp.messaging.models.RemoteConfigData
import kotlinx.serialization.json.Json

class RemoteConfigCache(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun save(config: RemoteConfigData, version: Int) {
        val encoded = json.encodeToString(RemoteConfigData.serializer(), config)
        prefs.edit()
            .putString(KEY_CONFIG_JSON, encoded)
            .putInt(KEY_VERSION, version)
            .apply()
    }

    fun loadConfig(): RemoteConfigData? {
        val raw = prefs.getString(KEY_CONFIG_JSON, null) ?: return null
        return try {
            json.decodeFromString(RemoteConfigData.serializer(), raw)
        } catch (_: Exception) {
            null
        }
    }

    fun loadVersion(): Int = prefs.getInt(KEY_VERSION, 0)

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "heartapp_remote_config_cache"
        private const val KEY_CONFIG_JSON = "config_json"
        private const val KEY_VERSION = "config_version"
    }
}
