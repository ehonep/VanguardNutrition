package com.vanguard.nutrition.ui.screens.recipedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.FoodLogDao
import com.vanguard.nutrition.data.database.RecipeDao
import com.vanguard.nutrition.data.model.FoodLog
import com.vanguard.nutrition.data.model.MealType
import com.vanguard.nutrition.data.model.Recipe
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class RecipeDetailState(
    val recipe: Recipe? = null,
    val steps: List<String> = emptyList(),
    val servingMultiplier: Float = 1f,
    val isLoading: Boolean = true,
    val isLogged: Boolean = false
)

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recipeDao: RecipeDao,
    private val foodLogDao: FoodLogDao
) : ViewModel() {

    private val _state = MutableStateFlow(RecipeDetailState())
    val state = _state.asStateFlow()

    private val recipeId: Long = savedStateHandle.get<Long>("recipeId") ?: 0L

    init {
        loadRecipe()
    }

    private fun loadRecipe() {
        viewModelScope.launch {
            val recipe = recipeDao.getById(recipeId)
            if (recipe != null) {
                val steps = recipe.instructions
                    .split("\n")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .map { line ->
                        // Remove leading "1. ", "2. " etc.
                        line.replace(Regex("^\\d+\\.\\s*"), "")
                    }

                _state.value = _state.value.copy(
                    recipe = recipe,
                    steps = steps,
                    servingMultiplier = recipe.servings.toFloat(),
                    isLoading = false
                )
            } else {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    fun setServingMultiplier(value: Float) {
        _state.value = _state.value.copy(servingMultiplier = value)
    }

    fun toggleFavorite() {
        val recipe = _state.value.recipe ?: return
        val updated = recipe.copy(isFavorite = !recipe.isFavorite)
        _state.value = _state.value.copy(recipe = updated)
        viewModelScope.launch {
            recipeDao.update(updated)
        }
    }

    fun logRecipe(mealType: MealType) {
        val recipe = _state.value.recipe ?: return
        val scale = _state.value.servingMultiplier / recipe.servings.toFloat()
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

        viewModelScope.launch {
            foodLogDao.insert(
                FoodLog(
                    date = today,
                    mealType = mealType,
                    recipeId = recipe.id,
                    customName = recipe.name,
                    amountG = 0f,
                    calories = recipe.totalCalories * scale,
                    protein = recipe.totalProtein * scale,
                    carbs = recipe.totalCarbs * scale,
                    fat = recipe.totalFat * scale,
                    source = "recipe"
                )
            )
            _state.value = _state.value.copy(isLogged = true)
        }
    }
}
