package com.paulfvt.vocabtoeic.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class AppSettings(
    val newWordsPerDay: Int = DEFAULT_NEW_WORDS,
    val maxReviews: Int = DEFAULT_MAX_REVIEWS,
    // Thèmes d'où viennent les nouveaux mots ; vide = tous.
    val themeIds: Set<String> = emptySet(),
    val maxLevel: Int = 3
) {
    companion object {
        const val DEFAULT_NEW_WORDS = 10
        const val DEFAULT_MAX_REVIEWS = 100
        val NEW_WORDS_RANGE = 0..30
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
            maxLevel = prefs[MAX_LEVEL] ?: 3
        )
    }

    suspend fun setNewWordsPerDay(value: Int) {
        preferences.edit { it[NEW_WORDS] = value.coerceIn(AppSettings.NEW_WORDS_RANGE) }
    }

    suspend fun setMaxReviews(value: Int) {
        preferences.edit { it[MAX_REVIEWS] = value.coerceAtLeast(10) }
    }

    suspend fun setThemes(themeIds: Set<String>) {
        preferences.edit { it[THEMES] = themeIds }
    }

    suspend fun setMaxLevel(value: Int) {
        preferences.edit { it[MAX_LEVEL] = value.coerceIn(1, 3) }
    }

    private companion object {
        val NEW_WORDS = intPreferencesKey("new_words_per_day")
        val MAX_REVIEWS = intPreferencesKey("max_reviews")
        val THEMES = stringSetPreferencesKey("new_word_themes")
        val MAX_LEVEL = intPreferencesKey("max_level")
    }
}
