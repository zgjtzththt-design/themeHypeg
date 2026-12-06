package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.RepeatModeOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pixelbeat_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val OFFLINE_MODE_ONLY = booleanPreferencesKey("offline_mode_only")
        val AUTO_SAVE_OFFLINE = booleanPreferencesKey("auto_save_offline")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val REPEAT_MODE = stringPreferencesKey("repeat_mode")
    }

    private fun defaultLanguageCode(): String {
        val sys = Locale.getDefault().language.lowercase()
        return when (sys) {
            "ar", "en", "fr", "es" -> sys
            else -> AppLanguage.ARABIC.code
        }
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        val code = prefs[Keys.LANGUAGE_CODE] ?: defaultLanguageCode()
        AppLanguage.fromCode(code)
    }

    val offlineModeOnlyFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.OFFLINE_MODE_ONLY] ?: false
    }

    val autoSaveOfflineFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTO_SAVE_OFFLINE] ?: true
    }

    val shuffleEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.SHUFFLE_ENABLED] ?: false
    }

    val repeatModeFlow: Flow<RepeatModeOption> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.REPEAT_MODE] ?: RepeatModeOption.OFF.name
        runCatching { RepeatModeOption.valueOf(raw) }.getOrDefault(RepeatModeOption.OFF)
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = language.code }
    }

    suspend fun setOfflineModeOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OFFLINE_MODE_ONLY] = enabled }
    }

    suspend fun setAutoSaveOffline(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SAVE_OFFLINE] = enabled }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHUFFLE_ENABLED] = enabled }
    }

    suspend fun setRepeatMode(mode: RepeatModeOption) {
        context.dataStore.edit { it[Keys.REPEAT_MODE] = mode.name }
    }
}
