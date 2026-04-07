package com.vanguard.nutrition.util

import com.vanguard.nutrition.data.database.MealPlanDao
import com.vanguard.nutrition.data.database.RecipeDao
import com.vanguard.nutrition.data.database.UserProfileDao
import com.vanguard.nutrition.data.database.NutrientTargetDao
import com.vanguard.nutrition.data.model.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Auto-generates weekly meal plans based on:
 * - User profile (goal, allergies, exclusions, diet restrictions)
 * - Nutrient targets (calories, macros)
 * - Available recipes
 * - Protein timing science (4 meals, even distribution)
 * - Training day vs rest day adjustments
 */
@Singleton
class MealPlanGenerator @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val nutrientTargetDao: NutrientTargetDao,
    private val recipeDao: RecipeDao,
    private val mealPlanDao: MealPlanDao
) {
    suspend fun generateWeekPlan(startDate: LocalDate = getNextMonday()): Boolean {
        val profile = userProfileDao.getProfileOnce() ?: return false
        val targets = nutrientTargetDao.getTargetsOnce() ?: return false

        val excludedFoods = profile.excludedFoods.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val allergies = profile.allergies.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }

        // Load all recipes
        val allRecipes = loadRecipesByType()

        // Generate for each day
        for (dayOffset in 0..6) {
            val date = startDate.plusDays(dayOffset.toLong())
            val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
            val isTrainingDay = !isWeekend // Simplified: weekdays = training

            // Calculate daily targets based on training
            val dayCalories = if (isTrainingDay) targets.calories * 1.05f else targets.calories * 0.95f
            val dayProtein = targets.proteinG
            val dayCarbs = if (isTrainingDay) targets.carbsG * 1.15f else targets.carbsG * 0.85f
            val dayFat = targets.fatG

            // Distribute across meals
            val mealDistribution = getMealDistribution(profile.mealsPerDay, isTrainingDay, profile)
            val dayMealPlans = mutableListOf<MealPlan>()

            for (dist in mealDistribution) {
                val recipe = pickRecipe(
                    recipes = allRecipes[dist.mealType] ?: emptyList(),
                    excludedFoods = excludedFoods,
                    allergies = allergies,
                    dietRestriction = profile.dietaryRestriction,
                    usedRecipeIds = dayMealPlans.mapNotNull { it.recipeId }.toSet()
                )

                dayMealPlans.add(
                    MealPlan(
                        date = dateStr,
                        mealType = dist.mealType,
                        recipeId = recipe?.id,
                        customName = recipe?.name ?: getMealTypeName(dist.mealType),
                        scheduledTime = dist.time,
                        targetCalories = dayCalories * dist.caloriePercent,
                        targetProtein = dayProtein * dist.proteinPercent,
                        targetCarbs = dayCarbs * dist.carbPercent,
                        targetFat = dayFat * dist.fatPercent
                    )
                )
            }

            // Clear existing and insert new
            mealPlanDao.deleteForDate(dateStr)
            mealPlanDao.insertAll(dayMealPlans)
        }

        return true
    }

    private data class MealDistribution(
        val mealType: MealType,
        val time: String,
        val caloriePercent: Float,
        val proteinPercent: Float,
        val carbPercent: Float,
        val fatPercent: Float
    )

    /**
     * Evidence-based distribution:
     * - Even protein across meals (+12% MPS)
     * - More carbs morning + post-workout
     * - More fat in rest-day meals
     * - Pre-sleep meal: casein-rich protein
     */
    private fun getMealDistribution(
        mealsPerDay: Int,
        isTrainingDay: Boolean,
        profile: UserProfile
    ): List<MealDistribution> {
        val wakeHour = profile.wakeUpTime.split(":")[0].toIntOrNull() ?: 6
        val sleepHour = profile.sleepTime.split(":")[0].toIntOrNull() ?: 22
        val workoutHour = profile.workoutTime.split(":")[0].toIntOrNull() ?: 17

        return when (mealsPerDay) {
            3 -> listOf(
                MealDistribution(MealType.BREAKFAST, String.format("%02d:00", wakeHour + 1), 0.30f, 0.30f, 0.35f, 0.25f),
                MealDistribution(MealType.LUNCH, String.format("%02d:00", wakeHour + 5), 0.40f, 0.35f, 0.35f, 0.40f),
                MealDistribution(MealType.DINNER, String.format("%02d:00", sleepHour - 2), 0.30f, 0.35f, 0.30f, 0.35f)
            )
            4 -> listOf(
                MealDistribution(MealType.BREAKFAST, String.format("%02d:00", wakeHour + 1), 0.25f, 0.25f, 0.30f, 0.25f),
                MealDistribution(MealType.LUNCH, String.format("%02d:00", wakeHour + 5), 0.30f, 0.25f, 0.30f, 0.30f),
                MealDistribution(
                    if (isTrainingDay) MealType.POST_WORKOUT else MealType.SNACK,
                    String.format("%02d:00", if (isTrainingDay) workoutHour + 1 else wakeHour + 9),
                    0.20f, 0.25f, if (isTrainingDay) 0.25f else 0.15f, 0.15f
                ),
                MealDistribution(MealType.DINNER, String.format("%02d:00", sleepHour - 2), 0.25f, 0.25f, 0.15f, 0.30f)
            )
            5 -> listOf(
                MealDistribution(MealType.BREAKFAST, String.format("%02d:00", wakeHour + 1), 0.22f, 0.20f, 0.25f, 0.20f),
                MealDistribution(MealType.SNACK, String.format("%02d:00", wakeHour + 3), 0.12f, 0.15f, 0.10f, 0.15f),
                MealDistribution(MealType.LUNCH, String.format("%02d:00", wakeHour + 6), 0.28f, 0.25f, 0.30f, 0.25f),
                MealDistribution(
                    if (isTrainingDay) MealType.POST_WORKOUT else MealType.SNACK,
                    String.format("%02d:00", if (isTrainingDay) workoutHour + 1 else wakeHour + 10),
                    0.15f, 0.20f, 0.20f, 0.10f
                ),
                MealDistribution(MealType.DINNER, String.format("%02d:00", sleepHour - 2), 0.23f, 0.20f, 0.15f, 0.30f)
            )
            else -> getMealDistribution(4, isTrainingDay, profile) // Default to 4
        }
    }

    private suspend fun loadRecipesByType(): Map<MealType, List<Recipe>> {
        val map = mutableMapOf<MealType, List<Recipe>>()
        MealType.entries.forEach { type ->
            map[type] = recipeDao.getByMealType(type)
        }
        // Snack recipes can also be used for pre/post workout
        map[MealType.PRE_WORKOUT] = (map[MealType.PRE_WORKOUT] ?: emptyList()) + (map[MealType.SNACK] ?: emptyList())
        map[MealType.POST_WORKOUT] = (map[MealType.POST_WORKOUT] ?: emptyList()) + (map[MealType.SNACK] ?: emptyList())
        return map
    }

    private fun pickRecipe(
        recipes: List<Recipe>,
        excludedFoods: List<String>,
        allergies: List<String>,
        dietRestriction: DietaryRestriction,
        usedRecipeIds: Set<Long>
    ): Recipe? {
        return recipes
            .filter { recipe ->
                // Don't reuse same recipe on same day
                recipe.id !in usedRecipeIds
            }
            .filter { recipe ->
                // Filter by excluded foods (check name and tags)
                val nameLower = recipe.name.lowercase()
                val tagsLower = recipe.tags.lowercase()
                excludedFoods.none { exc -> nameLower.contains(exc) || tagsLower.contains(exc) }
            }
            .filter { recipe ->
                // Filter by allergies
                val tagsLower = recipe.tags.lowercase()
                allergies.none { allergy -> tagsLower.contains(allergy) }
            }
            .filter { recipe ->
                // Filter by diet restriction
                when (dietRestriction) {
                    DietaryRestriction.VEGETARIAN -> recipe.tags.contains("Vegetarisch") || !recipe.tags.contains("Fleisch")
                    DietaryRestriction.VEGAN -> recipe.tags.contains("Vegan")
                    DietaryRestriction.PESCATARIAN -> !recipe.tags.contains("Fleisch") || recipe.tags.contains("Fisch")
                    else -> true
                }
            }
            .shuffled()
            .firstOrNull()
    }

    private fun getNextMonday(): LocalDate {
        return LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
    }

    private fun getMealTypeName(type: MealType): String = when (type) {
        MealType.BREAKFAST -> "Frühstück"
        MealType.LUNCH -> "Mittagessen"
        MealType.DINNER -> "Abendessen"
        MealType.SNACK -> "Snack"
        MealType.PRE_WORKOUT -> "Pre-Workout Snack"
        MealType.POST_WORKOUT -> "Post-Workout Mahlzeit"
        MealType.CHEAT -> "Cheat Meal"
    }
}
