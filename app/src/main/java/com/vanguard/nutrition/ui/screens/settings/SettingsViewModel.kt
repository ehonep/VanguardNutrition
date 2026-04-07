package com.vanguard.nutrition.ui.screens.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.UserProfileDao
import com.vanguard.nutrition.data.model.*
import com.vanguard.nutrition.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsState(
    val userName: String = "",
    val age: Int = 25,
    val heightCm: Float = 175f,
    val weightKg: Float = 80f,
    val goalName: String = "",
    val activityName: String = "",
    val targetCalories: Int = 2500,
    val darkTheme: Boolean = true,
    val language: String = "de",
    val mealReminders: Boolean = true,
    val waterReminders: Boolean = true,
    val weeklyReview: Boolean = true,
    val healthConnected: Boolean = false,
    val primeConnected: Boolean = false,
    val hypertrophyConnected: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state = _state.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            userProfileDao.getProfile().collect { profile ->
                if (profile != null) {
                    _state.value = _state.value.copy(
                        userName = profile.name,
                        age = profile.age,
                        heightCm = profile.heightCm,
                        weightKg = profile.weightKg,
                        goalName = when (profile.goal) {
                            Goal.LOSE_FAT -> "Fettabbau"
                            Goal.BUILD_MUSCLE -> "Muskelaufbau"
                            Goal.LEAN_BULK -> "Lean Bulk"
                            Goal.MAINTAIN -> "Gewicht halten"
                            Goal.RECOMP -> "Rekomposition"
                        },
                        activityName = when (profile.activityLevel) {
                            ActivityLevel.SEDENTARY -> "Sitzend"
                            ActivityLevel.LIGHTLY_ACTIVE -> "Leicht aktiv"
                            ActivityLevel.MODERATELY_ACTIVE -> "Moderat"
                            ActivityLevel.VERY_ACTIVE -> "Sehr aktiv"
                            ActivityLevel.EXTRA_ACTIVE -> "Extrem aktiv"
                        },
                        targetCalories = profile.targetCalories
                    )
                }
            }
        }

        viewModelScope.launch {
            userPreferences.darkTheme.collect { dark ->
                _state.value = _state.value.copy(darkTheme = dark)
            }
        }

        viewModelScope.launch {
            userPreferences.language.collect { lang ->
                _state.value = _state.value.copy(language = lang)
            }
        }

        viewModelScope.launch {
            userPreferences.mealReminders.collect { enabled ->
                _state.value = _state.value.copy(mealReminders = enabled)
            }
        }

        viewModelScope.launch {
            userPreferences.waterReminders.collect { enabled ->
                _state.value = _state.value.copy(waterReminders = enabled)
            }
        }
    }

    fun setAccentColor(color: Color) {
        viewModelScope.launch {
            userPreferences.setAccentColor(color.toArgb().toLong() or 0xFF000000)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { userPreferences.setDarkTheme(enabled) }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { userPreferences.setLanguage(lang) }
    }

    fun setMealReminders(enabled: Boolean) {
        viewModelScope.launch { userPreferences.setMealReminders(enabled) }
    }

    fun setWaterReminders(enabled: Boolean) {
        viewModelScope.launch { userPreferences.setWaterReminders(enabled) }
    }

    fun setWeeklyReview(enabled: Boolean) {
        viewModelScope.launch { /* TODO */ }
    }

    fun createBackup() { /* TODO: JSON backup */ }
    fun restoreBackup() { /* TODO: JSON restore */ }
    fun exportCSV() { /* TODO: CSV export */ }
}
