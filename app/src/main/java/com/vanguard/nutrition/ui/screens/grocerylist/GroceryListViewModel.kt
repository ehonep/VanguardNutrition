package com.vanguard.nutrition.ui.screens.grocerylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.FoodDao
import com.vanguard.nutrition.data.database.GroceryItemDao
import com.vanguard.nutrition.data.database.MealPlanDao
import com.vanguard.nutrition.data.database.RecipeDao
import com.vanguard.nutrition.data.database.RecipeIngredientDao
import com.vanguard.nutrition.data.model.GroceryItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

data class GroceryListState(
    val items: List<GroceryItem> = emptyList(),
    val isLoading: Boolean = true,
    val isGenerating: Boolean = false,
    val weekLabel: String = ""
)

@HiltViewModel
class GroceryListViewModel @Inject constructor(
    private val groceryItemDao: GroceryItemDao,
    private val mealPlanDao: MealPlanDao,
    private val recipeDao: RecipeDao,
    private val recipeIngredientDao: RecipeIngredientDao,
    private val foodDao: FoodDao
) : ViewModel() {

    private val _state = MutableStateFlow(GroceryListState())
    val state = _state.asStateFlow()

    private val weekStart: String
    private val weekEnd: String

    init {
        val today = LocalDate.now()
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sunday = monday.plusDays(6)
        weekStart = monday.format(DateTimeFormatter.ISO_LOCAL_DATE)
        weekEnd = sunday.format(DateTimeFormatter.ISO_LOCAL_DATE)

        val label = "${monday.dayOfMonth}. ${germanMonth(monday.monthValue)} – ${sunday.dayOfMonth}. ${germanMonth(sunday.monthValue)}"
        _state.value = _state.value.copy(weekLabel = "Woche $label")

        loadItems()
    }

    private fun loadItems() {
        viewModelScope.launch {
            groceryItemDao.getForWeek(weekStart).collect { items ->
                _state.value = _state.value.copy(items = items, isLoading = false)
            }
        }
    }

    fun toggleItem(item: GroceryItem) {
        viewModelScope.launch {
            groceryItemDao.update(item.copy(isChecked = !item.isChecked))
        }
    }

    fun clearList() {
        viewModelScope.launch {
            groceryItemDao.deleteForWeek(weekStart)
        }
    }

    fun generateFromMealPlan() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isGenerating = true)

            // Delete existing items for this week
            groceryItemDao.deleteForWeek(weekStart)

            // Get meal plans for the week
            val mealPlans = mealPlanDao.getForWeekOnce(weekStart, weekEnd)

            // Get unique recipe IDs from meal plans
            val recipeIds = mealPlans.mapNotNull { it.recipeId }.distinct()

            // Aggregate ingredients across all recipes
            val ingredientMap = mutableMapOf<Long, AggregatedIngredient>()

            for (recipeId in recipeIds) {
                val ingredients = recipeIngredientDao.getForRecipe(recipeId)
                for (ingredient in ingredients) {
                    val existing = ingredientMap[ingredient.foodId]
                    if (existing != null) {
                        ingredientMap[ingredient.foodId] = existing.copy(
                            totalAmountG = existing.totalAmountG + ingredient.amountG,
                            displayAmount = existing.displayAmount + ingredient.displayAmount
                        )
                    } else {
                        val food = foodDao.getById(ingredient.foodId)
                        if (food != null) {
                            ingredientMap[ingredient.foodId] = AggregatedIngredient(
                                foodId = food.id,
                                name = food.name,
                                category = food.category,
                                totalAmountG = ingredient.amountG,
                                displayUnit = ingredient.displayUnit,
                                displayAmount = ingredient.displayAmount
                            )
                        }
                    }
                }
            }

            // Convert to GroceryItems
            val groceryItems = ingredientMap.values.map { agg ->
                GroceryItem(
                    name = agg.name,
                    amount = if (agg.displayAmount > 0) agg.displayAmount else agg.totalAmountG,
                    unit = if (agg.displayAmount > 0) agg.displayUnit else "g",
                    category = mapFoodCategoryToGrocery(agg.category),
                    isChecked = false,
                    weekStartDate = weekStart
                )
            }

            if (groceryItems.isNotEmpty()) {
                groceryItemDao.insertAll(groceryItems)
            }

            _state.value = _state.value.copy(isGenerating = false)
        }
    }

    private data class AggregatedIngredient(
        val foodId: Long,
        val name: String,
        val category: String,
        val totalAmountG: Float,
        val displayUnit: String,
        val displayAmount: Float
    )

    private fun mapFoodCategoryToGrocery(foodCategory: String): String {
        return when {
            foodCategory.contains("Gemüse", true) || foodCategory.contains("Obst", true) || foodCategory.contains("Frucht", true) -> "Gemüse & Obst"
            foodCategory.contains("Fleisch", true) || foodCategory.contains("Fisch", true) || foodCategory.contains("Meeresfrüchte", true) -> "Fleisch & Fisch"
            foodCategory.contains("Milch", true) || foodCategory.contains("Käse", true) || foodCategory.contains("Joghurt", true) || foodCategory.contains("Ei", true) -> "Milchprodukte"
            foodCategory.contains("Getreide", true) || foodCategory.contains("Hülsen", true) || foodCategory.contains("Reis", true) || foodCategory.contains("Nudel", true) || foodCategory.contains("Brot", true) -> "Getreide & Hülsenfrüchte"
            foodCategory.contains("Gewürz", true) || foodCategory.contains("Öl", true) || foodCategory.contains("Sauce", true) || foodCategory.contains("Nuss", true) -> "Gewürze & Öle"
            else -> "Sonstiges"
        }
    }

    private fun germanMonth(month: Int): String = when (month) {
        1 -> "Jan"; 2 -> "Feb"; 3 -> "März"; 4 -> "April"
        5 -> "Mai"; 6 -> "Juni"; 7 -> "Juli"; 8 -> "Aug"
        9 -> "Sept"; 10 -> "Okt"; 11 -> "Nov"; 12 -> "Dez"
        else -> ""
    }
}
