package com.vanguard.nutrition.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vanguard_nutrition_prefs")

@Singleton
class UserPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        // Appearance
        val ACCENT_COLOR = longPreferencesKey("accent_color")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language")

        // Onboarding
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

        // Notifications
        val MEAL_REMINDERS = booleanPreferencesKey("meal_reminders")
        val WATER_REMINDERS = booleanPreferencesKey("water_reminders")
        val WEEKLY_REVIEW = booleanPreferencesKey("weekly_review")

        // Tracking
        val AUTO_LOG_WATER_FROM_WATCH = booleanPreferencesKey("auto_log_water_watch")
        val AUTO_LOG_CALORIES_BURNED = booleanPreferencesKey("auto_log_calories_burned")
        val BARCODE_SCANNER_ENABLED = booleanPreferencesKey("barcode_scanner")

        // Units
        val USE_METRIC = booleanPreferencesKey("use_metric")

        // Knowledge progress
        val COMPLETED_TOPICS = stringPreferencesKey("completed_topics")

        // Streak
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val LONGEST_STREAK = intPreferencesKey("longest_streak")
        val LAST_LOGGED_DATE = stringPreferencesKey("last_logged_date")
    }

    // ═══════════════════════════════════════════════════════════
    // ACCENT COLOR
    // ═══════════════════════════════════════════════════════════

    val accentColor: Flow<Long> = dataStore.data.map { prefs ->
        prefs[ACCENT_COLOR] ?: 0xFFD4A941 // Default Gold
    }

    suspend fun setAccentColor(colorLong: Long) {
        dataStore.edit { it[ACCENT_COLOR] = colorLong }
    }

    // ═══════════════════════════════════════════════════════════
    // DARK THEME
    // ═══════════════════════════════════════════════════════════

    val darkTheme: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[DARK_THEME] ?: true
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { it[DARK_THEME] = enabled }
    }

    // ═══════════════════════════════════════════════════════════
    // LANGUAGE
    // ═══════════════════════════════════════════════════════════

    val language: Flow<String> = dataStore.data.map { prefs ->
        prefs[LANGUAGE] ?: "de"
    }

    suspend fun setLanguage(lang: String) {
        dataStore.edit { it[LANGUAGE] = lang }
    }

    // ═══════════════════════════════════════════════════════════
    // ONBOARDING
    // ═══════════════════════════════════════════════════════════

    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    // ═══════════════════════════════════════════════════════════
    // NOTIFICATIONS
    // ═══════════════════════════════════════════════════════════

    val mealReminders: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[MEAL_REMINDERS] ?: true
    }

    suspend fun setMealReminders(enabled: Boolean) {
        dataStore.edit { it[MEAL_REMINDERS] = enabled }
    }

    val waterReminders: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[WATER_REMINDERS] ?: true
    }

    suspend fun setWaterReminders(enabled: Boolean) {
        dataStore.edit { it[WATER_REMINDERS] = enabled }
    }

    // ═══════════════════════════════════════════════════════════
    // STREAK
    // ═══════════════════════════════════════════════════════════

    val currentStreak: Flow<Int> = dataStore.data.map { prefs ->
        prefs[CURRENT_STREAK] ?: 0
    }

    val longestStreak: Flow<Int> = dataStore.data.map { prefs ->
        prefs[LONGEST_STREAK] ?: 0
    }

    suspend fun updateStreak(current: Int, longest: Int, lastDate: String) {
        dataStore.edit {
            it[CURRENT_STREAK] = current
            it[LONGEST_STREAK] = longest
            it[LAST_LOGGED_DATE] = lastDate
        }
    }

    // ═══════════════════════════════════════════════════════════
    // COMPLETED KNOWLEDGE TOPICS
    // ═══════════════════════════════════════════════════════════

    val completedTopics: Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[COMPLETED_TOPICS]?.split(",")?.toSet() ?: emptySet()
    }

    suspend fun markTopicCompleted(topicId: String) {
        dataStore.edit { prefs ->
            val current = prefs[COMPLETED_TOPICS]?.split(",")?.toMutableSet() ?: mutableSetOf()
            current.add(topicId)
            prefs[COMPLETED_TOPICS] = current.joinToString(",")
        }
    }
}
