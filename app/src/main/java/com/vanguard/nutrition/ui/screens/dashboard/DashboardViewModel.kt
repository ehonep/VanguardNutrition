package com.vanguard.nutrition.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.*
import com.vanguard.nutrition.data.model.*
import com.vanguard.nutrition.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class DashboardState(
    val userName: String = "",
    val todayDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val greeting: String = "",

    // Calorie progress
    val consumedCalories: Int = 0,
    val targetCalories: Int = 2500,
    val burnedCalories: Int = 0,

    // Macro progress
    val consumedProtein: Float = 0f,
    val targetProtein: Float = 160f,
    val consumedCarbs: Float = 0f,
    val targetCarbs: Float = 300f,
    val consumedFat: Float = 0f,
    val targetFat: Float = 80f,

    // Water
    val waterConsumedMl: Int = 0,
    val waterTargetMl: Int = 3000,

    // Today's meals
    val meals: List<DashboardMeal> = emptyList(),

    // Streak
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,

    // Deficiency alerts
    val deficiencyAlerts: List<NutrientDeficiencyAlert> = emptyList(),

    val isLoading: Boolean = true
)

data class DashboardMeal(
    val mealType: MealType,
    val name: String,
    val time: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val isLogged: Boolean
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val nutrientTargetDao: NutrientTargetDao,
    private val foodLogDao: FoodLogDao,
    private val mealPlanDao: MealPlanDao,
    private val waterLogDao: WaterLogDao,
    private val dailySummaryDao: DailySummaryDao,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()

    private val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            // Load profile
            val profile = userProfileDao.getProfileOnce()
            val targets = nutrientTargetDao.getTargetsOnce()

            if (profile != null && targets != null) {
                _state.value = _state.value.copy(
                    userName = profile.name,
                    targetCalories = targets.calories.toInt(),
                    targetProtein = targets.proteinG,
                    targetCarbs = targets.carbsG,
                    targetFat = targets.fatG,
                    waterTargetMl = targets.waterMl,
                    greeting = getGreeting(profile.name)
                )
            }

            // Observe food logs
            foodLogDao.getForDate(today).collect { logs ->
                _state.value = _state.value.copy(
                    consumedCalories = logs.sumOf { it.calories.toInt() },
                    consumedProtein = logs.sumOf { it.protein.toDouble() }.toFloat(),
                    consumedCarbs = logs.sumOf { it.carbs.toDouble() }.toFloat(),
                    consumedFat = logs.sumOf { it.fat.toDouble() }.toFloat(),
                    isLoading = false
                )
            }
        }

        // Observe water
        viewModelScope.launch {
            waterLogDao.getTotalForDate(today).collect { total ->
                _state.value = _state.value.copy(waterConsumedMl = total ?: 0)
            }
        }

        // Observe meal plans
        viewModelScope.launch {
            mealPlanDao.getForDate(today).collect { plans ->
                _state.value = _state.value.copy(
                    meals = plans.map { plan ->
                        DashboardMeal(
                            mealType = plan.mealType,
                            name = plan.customName.ifEmpty { getMealTypeName(plan.mealType) },
                            time = plan.scheduledTime,
                            calories = plan.targetCalories.toInt(),
                            protein = plan.targetProtein,
                            carbs = plan.targetCarbs,
                            fat = plan.targetFat,
                            isLogged = plan.isCompleted
                        )
                    }
                )
            }
        }

        // Load streak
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
    }

    fun addWater(ml: Int) {
        viewModelScope.launch {
            waterLogDao.insert(WaterLog(date = today, amountMl = ml))
        }
    }

    fun logMealCompleted(mealType: MealType) {
        viewModelScope.launch {
            val plans = mealPlanDao.getForDate(today).first()
            val plan = plans.find { it.mealType == mealType }
            if (plan != null) {
                mealPlanDao.update(plan.copy(isCompleted = true))
            }
        }
    }

    private fun getGreeting(name: String): String {
        val hour = java.time.LocalTime.now().hour
        val greeting = when {
            hour < 6 -> "Gute Nacht"
            hour < 12 -> "Guten Morgen"
            hour < 17 -> "Guten Tag"
            hour < 21 -> "Guten Abend"
            else -> "Gute Nacht"
        }
        return "$greeting, $name"
    }

    private fun getMealTypeName(type: MealType): String = when (type) {
        MealType.BREAKFAST -> "Frühstück"
        MealType.LUNCH -> "Mittagessen"
        MealType.DINNER -> "Abendessen"
        MealType.SNACK -> "Snack"
        MealType.PRE_WORKOUT -> "Pre-Workout"
        MealType.POST_WORKOUT -> "Post-Workout"
        MealType.CHEAT -> "Cheat Meal"
    }
}
