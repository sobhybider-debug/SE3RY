package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.se3ryDataStore: DataStore<Preferences> by preferencesDataStore(name = "se3ry_prefs")

enum class AppLanguage(val code: String) {
    AR("ar"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: AR
    }
}

enum class AppThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String?): AppThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.AR,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM
)

class SettingsDataStore(private val context: Context) {
    private val keyLang = stringPreferencesKey("app_language")
    private val keyTheme = stringPreferencesKey("app_theme_mode")

    val settingsFlow: Flow<UserSettings> = context.se3ryDataStore.data.map { prefs ->
        UserSettings(
            language = AppLanguage.fromCode(prefs[keyLang]),
            themeMode = AppThemeMode.fromCode(prefs[keyTheme])
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.se3ryDataStore.edit { prefs ->
            prefs[keyLang] = language.code
        }
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        context.se3ryDataStore.edit { prefs ->
            prefs[keyTheme] = themeMode.code
        }
    }
}
