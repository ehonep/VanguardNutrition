package com.vanguard.nutrition.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.NutrientTargetDao
import com.vanguard.nutrition.data.database.UserProfileDao
import com.vanguard.nutrition.data.model.*
import com.vanguard.nutrition.data.preferences.UserPreferences
import com.vanguard.nutrition.util.MealPlanGenerator
import com.vanguard.nutrition.util.NutritionEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingState(
    val currentStep: Int = 0,
    val totalSteps: Int = 7,
    val name: String = "",
    val age: Int = 25,
    val gender: Gender = Gender.MALE,
    val heightCm: Float = 175f,
    val weightKg: Float = 80f,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATELY_ACTIVE,
    val goal: Goal = Goal.BUILD_MUSCLE,
    val experienceLevel: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
    val dietaryRestriction: DietaryRestriction = DietaryRestriction.NONE,
    val allergies: Set<String> = emptySet(),
    val excludedFoods: Set<String> = emptySet(),
    val mealsPerDay: Int = 4,
    val wakeUpTime: String = "06:00",
    val sleepTime: String = "22:00",
    val workoutTime: String = "17:00",
    val intermittentFasting: Boolean = false,
    val isSaving: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val nutrientTargetDao: NutrientTargetDao,
    private val userPreferences: UserPreferences,
    private val mealPlanGenerator: MealPlanGenerator
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state = _state.asStateFlow()

    fun nextStep() {
        _state.value = _state.value.copy(currentStep = (_state.value.currentStep + 1).coerceAtMost(6))
    }

    fun prevStep() {
        _state.value = _state.value.copy(currentStep = (_state.value.currentStep - 1).coerceAtLeast(0))
    }

    fun updateName(name: String) { _state.value = _state.value.copy(name = name) }
    fun updateAge(age: Int) { _state.value = _state.value.copy(age = age) }
    fun updateGender(gender: Gender) { _state.value = _state.value.copy(gender = gender) }
    fun updateHeight(h: Float) { _state.value = _state.value.copy(heightCm = h) }
    fun updateWeight(w: Float) { _state.value = _state.value.copy(weightKg = w) }
    fun updateActivityLevel(l: ActivityLevel) { _state.value = _state.value.copy(activityLevel = l) }
    fun updateGoal(g: Goal) { _state.value = _state.value.copy(goal = g) }
    fun updateExperience(e: ExperienceLevel) { _state.value = _state.value.copy(experienceLevel = e) }
    fun updateDietRestriction(d: DietaryRestriction) { _state.value = _state.value.copy(dietaryRestriction = d) }
    fun updateMealsPerDay(m: Int) { _state.value = _state.value.copy(mealsPerDay = m) }
    fun updateWakeUp(t: String) { _state.value = _state.value.copy(wakeUpTime = t) }
    fun updateSleep(t: String) { _state.value = _state.value.copy(sleepTime = t) }
    fun updateWorkout(t: String) { _state.value = _state.value.copy(workoutTime = t) }
    fun updateIF(enabled: Boolean) { _state.value = _state.value.copy(intermittentFasting = enabled) }

    fun toggleAllergy(allergy: String) {
        val current = _state.value.allergies.toMutableSet()
        if (current.contains(allergy)) current.remove(allergy) else current.add(allergy)
        _state.value = _state.value.copy(allergies = current)
    }

    fun toggleExcludedFood(food: String) {
        val current = _state.value.excludedFoods.toMutableSet()
        if (current.contains(food)) current.remove(food) else current.add(food)
        _state.value = _state.value.copy(excludedFoods = current)
    }

    fun completeOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isSaving = true)
            val s = _state.value

            // Calculate TDEE & macros
            val tdee = NutritionEngine.calculateTDEE(
                s.weightKg, s.heightCm, s.age, s.gender, s.activityLevel
            )
            val targetCal = NutritionEngine.calculateTargetCalories(
                tdee, s.goal, s.experienceLevel
            )
            val macros = NutritionEngine.calculateMacros(
                targetCal, s.weightKg, s.goal
            )
            val microTargets = NutritionEngine.calculateMicroTargets(s.gender, s.age)
            val waterTarget = NutritionEngine.calculateWaterTarget(s.weightKg)

            // Save profile
            val profile = UserProfile(
                name = s.name,
                age = s.age,
                gender = s.gender,
                heightCm = s.heightCm,
                weightKg = s.weightKg,
                activityLevel = s.activityLevel,
                goal = s.goal,
                experienceLevel = s.experienceLevel,
                dietaryRestriction = s.dietaryRestriction,
                allergies = s.allergies.joinToString(","),
                excludedFoods = s.excludedFoods.joinToString(","),
                mealsPerDay = s.mealsPerDay,
                targetCalories = targetCal,
                wakeUpTime = s.wakeUpTime,
                sleepTime = s.sleepTime,
                workoutTime = s.workoutTime,
                intermittentFasting = s.intermittentFasting,
                onboardingCompleted = true
            )
            userProfileDao.upsert(profile)

            // Save nutrient targets
            val targets = microTargets.copy(
                calories = targetCal.toFloat(),
                proteinG = macros.proteinG,
                carbsG = macros.carbsG,
                fatG = macros.fatG,
                fiberG = macros.fiberG,
                waterMl = waterTarget,
                proteinPerMealG = macros.proteinG / s.mealsPerDay
            )
            nutrientTargetDao.upsert(targets)

            // Mark onboarding complete
            userPreferences.setOnboardingCompleted(true)

            // Auto-generate first week meal plan
            mealPlanGenerator.generateWeekPlan()

            _state.value = _state.value.copy(isSaving = false)
            onDone()
        }
    }
}
