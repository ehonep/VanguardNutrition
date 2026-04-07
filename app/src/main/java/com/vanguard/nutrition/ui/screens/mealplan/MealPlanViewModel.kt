package com.vanguard.nutrition.ui.screens.mealplan

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.MealPlanDao
import com.vanguard.nutrition.data.database.NutrientTargetDao
import com.vanguard.nutrition.data.model.MealType
import com.vanguard.nutrition.ui.theme.NutritionColors
import com.vanguard.nutrition.util.MealPlanGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

data class WeekDay(
    val date: String,
    val dayShort: String,
    val dayNumber: String,
    val isToday: Boolean,
    val isCompleted: Boolean = false
)

data class DayMeal(
    val mealType: MealType,
    val mealTypeName: String,
    val recipeName: String,
    val recipeId: Long? = null,
    val scheduledTime: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val prepTimeMin: Int = 15,
    val color: Color
)

data class MealPlanState(
    val weekNumber: Int = 1,
    val selectedDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val weekDays: List<WeekDay> = emptyList(),
    val dayMeals: List<DayMeal> = emptyList(),
    val dayTotalCalories: Int = 0,
    val dayTotalProtein: Float = 0f,
    val dayTotalCarbs: Float = 0f,
    val dayTotalFat: Float = 0f,
    val mealPrepMode: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class MealPlanViewModel @Inject constructor(
    private val mealPlanDao: MealPlanDao,
    private val nutrientTargetDao: NutrientTargetDao,
    private val mealPlanGenerator: MealPlanGenerator
) : ViewModel() {

    private val _state = MutableStateFlow(MealPlanState())
    val state = _state.asStateFlow()

    init {
        loadWeek()
        loadDayMeals()
    }

    private fun loadWeek() {
        val today = LocalDate.now()
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekDays = (0..6).map { offset ->
            val date = monday.plusDays(offset.toLong())
            val dayNames = listOf("MO", "DI", "MI", "DO", "FR", "SA", "SO")
            WeekDay(
                date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                dayShort = dayNames[offset],
                dayNumber = date.dayOfMonth.toString(),
                isToday = date == today
            )
        }
        _state.value = _state.value.copy(
            weekDays = weekDays,
            weekNumber = today.get(java.time.temporal.WeekFields.ISO.weekOfYear())
        )
    }

    fun selectDate(date: String) {
        _state.value = _state.value.copy(selectedDate = date)
        loadDayMeals()
    }

    private fun loadDayMeals() {
        viewModelScope.launch {
            mealPlanDao.getForDate(_state.value.selectedDate).collect { plans ->
                if (plans.isEmpty()) {
                    // Show default template meals
                    val defaults = listOf(
                        DayMeal(MealType.BREAKFAST, "Frühstück", "Plan erstellen", null, "07:00", 0, 0f, 0f, 0f, 10, NutritionColors.Breakfast),
                        DayMeal(MealType.LUNCH, "Mittagessen", "Plan erstellen", null, "12:00", 0, 0f, 0f, 0f, 20, NutritionColors.Lunch),
                        DayMeal(MealType.SNACK, "Snack", "Plan erstellen", null, "15:30", 0, 0f, 0f, 0f, 5, NutritionColors.Snack),
                        DayMeal(MealType.DINNER, "Abendessen", "Plan erstellen", null, "19:00", 0, 0f, 0f, 0f, 25, NutritionColors.Dinner)
                    )
                    _state.value = _state.value.copy(
                        dayMeals = defaults,
                        dayTotalCalories = 0,
                        dayTotalProtein = 0f,
                        dayTotalCarbs = 0f,
                        dayTotalFat = 0f,
                        isLoading = false
                    )
                } else {
                    val meals = plans.map { plan ->
                        DayMeal(
                            mealType = plan.mealType,
                            mealTypeName = getMealTypeName(plan.mealType),
                            recipeName = plan.customName.ifEmpty { "Mahlzeit" },
                            recipeId = plan.recipeId,
                            scheduledTime = plan.scheduledTime,
                            calories = plan.targetCalories.toInt(),
                            protein = plan.targetProtein,
                            carbs = plan.targetCarbs,
                            fat = plan.targetFat,
                            color = getMealColor(plan.mealType)
                        )
                    }
                    _state.value = _state.value.copy(
                        dayMeals = meals,
                        dayTotalCalories = meals.sumOf { it.calories },
                        dayTotalProtein = meals.map { it.protein }.sum(),
                        dayTotalCarbs = meals.map { it.carbs }.sum(),
                        dayTotalFat = meals.map { it.fat }.sum(),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun generateCurrentWeekPlan() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val today = LocalDate.now()
            val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            mealPlanGenerator.generateWeekPlan(monday)
        }
    }

    fun toggleMealPrepMode() {
        _state.value = _state.value.copy(mealPrepMode = !_state.value.mealPrepMode)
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

    private fun getMealColor(type: MealType): Color = when (type) {
        MealType.BREAKFAST -> NutritionColors.Breakfast
        MealType.LUNCH -> NutritionColors.Lunch
        MealType.DINNER -> NutritionColors.Dinner
        MealType.SNACK -> NutritionColors.Snack
        MealType.CHEAT -> NutritionColors.Cheat
        MealType.PRE_WORKOUT -> NutritionColors.Snack
        MealType.POST_WORKOUT -> NutritionColors.Lunch
    }
}
