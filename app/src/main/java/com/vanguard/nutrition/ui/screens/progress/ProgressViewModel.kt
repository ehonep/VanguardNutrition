package com.vanguard.nutrition.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.*
import com.vanguard.nutrition.data.model.Achievement
import com.vanguard.nutrition.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MilestoneUi(
    val title: String,
    val description: String,
    val isUnlocked: Boolean,
    val progress: Float
)

data class ProgressState(
    val todayScore: Int = 0,
    val weeklyAvgScore: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,

    // Weight
    val currentWeight: Float = 0f,
    val weightChange: Float = 0f,
    val currentBodyFat: Float? = null,

    // Macro averages
    val avgProtein: Float = 0f,
    val targetProtein: Float = 160f,
    val avgCarbs: Float = 0f,
    val targetCarbs: Float = 300f,
    val avgFat: Float = 0f,
    val targetFat: Float = 80f,

    // Micro averages
    val avgVitD: Float = 0f,
    val avgIron: Float = 0f,
    val avgCalcium: Float = 0f,
    val avgMagnesium: Float = 0f,
    val avgZinc: Float = 0f,
    val avgOmega3: Float = 0f,
    val avgVitC: Float = 0f,
    val avgPotassium: Float = 0f,

    val milestones: List<MilestoneUi> = defaultMilestones(),

    val isLoading: Boolean = true
)

private fun defaultMilestones() = listOf(
    MilestoneUi("Erste Mahlzeit", "Logge deine erste Mahlzeit", false, 0f),
    MilestoneUi("7-Tage Streak", "7 Tage am Stück geloggt", false, 0f),
    MilestoneUi("30-Tage Streak", "30 Tage am Stück geloggt", false, 0f),
    MilestoneUi("100-Tage Streak", "100 Tage am Stück geloggt", false, 0f),
    MilestoneUi("Perfekter Tag", "Score von 100 erreicht", false, 0f),
    MilestoneUi("Woche über 90", "Wochendurchschnitt über 90", false, 0f),
    MilestoneUi("Protein-Pro", "30 Tage Protein-Ziel erreicht", false, 0f),
    MilestoneUi("Wasser-Held", "14 Tage Wasser-Ziel erreicht", false, 0f),
    MilestoneUi("Wissens-Meister", "Alle Knowledge-Module abgeschlossen", false, 0f)
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val weightLogDao: WeightLogDao,
    private val dailySummaryDao: DailySummaryDao,
    private val nutrientTargetDao: NutrientTargetDao,
    private val achievementDao: AchievementDao,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(ProgressState())
    val state = _state.asStateFlow()

    init {
        loadProgress()
    }

    private fun loadProgress() {
        // Load streaks
        viewModelScope.launch {
            userPreferences.currentStreak.collect { streak ->
                _state.value = _state.value.copy(currentStreak = streak)
            }
        }
        viewModelScope.launch {
            userPreferences.longestStreak.collect { longest ->
                _state.value = _state.value.copy(longestStreak = longest)
            }
        }

        // Load weight
        viewModelScope.launch {
            weightLogDao.getRecent(30).collect { logs ->
                if (logs.isNotEmpty()) {
                    val latest = logs.first()
                    val weekAgo = logs.find { log ->
                        val diff = java.time.LocalDate.parse(logs.first().date).toEpochDay() -
                                java.time.LocalDate.parse(log.date).toEpochDay()
                        diff >= 7
                    }
                    _state.value = _state.value.copy(
                        currentWeight = latest.weightKg,
                        currentBodyFat = latest.bodyFatPercent,
                        weightChange = if (weekAgo != null) latest.weightKg - weekAgo.weightKg else 0f,
                        isLoading = false
                    )
                }
            }
        }

        // Load targets
        viewModelScope.launch {
            nutrientTargetDao.getTargets().collect { targets ->
                if (targets != null) {
                    _state.value = _state.value.copy(
                        targetProtein = targets.proteinG,
                        targetCarbs = targets.carbsG,
                        targetFat = targets.fatG
                    )
                }
            }
        }

        // Load achievements
        viewModelScope.launch {
            achievementDao.getAll().collect { achievements ->
                if (achievements.isNotEmpty()) {
                    _state.value = _state.value.copy(
                        milestones = achievements.map {
                            MilestoneUi(it.title, it.description, it.isUnlocked, it.progress)
                        }
                    )
                }
            }
        }
    }
}
