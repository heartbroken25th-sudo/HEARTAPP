package com.heartapp.messaging.presentation.remoteconfig

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.heartapp.messaging.models.RemoteConfigData
import com.heartapp.messaging.models.RemoteConfigHistoryRow
import com.heartapp.messaging.repositories.RemoteConfigRepository
import com.heartapp.messaging.services.RemoteConfigCache
import com.heartapp.messaging.services.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject

data class RemoteConfigUiState(
    val isInitialized: Boolean = false,
    val isRefreshing: Boolean = false,
    val isAdmin: Boolean = false,
    val version: Int = 0,
    val config: RemoteConfigData = RemoteConfigData(),
    val history: List<RemoteConfigHistoryRow> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class RemoteConfigViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RemoteConfigRepository()
    private val cache = RemoteConfigCache(application)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    private val _uiState = MutableStateFlow(RemoteConfigUiState())
    val uiState: StateFlow<RemoteConfigUiState> = _uiState.asStateFlow()

    private var subscriptionJob: Job? = null
    private var started = false

    fun initialize() {
        if (started) return
        started = true

        val cachedConfig = cache.loadConfig()
        val cachedVersion = cache.loadVersion()
        if (cachedConfig != null) {
            _uiState.value = _uiState.value.copy(
                config = cachedConfig,
                version = cachedVersion,
                isInitialized = true
            )
        }

        subscribeToUpdates()

        viewModelScope.launch {
            refreshConfigInternal()
            checkAdminInternal()
        }
    }

    fun refreshConfig() {
        viewModelScope.launch {
            refreshConfigInternal()
        }
    }

    fun refreshAdminStatus() {
        viewModelScope.launch {
            checkAdminInternal()
        }
    }

    private suspend fun refreshConfigInternal() {
        _uiState.value = _uiState.value.copy(
            isRefreshing = true,
            errorMessage = null
        )

        val result = repository.fetchRemoteConfig()
        if (result != null) {
            val (config, version) = result
            cache.save(config, version)
            _uiState.value = _uiState.value.copy(
                isRefreshing = false,
                isInitialized = true,
                config = config,
                version = version
            )
        } else {
            _uiState.value = _uiState.value.copy(
                isRefreshing = false,
                isInitialized = true
            )
        }
    }

    private suspend fun checkAdminInternal() {
        val user = SupabaseClientProvider.client.auth.currentUserOrNull()
        if (user == null) {
            _uiState.value = _uiState.value.copy(isAdmin = false)
            return
        }
        val admin = repository.isAdmin()
        _uiState.value = _uiState.value.copy(isAdmin = admin)
    }

    private fun subscribeToUpdates() {
        subscriptionJob?.cancel()
        subscriptionJob = repository.subscribeToRemoteConfigUpdates(viewModelScope) { config, version ->
            cache.save(config, version)
            _uiState.value = _uiState.value.copy(
                config = config,
                version = version,
                isInitialized = true
            )
        }
    }

    fun publishConfig(
        appName: String,
        announcement: String,
        maintenanceMode: Boolean,
        maintenanceMessage: String,
        registrationEnabled: Boolean,
        minAppVersion: String,
        mediaMessages: Boolean,
        voiceMessages: Boolean,
        calls: Boolean,
        groups: Boolean,
        statusUpdates: Boolean,
        communities: Boolean,
        note: String
    ) {
        val newConfig = RemoteConfigData(
            appName = appName.trim().ifBlank { "HEARTAPP" },
            announcement = announcement.trim(),
            maintenanceMode = maintenanceMode,
            maintenanceMessage = maintenanceMessage.trim().ifBlank {
                "HEARTAPP is undergoing scheduled maintenance. Please try again shortly."
            },
            registrationEnabled = registrationEnabled,
            minAppVersion = minAppVersion.trim().ifBlank { "1.0.0" },
            features = com.heartapp.messaging.models.RemoteFeatures(
                mediaMessages = mediaMessages,
                voiceMessages = voiceMessages,
                calls = calls,
                groups = groups,
                statusUpdates = statusUpdates,
                communities = communities
            )
        )

        val configJson = json.encodeToJsonElement(
            RemoteConfigData.serializer(),
            newConfig
        ) as? JsonObject ?: buildJsonObject { }

        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            val result = repository.publishConfig(configJson, note.trim())
            result.onSuccess { newVersion ->
                cache.save(newConfig, newVersion)
                _uiState.value = _uiState.value.copy(
                    config = newConfig,
                    version = newVersion,
                    successMessage = "Configuration published (v$newVersion)"
                )
                loadHistoryInternal()
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Could not publish configuration"
                )
            }
        }
    }

    fun rollbackToVersion(targetVersion: Int) {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            val result = repository.rollbackConfig(targetVersion)
            result.onSuccess { newVersion ->
                val refreshed = repository.fetchRemoteConfig()
                if (refreshed != null) {
                    val (config, version) = refreshed
                    cache.save(config, version)
                    _uiState.value = _uiState.value.copy(
                        config = config,
                        version = version,
                        successMessage = "Rolled back (now v$newVersion)"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        version = newVersion,
                        successMessage = "Rolled back (now v$newVersion)"
                    )
                }
                loadHistoryInternal()
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Could not roll back configuration"
                )
            }
        }
    }

    fun loadHistory() {
        viewModelScope.launch {
            loadHistoryInternal()
        }
    }

    private suspend fun loadHistoryInternal() {
        val history = repository.getConfigHistory()
        _uiState.value = _uiState.value.copy(history = history)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    override fun onCleared() {
        subscriptionJob?.cancel()
        super.onCleared()
    }
}
