package com.habitlane.app.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

class UserPreferencesManager private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _userName = MutableStateFlow(prefs.getString(KEY_USER_NAME, "") ?: "")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _hasCompletedOnboarding = MutableStateFlow(
        prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
    )
    val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding.asStateFlow()

    private val _themeMode = MutableStateFlow(
        runCatching {
            AppThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, AppThemeMode.DARK.name) ?: AppThemeMode.DARK.name)
        }.getOrDefault(AppThemeMode.DARK)
    )
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _soundAndHapticsEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_SOUND_HAPTICS_ENABLED, true)
    )
    val soundAndHapticsEnabled: StateFlow<Boolean> = _soundAndHapticsEnabled.asStateFlow()

    fun setUserName(name: String) {
        val trimmed = name.trim()
        _userName.value = trimmed
        prefs.edit().putString(KEY_USER_NAME, trimmed).apply()
    }

    fun completeOnboarding(name: String) {
        val trimmed = name.trim()
        _userName.value = trimmed
        _hasCompletedOnboarding.value = true
        prefs.edit()
            .putString(KEY_USER_NAME, trimmed)
            .putBoolean(KEY_ONBOARDING_COMPLETED, true)
            .apply()
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun setSoundAndHapticsEnabled(enabled: Boolean) {
        _soundAndHapticsEnabled.value = enabled
        prefs.edit().putBoolean(KEY_SOUND_HAPTICS_ENABLED, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "habitlane_user_prefs"
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_ONBOARDING_COMPLETED = "key_onboarding_completed"
        private const val KEY_THEME_MODE = "key_theme_mode"
        private const val KEY_SOUND_HAPTICS_ENABLED = "key_sound_haptics_enabled"

        @Volatile
        private var instance: UserPreferencesManager? = null

        fun getInstance(context: Context): UserPreferencesManager {
            return instance ?: synchronized(this) {
                instance ?: UserPreferencesManager(context).also { instance = it }
            }
        }
    }
}
