package com.vanguard.nutrition.ui.screens.foodsearch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.FoodDao
import com.vanguard.nutrition.data.database.FoodLogDao
import com.vanguard.nutrition.data.model.Food
import com.vanguard.nutrition.data.model.FoodLog
import com.vanguard.nutrition.data.model.MealType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

enum class SearchTab { SEARCH, FAVORITES, RECENT, TEMPLATES }

data class FoodSearchState(
    val query: String = "",
    val results: List<Food> = emptyList(),
    val favoriteIds: Set<Long> = emptySet(),
    val activeTab: SearchTab = SearchTab.SEARCH,

    // Quick add
    val showQuickAdd: Boolean = false,
    val quickAddName: String = "",
    val quickAddCalories: String = "",
    val quickAddProtein: String = "",
    val quickAddCarbs: String = "",
    val quickAddFat: String = "",

    // Selected food detail
    val selectedFood: Food? = null,
    val portionG: Float = 100f,
    val selectedMealType: MealType = MealType.LUNCH,
    val saveAsTemplate: Boolean = false,

    val isLoading: Boolean = false
)

@HiltViewModel
class FoodSearchViewModel @Inject constructor(
    private val foodDao: FoodDao,
    private val foodLogDao: FoodLogDao
) : ViewModel() {

    private val _state = MutableStateFlow(FoodSearchState())
    val state = _state.asStateFlow()

    private var searchJob: Job? = null
    private val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    fun search(query: String) {
        _state.value = _state.value.copy(query = query, activeTab = SearchTab.SEARCH)

        // Debounce search 300ms
        searchJob?.cancel()
        if (query.length >= 2) {
            searchJob = viewModelScope.launch {
                delay(300)
                _state.value = _state.value.copy(isLoading = true)
                val results = foodDao.search(query, 30)
                _state.value = _state.value.copy(results = results, isLoading = false)
            }
        } else {
            _state.value = _state.value.copy(results = emptyList())
        }
    }

    fun showFavorites() {
        _state.value = _state.value.copy(activeTab = SearchTab.FAVORITES)
        // TODO: Load favorites from a favorites table
    }

    fun showRecent() {
        viewModelScope.launch {
            _state.value = _state.value.copy(activeTab = SearchTab.RECENT)
            // Load recent food logs and get unique foods
            foodLogDao.getForDate(today).collect { logs ->
                val foodIds = logs.mapNotNull { it.foodId }.distinct()
                val foods = foodIds.mapNotNull { foodDao.getById(it) }
                _state.value = _state.value.copy(results = foods)
            }
        }
    }

    fun showTemplates() {
        _state.value = _state.value.copy(activeTab = SearchTab.TEMPLATES)
        // TODO: Load saved templates
    }

    fun copyYesterday(mealType: MealType) {
        viewModelScope.launch {
            val yesterday = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
            foodLogDao.getForRange(yesterday, yesterday).collect { logs ->
                val filtered = logs.filter { it.mealType == mealType }
                filtered.forEach { log ->
                    foodLogDao.insert(
                        log.copy(
                            id = 0,
                            date = today,
                            loggedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    fun selectFood(food: Food) {
        _state.value = _state.value.copy(
            selectedFood = food,
            portionG = food.servingSizeG.coerceAtLeast(100f)
        )
    }

    fun setPortion(grams: Float) {
        _state.value = _state.value.copy(portionG = grams)
    }

    fun setMealType(type: MealType) {
        _state.value = _state.value.copy(selectedMealType = type)
    }

    fun setSaveAsTemplate(save: Boolean) {
        _state.value = _state.value.copy(saveAsTemplate = save)
    }

    fun toggleFavorite(food: Food) {
        val current = _state.value.favoriteIds.toMutableSet()
        if (current.contains(food.id)) current.remove(food.id) else current.add(food.id)
        _state.value = _state.value.copy(favoriteIds = current)
        // TODO: Persist favorites
    }

    fun logSelectedFood() {
        val food = _state.value.selectedFood ?: return
        val factor = _state.value.portionG / 100f

        viewModelScope.launch {
            foodLogDao.insert(
                FoodLog(
                    date = today,
                    mealType = _state.value.selectedMealType,
                    foodId = food.id,
                    customName = food.name,
                    amountG = _state.value.portionG,
                    calories = food.caloriesPer100g * factor,
                    protein = food.proteinPer100g * factor,
                    carbs = food.carbsPer100g * factor,
                    fat = food.fatPer100g * factor,
                    fiber = food.fiberPer100g * factor,
                    source = "search"
                )
            )
            // Reset selection
            _state.value = _state.value.copy(selectedFood = null, portionG = 100f)
        }
    }

    // ═══════════════════════════════════════════════════════════
    // QUICK ADD
    // ═══════════════════════════════════════════════════════════

    fun toggleQuickAdd() {
        _state.value = _state.value.copy(showQuickAdd = !_state.value.showQuickAdd)
    }

    fun updateQuickAddName(name: String) { _state.value = _state.value.copy(quickAddName = name) }
    fun updateQuickAddCal(v: String) { _state.value = _state.value.copy(quickAddCalories = v) }
    fun updateQuickAddProtein(v: String) { _state.value = _state.value.copy(quickAddProtein = v) }
    fun updateQuickAddCarbs(v: String) { _state.value = _state.value.copy(quickAddCarbs = v) }
    fun updateQuickAddFat(v: String) { _state.value = _state.value.copy(quickAddFat = v) }

    fun logQuickAdd(mealType: MealType) {
        viewModelScope.launch {
            foodLogDao.insert(
                FoodLog(
                    date = today,
                    mealType = mealType,
                    customName = _state.value.quickAddName.ifEmpty { "Schnell-Eintrag" },
                    calories = _state.value.quickAddCalories.toFloatOrNull() ?: 0f,
                    protein = _state.value.quickAddProtein.toFloatOrNull() ?: 0f,
                    carbs = _state.value.quickAddCarbs.toFloatOrNull() ?: 0f,
                    fat = _state.value.quickAddFat.toFloatOrNull() ?: 0f,
                    source = "quick_add"
                )
            )
            // Reset
            _state.value = _state.value.copy(
                showQuickAdd = false,
                quickAddName = "",
                quickAddCalories = "",
                quickAddProtein = "",
                quickAddCarbs = "",
                quickAddFat = ""
            )
        }
    }
}
