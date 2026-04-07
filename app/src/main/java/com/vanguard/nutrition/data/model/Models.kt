package com.vanguard.nutrition.data.model

import androidx.room.*

// ═══════════════════════════════════════════════════════════════
// ENUMS
// ═══════════════════════════════════════════════════════════════

enum class Gender { MALE, FEMALE, OTHER }

enum class ActivityLevel {
    SEDENTARY,       // Sitzend (Büro)
    LIGHTLY_ACTIVE,  // Leicht aktiv (1-2x/Woche)
    MODERATELY_ACTIVE, // Moderat (3-5x/Woche)
    VERY_ACTIVE,     // Sehr aktiv (6-7x/Woche)
    EXTRA_ACTIVE     // Extrem aktiv (2x/Tag, physischer Job)
}

enum class Goal {
    LOSE_FAT,        // Fettabbau
    BUILD_MUSCLE,    // Muskelaufbau
    MAINTAIN,        // Gewicht halten
    RECOMP,          // Rekomposition (gleichzeitig)
    LEAN_BULK        // Sauberer Aufbau
}

enum class ExperienceLevel { BEGINNER, INTERMEDIATE, ADVANCED }

enum class MealType {
    BREAKFAST,  // Frühstück
    LUNCH,      // Mittagessen
    DINNER,     // Abendessen
    SNACK,      // Snack
    PRE_WORKOUT,  // Pre-Workout
    POST_WORKOUT, // Post-Workout
    CHEAT        // Cheat Meal
}

enum class TrainingPhase {
    BULK,       // Aufbauphase
    CUT,        // Definitionsphase
    MAINTENANCE, // Erhaltung
    DELOAD      // Deload-Woche
}

enum class DietaryRestriction {
    NONE, VEGETARIAN, VEGAN, PESCATARIAN, KETO, PALEO,
    GLUTEN_FREE, LACTOSE_FREE, HALAL, KOSHER
}

// ═══════════════════════════════════════════════════════════════
// USER PROFILE
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val age: Int = 25,
    val gender: Gender = Gender.MALE,
    val heightCm: Float = 175f,
    val weightKg: Float = 80f,
    val bodyFatPercent: Float? = null,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATELY_ACTIVE,
    val goal: Goal = Goal.BUILD_MUSCLE,
    val experienceLevel: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
    val trainingPhase: TrainingPhase = TrainingPhase.BULK,
    val dietaryRestriction: DietaryRestriction = DietaryRestriction.NONE,
    val allergies: String = "",           // Comma-separated: "Nüsse,Soja,Gluten"
    val excludedFoods: String = "",       // Comma-separated: "Fisch,Leber,Brokkoli"
    val preferredCuisines: String = "",   // "Italienisch,Asiatisch,Deutsch"
    val mealsPerDay: Int = 4,
    val targetProteinPerKg: Float = 2.0f, // g/kg
    val targetCalories: Int = 0,           // 0 = auto-calculate
    val wakeUpTime: String = "06:00",
    val sleepTime: String = "22:00",
    val workoutTime: String = "17:00",
    val intermittentFasting: Boolean = false,
    val fastingWindowStart: String = "20:00",
    val fastingWindowEnd: String = "12:00",
    val onboardingCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// ═══════════════════════════════════════════════════════════════
// FOOD ITEM (Database of foods)
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "foods")
data class Food(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val nameEn: String = "",
    val brand: String = "",
    val barcode: String = "",
    val category: String = "",           // "Fleisch", "Gemüse", "Milchprodukte", etc.
    val servingSizeG: Float = 100f,
    val servingUnit: String = "g",

    // Macros per 100g
    val caloriesPer100g: Float = 0f,
    val proteinPer100g: Float = 0f,
    val carbsPer100g: Float = 0f,
    val fiberPer100g: Float = 0f,
    val sugarPer100g: Float = 0f,
    val fatPer100g: Float = 0f,
    val saturatedFatPer100g: Float = 0f,

    // Micros per 100g (key ones)
    val vitaminAMcg: Float = 0f,
    val vitaminB1Mg: Float = 0f,
    val vitaminB2Mg: Float = 0f,
    val vitaminB6Mg: Float = 0f,
    val vitaminB12Mcg: Float = 0f,
    val vitaminCMg: Float = 0f,
    val vitaminDMcg: Float = 0f,
    val vitaminEMg: Float = 0f,
    val vitaminKMcg: Float = 0f,
    val folateMcg: Float = 0f,
    val calciumMg: Float = 0f,
    val ironMg: Float = 0f,
    val magnesiumMg: Float = 0f,
    val zincMg: Float = 0f,
    val potassiumMg: Float = 0f,
    val sodiumMg: Float = 0f,
    val omega3Mg: Float = 0f,
    val omega6Mg: Float = 0f,

    val isSwissDb: Boolean = false,      // From Swiss Food DB
    val isVerified: Boolean = false,
    val source: String = "user"          // "swiss_db", "openfoodfacts", "user", "ai_scan"
)

// ═══════════════════════════════════════════════════════════════
// RECIPE
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val category: String = "",           // "Frühstück", "Mittagessen", etc.
    val mealType: MealType = MealType.LUNCH,
    val prepTimeMin: Int = 0,
    val cookTimeMin: Int = 0,
    val servings: Int = 1,
    val instructions: String = "",       // JSON array of steps
    val tags: String = "",               // "High-Protein,Quick,Meal-Prep"
    val imageUrl: String = "",
    val totalCalories: Float = 0f,
    val totalProtein: Float = 0f,
    val totalCarbs: Float = 0f,
    val totalFat: Float = 0f,
    val ingredients: String = "",          // Comma-separated: "Haferflocken,Milch,Whey,Beeren"
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val source: String = "app"
)

@Entity(
    tableName = "recipe_ingredients",
    foreignKeys = [
        ForeignKey(entity = Recipe::class, parentColumns = ["id"], childColumns = ["recipeId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Food::class, parentColumns = ["id"], childColumns = ["foodId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class RecipeIngredient(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: Long,
    val foodId: Long,
    val amountG: Float,
    val displayUnit: String = "g",       // "g", "ml", "Stück", "EL", "TL"
    val displayAmount: Float = 0f
)

// ═══════════════════════════════════════════════════════════════
// MEAL PLAN
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "meal_plans")
data class MealPlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,                    // "2026-04-02"
    val mealType: MealType,
    val recipeId: Long? = null,
    val customName: String = "",
    val scheduledTime: String = "",      // "07:00"
    val targetCalories: Float = 0f,
    val targetProtein: Float = 0f,
    val targetCarbs: Float = 0f,
    val targetFat: Float = 0f,
    val isCompleted: Boolean = false,
    val notes: String = ""
)

// ═══════════════════════════════════════════════════════════════
// DAILY LOG (what user actually ate)
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "food_logs")
data class FoodLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,                    // "2026-04-02"
    val mealType: MealType,
    val foodId: Long? = null,
    val recipeId: Long? = null,
    val customName: String = "",
    val amountG: Float = 0f,
    val calories: Float = 0f,
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fat: Float = 0f,
    val fiber: Float = 0f,
    val loggedAt: Long = System.currentTimeMillis(),
    val source: String = "manual"        // "manual", "barcode", "photo_ai", "recipe"
)

// ═══════════════════════════════════════════════════════════════
// WEIGHT / BODY LOG
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "weight_logs")
data class WeightLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val weightKg: Float,
    val bodyFatPercent: Float? = null,
    val muscleMassKg: Float? = null,
    val waterPercent: Float? = null,
    val source: String = "manual"        // "manual", "health_connect", "apple_health"
)

// ═══════════════════════════════════════════════════════════════
// WATER LOG
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "water_logs")
data class WaterLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val amountMl: Int,
    val loggedAt: Long = System.currentTimeMillis()
)

// ═══════════════════════════════════════════════════════════════
// DAILY SUMMARY (cached daily totals)
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "daily_summaries")
data class DailySummary(
    @PrimaryKey val date: String,
    val totalCalories: Float = 0f,
    val targetCalories: Float = 0f,
    val totalProtein: Float = 0f,
    val targetProtein: Float = 0f,
    val totalCarbs: Float = 0f,
    val targetCarbs: Float = 0f,
    val totalFat: Float = 0f,
    val targetFat: Float = 0f,
    val totalFiber: Float = 0f,
    val totalWaterMl: Int = 0,
    val targetWaterMl: Int = 0,
    val caloriesBurned: Int = 0,
    val streakDay: Int = 0,
    val score: Int = 0,                  // 0-100 adherence score
    val isTrainingDay: Boolean = false,
    val trainingPhase: TrainingPhase = TrainingPhase.MAINTENANCE
)

// ═══════════════════════════════════════════════════════════════
// NUTRIENT TARGETS (daily targets based on profile + phase)
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "nutrient_targets")
data class NutrientTarget(
    @PrimaryKey val id: Int = 1,
    val calories: Float = 2500f,
    val proteinG: Float = 160f,
    val carbsG: Float = 300f,
    val fatG: Float = 80f,
    val fiberG: Float = 30f,
    val waterMl: Int = 3000,

    // Micro targets
    val vitaminAMcg: Float = 900f,
    val vitaminCMg: Float = 90f,
    val vitaminDMcg: Float = 20f,
    val vitaminEMg: Float = 15f,
    val calciumMg: Float = 1000f,
    val ironMg: Float = 8f,
    val magnesiumMg: Float = 400f,
    val zincMg: Float = 11f,
    val omega3Mg: Float = 1600f,
    val potassiumMg: Float = 3400f,

    // Protein timing targets (per meal)
    val proteinPerMealG: Float = 40f,
    val preSleepProteinG: Float = 35f,

    // Carb timing
    val postWorkoutCarbsG: Float = 80f,

    val lastCalculated: Long = System.currentTimeMillis()
)

// ═══════════════════════════════════════════════════════════════
// GROCERY LIST
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "grocery_items")
data class GroceryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Float = 0f,
    val unit: String = "g",
    val category: String = "",           // "Gemüse", "Fleisch", "Milch", etc.
    val isChecked: Boolean = false,
    val weekStartDate: String = "",
    val addedAt: Long = System.currentTimeMillis()
)

// ═══════════════════════════════════════════════════════════════
// FRIDGE (Kühlschrank-Modus)
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "fridge_items")
data class FridgeItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "",
    val addedAt: Long = System.currentTimeMillis()
)

// ═══════════════════════════════════════════════════════════════
// ACHIEVEMENTS / MILESTONES
// ═══════════════════════════════════════════════════════════════

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey val type: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val progress: Float = 0f             // 0.0 - 1.0
)

// ═══════════════════════════════════════════════════════════════
// KNOWLEDGE MODULE
// ═══════════════════════════════════════════════════════════════

data class KnowledgeCategory(
    val id: String,
    val name: String,
    val icon: String,
    val topics: List<KnowledgeTopic>
)

data class KnowledgeTopic(
    val id: String,
    val title: String,
    val summary: String,
    val content: String,                 // Full article content (Markdown)
    val studyRefs: List<String> = emptyList(),
    val difficulty: String = "beginner", // "beginner", "intermediate", "advanced"
    val isCompleted: Boolean = false
)

// ═══════════════════════════════════════════════════════════════
// CROSS-APP SYNC (Synergy with Prime + Hypertrophy)
// ═══════════════════════════════════════════════════════════════

data class NutrientDeficiencyAlert(
    val nutrient: String,
    val currentIntake: Float,
    val targetIntake: Float,
    val deficitPercent: Float,
    val suggestedSupplement: String,
    val suggestedDosage: String,
    val syncToPrimeApp: Boolean = true   // Push to Prime Routine app
)

data class TrainingSyncData(
    val date: String,
    val isTrainingDay: Boolean,
    val trainingPhase: TrainingPhase,
    val calorieAdjustment: Int,          // +300 for training days, etc.
    val carbAdjustment: Float,
    val proteinTiming: List<String>      // Meal times optimized around workout
)
