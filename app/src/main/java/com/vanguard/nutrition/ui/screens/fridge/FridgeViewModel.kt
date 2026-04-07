package com.vanguard.nutrition.ui.screens.fridge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.FoodDao
import com.vanguard.nutrition.data.database.FridgeItemDao
import com.vanguard.nutrition.data.database.RecipeDao
import com.vanguard.nutrition.data.model.Food
import com.vanguard.nutrition.data.model.FridgeItem
import com.vanguard.nutrition.data.model.Recipe
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipeMatch(
    val recipe: Recipe,
    val matchPercent: Int,
    val matchedIngredients: List<String>,
    val missingIngredients: List<String>
)

data class FridgeState(
    val fridgeItems: List<FridgeItem> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<Food> = emptyList(),
    val isSearching: Boolean = false,
    val matchingRecipes: List<RecipeMatch> = emptyList(),
    val isMatching: Boolean = false,
    val suggestedIngredient: String? = null,
    val suggestedIngredientRecipeCount: Int = 0,
    val showResults: Boolean = false
)

@HiltViewModel
class FridgeViewModel @Inject constructor(
    private val fridgeItemDao: FridgeItemDao,
    private val foodDao: FoodDao,
    private val recipeDao: RecipeDao
) : ViewModel() {

    private val _state = MutableStateFlow(FridgeState())
    val state = _state.asStateFlow()

    private var searchJob: Job? = null
    private var allRecipes: List<Recipe> = emptyList()

    init {
        loadFridgeItems()
        loadRecipes()
    }

    private fun loadFridgeItems() {
        viewModelScope.launch {
            fridgeItemDao.getAll().collect { items ->
                _state.value = _state.value.copy(fridgeItems = items)
                if (items.isNotEmpty()) {
                    matchRecipes(items)
                } else {
                    _state.value = _state.value.copy(
                        matchingRecipes = emptyList(),
                        suggestedIngredient = null,
                        showResults = false
                    )
                }
            }
        }
    }

    private fun loadRecipes() {
        viewModelScope.launch {
            allRecipes = recipeDao.getAllOnce()
        }
    }

    fun updateSearch(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
        searchJob?.cancel()
        if (query.length < 2) {
            _state.value = _state.value.copy(searchResults = emptyList(), isSearching = false)
            return
        }
        searchJob = viewModelScope.launch {
            _state.value = _state.value.copy(isSearching = true)
            delay(300)
            val results = foodDao.search("%$query%")
            // Filter out items already in fridge
            val fridgeNames = _state.value.fridgeItems.map { it.name.lowercase() }.toSet()
            val filtered = results.filter { it.name.lowercase() !in fridgeNames }
            _state.value = _state.value.copy(searchResults = filtered.take(10), isSearching = false)
        }
    }

    fun addToFridge(food: Food) {
        viewModelScope.launch {
            fridgeItemDao.insert(FridgeItem(name = food.name, category = food.category))
            _state.value = _state.value.copy(searchQuery = "", searchResults = emptyList())
        }
    }

    fun addCustomItem(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            fridgeItemDao.insert(FridgeItem(name = name.trim()))
            _state.value = _state.value.copy(searchQuery = "", searchResults = emptyList())
        }
    }

    fun removeFromFridge(item: FridgeItem) {
        viewModelScope.launch {
            fridgeItemDao.delete(item)
        }
    }

    fun clearFridge() {
        viewModelScope.launch {
            fridgeItemDao.deleteAll()
        }
    }

    fun findRecipes() {
        _state.value = _state.value.copy(showResults = true)
    }

    private fun matchRecipes(fridgeItems: List<FridgeItem>) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isMatching = true)

            val fridgeNames = fridgeItems.map { it.name.lowercase().trim() }

            val matches = allRecipes.mapNotNull { recipe ->
                val recipeIngredients = recipe.ingredients
                    .split(",")
                    .map { it.trim().lowercase() }
                    .filter { it.isNotEmpty() }

                if (recipeIngredients.isEmpty()) return@mapNotNull null

                val matched = recipeIngredients.filter { ingredient ->
                    fridgeNames.any { fridgeName ->
                        ingredient.contains(fridgeName) || fridgeName.contains(ingredient)
                    }
                }

                val missing = recipeIngredients.filter { ingredient ->
                    !fridgeNames.any { fridgeName ->
                        ingredient.contains(fridgeName) || fridgeName.contains(ingredient)
                    }
                }

                val matchPercent = (matched.size * 100) / recipeIngredients.size

                if (matchPercent >= 30) {
                    RecipeMatch(
                        recipe = recipe,
                        matchPercent = matchPercent,
                        matchedIngredients = matched,
                        missingIngredients = missing
                    )
                } else null
            }
                .sortedByDescending { it.matchPercent }
                .take(20)

            // Find the most impactful missing ingredient (would unlock the most recipes)
            val allMissing = matches
                .filter { it.matchPercent in 50..90 }
                .flatMap { it.missingIngredients }
            val suggestion = allMissing
                .groupBy { it }
                .maxByOrNull { it.value.size }

            _state.value = _state.value.copy(
                matchingRecipes = matches,
                isMatching = false,
                suggestedIngredient = suggestion?.key?.replaceFirstChar { it.uppercase() },
                suggestedIngredientRecipeCount = suggestion?.value?.size ?: 0
            )
        }
    }

    fun acceptSuggestion() {
        val suggestion = _state.value.suggestedIngredient ?: return
        viewModelScope.launch {
            fridgeItemDao.insert(FridgeItem(name = suggestion))
            _state.value = _state.value.copy(suggestedIngredient = null)
        }
    }

    fun dismissSuggestion() {
        _state.value = _state.value.copy(suggestedIngredient = null)
    }
}
