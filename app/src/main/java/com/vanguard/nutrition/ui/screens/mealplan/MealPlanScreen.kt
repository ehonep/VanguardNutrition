package com.vanguard.nutrition.ui.screens.mealplan

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

@Composable
fun MealPlanScreen(
    onNavigateToRecipe: (Long) -> Unit = {},
    onNavigateToGroceryList: () -> Unit = {},
    viewModel: MealPlanViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = Spacing.M),
        verticalArrangement = Arrangement.spacedBy(Spacing.M)
    ) {
        // ═══════════════════════════════════════════════════════
        // HEADER
        // ═══════════════════════════════════════════════════════
        item {
            Column(modifier = Modifier.padding(horizontal = Spacing.L)) {
                Text(
                    text = "ERNÄHRUNGSPLAN",
                    style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 4.sp),
                    color = accent
                )
                Text(
                    text = "Woche ${state.weekNumber}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ═══════════════════════════════════════════════════════
        // DAY SELECTOR
        // ═══════════════════════════════════════════════════════
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = Spacing.L),
                horizontalArrangement = Arrangement.spacedBy(Spacing.S)
            ) {
                items(state.weekDays) { day ->
                    val isSelected = day.date == state.selectedDate
                    val isToday = day.isToday

                    Surface(
                        onClick = { viewModel.selectDate(day.date) },
                        shape = RoundedCornerShape(Radius.L),
                        color = when {
                            isSelected -> accent
                            isToday -> accent.copy(alpha = Alpha.Subtle)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.width(56.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = Spacing.M, horizontal = Spacing.S)
                        ) {
                            Text(
                                text = day.dayShort,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = day.dayNumber,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onBackground
                            )
                            if (day.isCompleted) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.Black else NutritionColors.SuccessGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // DAILY SUMMARY BAR
        // ═══════════════════════════════════════════════════════
        item {
            PremiumCard(modifier = Modifier.padding(horizontal = Spacing.L)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    DailyMacroChip("${state.dayTotalCalories} kcal", NutritionColors.Calories)
                    DailyMacroChip("P ${state.dayTotalProtein.toInt()}g", NutritionColors.Protein)
                    DailyMacroChip("K ${state.dayTotalCarbs.toInt()}g", NutritionColors.Carbs)
                    DailyMacroChip("F ${state.dayTotalFat.toInt()}g", NutritionColors.Fat)
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // MEALS FOR SELECTED DAY
        // ═══════════════════════════════════════════════════════
        item {
            SectionHeader(
                title = "Mahlzeiten",
                modifier = Modifier.padding(horizontal = Spacing.L)
            )
        }

        items(state.dayMeals) { meal ->
            Column(modifier = Modifier.padding(horizontal = Spacing.L)) {
                MealPlanCard(
                    mealType = meal.mealTypeName,
                    recipeName = meal.recipeName,
                    time = meal.scheduledTime,
                    calories = meal.calories,
                    protein = meal.protein,
                    carbs = meal.carbs,
                    fat = meal.fat,
                    prepTime = meal.prepTimeMin,
                    mealColor = meal.color,
                    onRecipeClick = {
                        if (meal.recipeId != null) {
                            onNavigateToRecipe(meal.recipeId)
                        } else {
                            // Empty meal slot — generate week plan
                            viewModel.generateCurrentWeekPlan()
                        }
                    }
                )
            }
        }

        // ═══════════════════════════════════════════════════════
        // ACTION BUTTONS
        // ═══════════════════════════════════════════════════════
        item {
            Column(
                modifier = Modifier.padding(horizontal = Spacing.L),
                verticalArrangement = Arrangement.spacedBy(Spacing.S)
            ) {
                // Grocery list button
                Button(
                    onClick = onNavigateToGroceryList,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radius.L),
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    Icon(Icons.Default.ShoppingCart, null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(Spacing.S))
                    Text(
                        "EINKAUFSLISTE",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                // Meal prep button
                OutlinedButton(
                    onClick = { viewModel.toggleMealPrepMode() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radius.L),
                    border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = Alpha.Border))
                ) {
                    Icon(Icons.Default.Kitchen, null, tint = accent)
                    Spacer(modifier = Modifier.width(Spacing.S))
                    Text("MEAL PREP MODUS", color = accent, letterSpacing = 1.sp)
                }
            }
        }

        // Bottom spacing
        item { Spacer(modifier = Modifier.height(Spacing.Nav)) }
    }
}

@Composable
private fun MealPlanCard(
    mealType: String,
    recipeName: String,
    time: String,
    calories: Int,
    protein: Float,
    carbs: Float,
    fat: Float,
    prepTime: Int,
    mealColor: Color,
    onRecipeClick: () -> Unit
) {
    PremiumCard(glowColor = mealColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mealType.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
                    color = mealColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = recipeName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(Spacing.S))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                    MacroChip("${calories}kcal", NutritionColors.Calories)
                    MacroChip("P${protein.toInt()}g", NutritionColors.Protein)
                    MacroChip("K${carbs.toInt()}g", NutritionColors.Carbs)
                    MacroChip("F${fat.toInt()}g", NutritionColors.Fat)
                }
                Spacer(modifier = Modifier.height(Spacing.XS))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("$time · ${prepTime} Min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            IconButton(onClick = onRecipeClick) {
                Icon(Icons.Default.ArrowForward, null, tint = mealColor)
            }
        }
    }
}

@Composable
private fun DailyMacroChip(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        fontWeight = FontWeight.Bold
    )
}
