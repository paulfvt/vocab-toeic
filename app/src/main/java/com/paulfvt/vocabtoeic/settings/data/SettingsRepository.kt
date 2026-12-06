package com.paulfvt.vocabtoeic.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Serializable
data class AppSettings(
    val newWordsPerDay: Int = DEFAULT_NEW_WORDS,
    val maxReviews: Int = DEFAULT_MAX_REVIEWS,
    // Thèmes d'où viennent les nouveaux mots ; vide = tous.
    val themeIds: Set<String> = emptySet(),
    val maxLevel: Int = 3,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val reminderEnabled: Boolean = false,
    // Heure du rappel, en minutes depuis minuit (19 h par défaut).
    val reminderMinutes: Int = DEFAULT_REMINDER_MINUTES
) {
    companion object {
        const val DEFAULT_NEW_WORDS = 10
        const val DEFAULT_MAX_REVIEWS = 100
        const val DEFAULT_REMINDER_MINUTES = 19 * 60
        val NEW_WORDS_RANGE = 0..30
        val MAX_REVIEWS_RANGE = 20..200
    }
}

// Réglages enregistrés dans DataStore (petites valeurs, pas besoin de Room).
@Singleton
class SettingsRepository @Inject constructor(private val preferences: DataStore<Preferences>) {
    val settings: Flow<AppSettings> = preferences.data.map { prefs ->
        AppSettings(
            newWordsPerDay = prefs[NEW_WORDS] ?: AppSettings.DEFAULT_NEW_WORDS,
            maxReviews = prefs[MAX_REVIEWS] ?: AppSettings.DEFAULT_MAX_REVIEWS,
            themeIds = prefs[THEMES].orEmpty(),
            maxLevel = prefs[MAX_LEVEL] ?: 3,
            themeMode = prefs[THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: ThemeMode.SYSTEM,
            reminderEnabled = prefs[REMINDER_ENABLED] ?: false,
            reminderMinutes = prefs[REMINDER_MINUTES] ?: AppSettings.DEFAULT_REMINDER_MINUTES
        )
    }

    suspend fun setNewWordsPerDay(value: Int) {
        preferences.edit { it[NEW_WORDS] = value.coerceIn(AppSettings.NEW_WORDS_RANGE) }
    }

    suspend fun setMaxReviews(value: Int) {
        preferences.edit { it[MAX_REVIEWS] = value.coerceIn(AppSettings.MAX_REVIEWS_RANGE) }
    }

    suspend fun setThemes(themeIds: Set<String>) {
        preferences.edit { it[THEMES] = themeIds }
    }

    suspend fun setMaxLevel(value: Int) {
        preferences.edit { it[MAX_LEVEL] = value.coerceIn(1, 3) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        preferences.edit { it[THEME_MODE] = mode.name }
    }

    suspend fun setReminder(enabled: Boolean, minutes: Int) {
        preferences.edit {
            it[REMINDER_ENABLED] = enabled
            it[REMINDER_MINUTES] = minutes.coerceIn(0, 24 * 60 - 1)
        }
    }

    // Restauration d'une sauvegarde : tous les réglages sont remplacés.
    suspend fun replaceAll(settings: AppSettings) {
        preferences.edit {
            it[NEW_WORDS] = settings.newWordsPerDay.coerceIn(AppSettings.NEW_WORDS_RANGE)
            it[MAX_REVIEWS] = settings.maxReviews.coerceIn(AppSettings.MAX_REVIEWS_RANGE)
            it[THEMES] = settings.themeIds
            it[MAX_LEVEL] = settings.maxLevel.coerceIn(1, 3)
            it[THEME_MODE] = settings.themeMode.name
            it[REMINDER_ENABLED] = settings.reminderEnabled
            it[REMINDER_MINUTES] = settings.reminderMinutes
        }
    }

    private companion object {
        val NEW_WORDS = intPreferencesKey("new_words_per_day")
        val MAX_REVIEWS = intPreferencesKey("max_reviews")
        val THEMES = stringSetPreferencesKey("new_word_themes")
        val MAX_LEVEL = intPreferencesKey("max_level")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")
    }
}
