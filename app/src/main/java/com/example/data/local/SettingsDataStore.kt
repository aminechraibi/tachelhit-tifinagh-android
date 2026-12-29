package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.contract.SettingsRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tachelhitSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tachelhit_settings"
)

class SettingsDataStore(private val context: Context) : SettingsRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val SHOW_LATIN_AID = booleanPreferencesKey("show_latin_aid")
        val SHOW_ARABIC_AID = booleanPreferencesKey("show_arabic_aid")
        val SHOW_IPA = booleanPreferencesKey("show_ipa")
        val DEFAULT_SLOW_AUDIO = booleanPreferencesKey("default_slow_audio")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val LARGE_GLYPHS = booleanPreferencesKey("large_glyphs")
        val OFFLINE_DOWNLOADED = booleanPreferencesKey("offline_downloaded")
        val INTRO_COMPLETED = booleanPreferencesKey("intro_completed")
    }

    override val settings: Flow<UserSettings> = context.tachelhitSettingsDataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.name
        val theme = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.LIGHT)
        val langStr = prefs[Keys.APP_LANGUAGE] ?: AppLanguage.ARABIC.name
        val language = runCatching { AppLanguage.valueOf(langStr) }.getOrDefault(AppLanguage.ARABIC)
        UserSettings(
            themeMode = theme,
            appLanguage = language,
            showLatinAid = prefs[Keys.SHOW_LATIN_AID] ?: true,
            showArabicAid = prefs[Keys.SHOW_ARABIC_AID] ?: true,
            showIpa = prefs[Keys.SHOW_IPA] ?: true,
            defaultSlowAudio = prefs[Keys.DEFAULT_SLOW_AUDIO] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            largeGlyphs = prefs[Keys.LARGE_GLYPHS] ?: false,
            offlinePackDownloaded = prefs[Keys.OFFLINE_DOWNLOADED] ?: true,
            introCompleted = prefs[Keys.INTRO_COMPLETED] ?: false
        )
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.tachelhitSettingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setAppLanguage(language: AppLanguage) {
        context.tachelhitSettingsDataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    override suspend fun setShowLatinAid(show: Boolean) {
        context.tachelhitSettingsDataStore.edit { it[Keys.SHOW_LATIN_AID] = show }
    }

    override suspend fun setShowArabicAid(show: Boolean) {
        context.tachelhitSettingsDataStore.edit { it[Keys.SHOW_ARABIC_AID] = show }
    }

    override suspend fun setShowIpa(show: Boolean) {
        context.tachelhitSettingsDataStore.edit { it[Keys.SHOW_IPA] = show }
    }

    override suspend fun setDefaultSlowAudio(slow: Boolean) {
        context.tachelhitSettingsDataStore.edit { it[Keys.DEFAULT_SLOW_AUDIO] = slow }
    }

    override suspend fun setReducedMotion(reduced: Boolean) {
        context.tachelhitSettingsDataStore.edit { it[Keys.REDUCED_MOTION] = reduced }
    }

    override suspend fun setLargeGlyphs(large: Boolean) {
        context.tachelhitSettingsDataStore.edit { it[Keys.LARGE_GLYPHS] = large }
    }

    override suspend fun setOfflinePackDownloaded(downloaded: Boolean) {
        context.tachelhitSettingsDataStore.edit { it[Keys.OFFLINE_DOWNLOADED] = downloaded }
    }

    override suspend fun setIntroCompleted(completed: Boolean) {
        context.tachelhitSettingsDataStore.edit { it[Keys.INTRO_COMPLETED] = completed }
    }
}
