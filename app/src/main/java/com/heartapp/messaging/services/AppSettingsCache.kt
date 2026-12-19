package com.heartapp.messaging.services

import android.content.Context

class AppSettingsCache(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    var wallpaperStyle: String
        get() = prefs.getString(KEY_WALLPAPER, "default") ?: "default"
        set(value) {
            prefs.edit().putString(KEY_WALLPAPER, value).apply()
        }

    var chatFontSizeSp: Int
        get() = prefs.getInt(KEY_FONT_SIZE, 15)
        set(value) {
            prefs.edit().putInt(KEY_FONT_SIZE, value).apply()
        }

    var biometricLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC, false)
        set(value) {
            prefs.edit().putBoolean(KEY_BIOMETRIC, value).apply()
        }

    companion object {
        private const val PREFS_NAME = "heartapp_app_settings"
        private const val KEY_WALLPAPER = "wallpaper_style"
        private const val KEY_FONT_SIZE = "chat_font_size_sp"
        private const val KEY_BIOMETRIC = "biometric_lock_enabled"

        const val WALLPAPER_DEFAULT = "default"
        const val WALLPAPER_NEBULA = "nebula"
        const val WALLPAPER_OCEAN = "ocean"
        const val WALLPAPER_MIDNIGHT = "midnight"
        const val WALLPAPER_AURORA = "aurora"
    }
}
