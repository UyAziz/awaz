package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AiEngineMode
import com.example.domain.AppThemeMode
import com.example.domain.UiStylePreset
import com.example.domain.UserPreferences
import com.example.security.LocalCryptoManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.uyghurPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "uyghurai_deris_prefs"
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val STYLE_PRESET = stringPreferencesKey("style_preset")
        val AI_ENGINE_MODE = stringPreferencesKey("ai_engine_mode")
        val OPENAI_KEY_ENC = stringPreferencesKey("openai_key_enc")
        val GEMINI_KEY_ENC = stringPreferencesKey("gemini_key_enc")
        val LIVE_DICTATION = booleanPreferencesKey("live_dictation")
    }

    val preferencesFlow: Flow<UserPreferences> = context.uyghurPrefsDataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let {
            runCatching { AppThemeMode.valueOf(it) }.getOrDefault(AppThemeMode.LIGHT)
        } ?: AppThemeMode.LIGHT // Immutable Light-mode default

        val style = prefs[Keys.STYLE_PRESET]?.let {
            runCatching { UiStylePreset.valueOf(it) }.getOrDefault(UiStylePreset.CLAY_SLATE)
        } ?: UiStylePreset.CLAY_SLATE

        val engine = prefs[Keys.AI_ENGINE_MODE]?.let {
            runCatching { AiEngineMode.valueOf(it) }.getOrDefault(AiEngineMode.OFFLINE_LOCAL)
        } ?: AiEngineMode.OFFLINE_LOCAL

        UserPreferences(
            themeMode = theme,
            stylePreset = style,
            aiEngineMode = engine,
            hasOpenAiKey = !prefs[Keys.OPENAI_KEY_ENC].isNullOrBlank(),
            hasGeminiKey = !prefs[Keys.GEMINI_KEY_ENC].isNullOrBlank(),
            liveDictationEnabled = prefs[Keys.LIVE_DICTATION] ?: true
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.uyghurPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setStylePreset(preset: UiStylePreset) {
        context.uyghurPrefsDataStore.edit { it[Keys.STYLE_PRESET] = preset.name }
    }

    suspend fun setAiEngineMode(mode: AiEngineMode) {
        context.uyghurPrefsDataStore.edit { it[Keys.AI_ENGINE_MODE] = mode.name }
    }

    suspend fun setLiveDictationEnabled(enabled: Boolean) {
        context.uyghurPrefsDataStore.edit { it[Keys.LIVE_DICTATION] = enabled }
    }

    suspend fun saveApiKey(mode: AiEngineMode, plainApiKey: String) {
        val encrypted = LocalCryptoManager.encrypt(plainApiKey.trim())
        context.uyghurPrefsDataStore.edit { prefs ->
            when (mode) {
                AiEngineMode.USER_OPENAI -> prefs[Keys.OPENAI_KEY_ENC] = encrypted
                AiEngineMode.USER_GEMINI -> prefs[Keys.GEMINI_KEY_ENC] = encrypted
                AiEngineMode.OFFLINE_LOCAL -> Unit
            }
        }
    }

    suspend fun readApiKey(mode: AiEngineMode): String {
        val prefs = context.uyghurPrefsDataStore.data.first()
        val encrypted = when (mode) {
            AiEngineMode.USER_OPENAI -> prefs[Keys.OPENAI_KEY_ENC].orEmpty()
            AiEngineMode.USER_GEMINI -> prefs[Keys.GEMINI_KEY_ENC].orEmpty()
            AiEngineMode.OFFLINE_LOCAL -> ""
        }
        return LocalCryptoManager.decrypt(encrypted)
    }

    suspend fun clearApiKey(mode: AiEngineMode) {
        context.uyghurPrefsDataStore.edit { prefs ->
            when (mode) {
                AiEngineMode.USER_OPENAI -> prefs.remove(Keys.OPENAI_KEY_ENC)
                AiEngineMode.USER_GEMINI -> prefs.remove(Keys.GEMINI_KEY_ENC)
                AiEngineMode.OFFLINE_LOCAL -> Unit
            }
        }
    }

    suspend fun clearAll() {
        context.uyghurPrefsDataStore.edit { it.clear() }
        LocalCryptoManager.clearKeystoreKey()
    }
}
