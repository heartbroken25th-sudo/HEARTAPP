package com.heartapp.messaging.presentation.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.heartapp.messaging.services.AppSettingsCache
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SettingsUiState(
    val wallpaperStyle: String = AppSettingsCache.WALLPAPER_DEFAULT,
    val chatFontSizeSp: Int = 15,
    val biometricLockEnabled: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val cache = AppSettingsCache(application)

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            wallpaperStyle = cache.wallpaperStyle,
            chatFontSizeSp = cache.chatFontSizeSp,
            biometricLockEnabled = cache.biometricLockEnabled
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setWallpaper(style: String) {
        cache.wallpaperStyle = style
        _uiState.value = _uiState.value.copy(wallpaperStyle = style)
    }

    fun setFontSize(sizeSp: Int) {
        cache.chatFontSizeSp = sizeSp
        _uiState.value = _uiState.value.copy(chatFontSizeSp = sizeSp)
    }

    fun setBiometricLock(enabled: Boolean) {
        cache.biometricLockEnabled = enabled
        _uiState.value = _uiState.value.copy(biometricLockEnabled = enabled)
    }
}
