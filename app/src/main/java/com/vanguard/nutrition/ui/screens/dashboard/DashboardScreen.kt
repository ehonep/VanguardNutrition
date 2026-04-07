package com.vanguard.nutrition.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.data.model.MealType
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

@Composable
fun DashboardScreen(
    onNavigateToSettings: () -> Unit = {},
    onNavigateToFoodSearch: () -> Unit = {},
    onNavigateToBarcode: () -> Unit = {},
    onNavigateToSituationalHelp: () -> Unit = {},
    onNavigateToFridge: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.L, vertical = Spacing.M),
        verticalArrangement = Arrangement.spacedBy(Spacing.M)
    ) {
        // ═══════════════════════════════════════════════════════
        // HEADER
        // ═══════════════════════════════════════════════════════
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = state.greeting,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = formatDate(state.todayDate),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    if (state.currentStreak > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = NutritionColors.StreakFire,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "${state.currentStreak}",
                                style = MaterialTheme.typography.titleMedium,
                                color = NutritionColors.StreakFire
                            )
                        }
                        Spacer(modifier = Modifier.width(Spacing.M))
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Einstellungen",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // CALORIE PROGRESS
        // ═══════════════════════════════════════════════════════
        item {
            CalorieProgressBar(
                consumed = state.consumedCalories,
                target = state.targetCalories,
                burned = state.burnedCalories
            )
        }

        // ═══════════════════════════════════════════════════════
        // MACRO RINGS
        // ═══════════════════════════════════════════════════════
        item {
            PremiumCard {
                Text(
                    text = "MAKRONÄHRSTOFFE",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                    color = accent
                )
                Spacer(modifier = Modifier.height(Spacing.M))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MacroRing(
                        label = "Protein",
                        current = state.consumedProtein,
                        target = state.targetProtein,
                        color = NutritionColors.Protein
                    )
                    MacroRing(
                        label = "Carbs",
                        current = state.consumedCarbs,
                        target = state.targetCarbs,
                        color = NutritionColors.Carbs
                    )
                    MacroRing(
                        label = "Fett",
                        current = state.consumedFat,
                        target = state.targetFat,
                        color = NutritionColors.Fat
                    )
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // QUICK ACTIONS
        // ═══════════════════════════════════════════════════════
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickActionButton(
                    icon = Icons.Default.Search,
                    label = "Suchen",
                    onClick = onNavigateToFoodSearch
                )
                QuickActionButton(
                    icon = Icons.Default.QrCodeScanner,
                    label = "Scannen",
                    onClick = onNavigateToBarcode
                )
                QuickActionButton(
                    icon = Icons.Default.Kitchen,
                    label = "Kühlschrank",
                    color = NutritionColors.SuccessGreen,
                    onClick = onNavigateToFridge
                )
                QuickActionButton(
                    icon = Icons.Default.Restaurant,
                    label = "Hilfe",
                    color = NutritionColors.InfoBlue,
                    onClick = onNavigateToSituationalHelp
                )
            }
        }

        // ═══════════════════════════════════════════════════════
        // TODAY'S MEALS
        // ═══════════════════════════════════════════════════════
        item {
            SectionHeader(title = "Heutige Mahlzeiten")
        }

        if (state.meals.isEmpty()) {
            // Default meal plan suggestion
            item {
                val defaultMeals = listOf(
                    DashboardMeal(MealType.BREAKFAST, "Frühstück", "07:00", 0, 0f, 0f, 0f, false),
                    DashboardMeal(MealType.LUNCH, "Mittagessen", "12:00", 0, 0f, 0f, 0f, false),
                    DashboardMeal(MealType.SNACK, "Snack", "15:30", 0, 0f, 0f, 0f, false),
                    DashboardMeal(MealType.DINNER, "Abendessen", "19:00", 0, 0f, 0f, 0f, false)
                )
                defaultMeals.forEach { meal ->
                    MealCard(
                        mealType = getMealTypeName(meal.mealType),
                        mealName = "Noch nicht geplant",
                        calories = meal.calories,
                        protein = meal.protein,
                        carbs = meal.carbs,
                        fat = meal.fat,
                        time = meal.time,
                        isLogged = meal.isLogged,
                        mealColor = getMealColor(meal.mealType),
                        onClick = { },
                        onLog = { }
                    )
                    Spacer(modifier = Modifier.height(Spacing.S))
                }
            }
        } else {
            items(state.meals, key = { it.mealType }) { meal ->
                MealCard(
                    mealType = getMealTypeName(meal.mealType),
                    mealName = meal.name,
                    calories = meal.calories,
                    protein = meal.protein,
                    carbs = meal.carbs,
                    fat = meal.fat,
                    time = meal.time,
                    isLogged = meal.isLogged,
                    mealColor = getMealColor(meal.mealType),
                    onClick = { },
                    onLog = { viewModel.logMealCompleted(meal.mealType) }
                )
            }
        }

        // ═══════════════════════════════════════════════════════
        // WATER TRACKER
        // ═══════════════════════════════════════════════════════
        item {
            WaterTracker(
                currentMl = state.waterConsumedMl,
                targetMl = state.waterTargetMl,
                onAdd = { viewModel.addWater(it) }
            )
        }

        // ═══════════════════════════════════════════════════════
        // DEFICIENCY ALERTS
        // ═══════════════════════════════════════════════════════
        if (state.deficiencyAlerts.isNotEmpty()) {
            item {
                SectionHeader(title = "Nährstoff-Hinweise", color = NutritionColors.WarningAmber)
            }
            items(state.deficiencyAlerts) { alert ->
                PremiumCard(glowColor = NutritionColors.WarningAmber, hasGlow = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = NutritionColors.WarningAmber,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.M))
                        Column {
                            Text(
                                text = "${alert.nutrient}-Mangel erkannt",
                                style = MaterialTheme.typography.titleSmall,
                                color = NutritionColors.WarningAmber
                            )
                            Text(
                                text = "Empfehlung: ${alert.suggestedSupplement} (${alert.suggestedDosage})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (alert.syncToPrimeApp) {
                                Text(
                                    text = "→ Wird an Prime Routine-App gesynct",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom spacing for nav bar
        item { Spacer(modifier = Modifier.height(Spacing.Nav)) }
    }
}

private fun formatDate(dateStr: String): String {
    return try {
        val date = java.time.LocalDate.parse(dateStr)
        val dow = when (date.dayOfWeek.value) {
            1 -> "Montag"; 2 -> "Dienstag"; 3 -> "Mittwoch"
            4 -> "Donnerstag"; 5 -> "Freitag"; 6 -> "Samstag"; 7 -> "Sonntag"
            else -> ""
        }
        val month = when (date.monthValue) {
            1 -> "Januar"; 2 -> "Februar"; 3 -> "März"; 4 -> "April"
            5 -> "Mai"; 6 -> "Juni"; 7 -> "Juli"; 8 -> "August"
            9 -> "September"; 10 -> "Oktober"; 11 -> "November"; 12 -> "Dezember"
            else -> ""
        }
        "$dow, ${date.dayOfMonth}. $month"
    } catch (e: Exception) { dateStr }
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

private fun getMealColor(type: MealType) = when (type) {
    MealType.BREAKFAST -> NutritionColors.Breakfast
    MealType.LUNCH -> NutritionColors.Lunch
    MealType.DINNER -> NutritionColors.Dinner
    MealType.SNACK -> NutritionColors.Snack
    MealType.CHEAT -> NutritionColors.Cheat
    MealType.PRE_WORKOUT -> NutritionColors.Snack
    MealType.POST_WORKOUT -> NutritionColors.Lunch
}
