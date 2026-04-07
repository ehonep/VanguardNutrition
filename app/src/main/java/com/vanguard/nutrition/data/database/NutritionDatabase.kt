package com.vanguard.nutrition.data.database

import androidx.room.*
import com.vanguard.nutrition.data.model.*
import kotlinx.coroutines.flow.Flow

// ═══════════════════════════════════════════════════════════════
// TYPE CONVERTERS
// ═══════════════════════════════════════════════════════════════

class Converters {
    @TypeConverter fun fromGender(value: Gender): String = value.name
    @TypeConverter fun toGender(value: String): Gender = Gender.valueOf(value)

    @TypeConverter fun fromActivityLevel(value: ActivityLevel): String = value.name
    @TypeConverter fun toActivityLevel(value: String): ActivityLevel = ActivityLevel.valueOf(value)

    @TypeConverter fun fromGoal(value: Goal): String = value.name
    @TypeConverter fun toGoal(value: String): Goal = Goal.valueOf(value)

    @TypeConverter fun fromExperience(value: ExperienceLevel): String = value.name
    @TypeConverter fun toExperience(value: String): ExperienceLevel = ExperienceLevel.valueOf(value)

    @TypeConverter fun fromMealType(value: MealType): String = value.name
    @TypeConverter fun toMealType(value: String): MealType = MealType.valueOf(value)

    @TypeConverter fun fromTrainingPhase(value: TrainingPhase): String = value.name
    @TypeConverter fun toTrainingPhase(value: String): TrainingPhase = TrainingPhase.valueOf(value)

    @TypeConverter fun fromDietaryRestriction(value: DietaryRestriction): String = value.name
    @TypeConverter fun toDietaryRestriction(value: String): DietaryRestriction = DietaryRestriction.valueOf(value)
}

// ═══════════════════════════════════════════════════════════════
// DAOs
// ═══════════════════════════════════════════════════════════════

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfile?

    @Upsert
    suspend fun upsert(profile: UserProfile)
}

@Dao
interface FoodDao {
    @Query("SELECT * FROM foods WHERE name LIKE '%' || :query || '%' OR nameEn LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%' ORDER BY name ASC LIMIT :limit")
    suspend fun search(query: String, limit: Int = 50): List<Food>

    @Query("SELECT * FROM foods WHERE barcode = :barcode LIMIT 1")
    suspend fun findByBarcode(barcode: String): Food?

    @Query("SELECT * FROM foods WHERE category = :category ORDER BY name ASC")
    suspend fun getByCategory(category: String): List<Food>

    @Query("SELECT DISTINCT category FROM foods ORDER BY category ASC")
    suspend fun getAllCategories(): List<String>

    @Query("SELECT * FROM foods WHERE id = :id")
    suspend fun getById(id: Long): Food?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(food: Food): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(foods: List<Food>)

    @Query("SELECT COUNT(*) FROM foods")
    suspend fun getCount(): Int
}

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    fun getAll(): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE mealType = :mealType ORDER BY name ASC")
    suspend fun getByMealType(mealType: MealType): List<Recipe>

    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getById(id: Long): Recipe?

    @Query("SELECT * FROM recipes WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavorites(): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE tags LIKE '%' || :tag || '%'")
    suspend fun getByTag(tag: String): List<Recipe>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: Recipe): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(recipes: List<Recipe>)

    @Update
    suspend fun update(recipe: Recipe)

    @Delete
    suspend fun delete(recipe: Recipe)

    @Query("SELECT * FROM recipes ORDER BY name ASC")
    suspend fun getAllOnce(): List<Recipe>

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun getCount(): Int
}

@Dao
interface RecipeIngredientDao {
    @Query("SELECT * FROM recipe_ingredients WHERE recipeId = :recipeId")
    suspend fun getForRecipe(recipeId: Long): List<RecipeIngredient>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ingredients: List<RecipeIngredient>)

    @Query("DELETE FROM recipe_ingredients WHERE recipeId = :recipeId")
    suspend fun deleteForRecipe(recipeId: Long)
}

@Dao
interface MealPlanDao {
    @Query("SELECT * FROM meal_plans WHERE date = :date ORDER BY scheduledTime ASC")
    fun getForDate(date: String): Flow<List<MealPlan>>

    @Query("SELECT * FROM meal_plans WHERE date BETWEEN :startDate AND :endDate ORDER BY date, scheduledTime ASC")
    fun getForWeek(startDate: String, endDate: String): Flow<List<MealPlan>>

    @Query("SELECT * FROM meal_plans WHERE date BETWEEN :startDate AND :endDate ORDER BY date, scheduledTime ASC")
    suspend fun getForWeekOnce(startDate: String, endDate: String): List<MealPlan>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mealPlan: MealPlan): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mealPlans: List<MealPlan>)

    @Update
    suspend fun update(mealPlan: MealPlan)

    @Query("DELETE FROM meal_plans WHERE date = :date")
    suspend fun deleteForDate(date: String)

    @Delete
    suspend fun delete(mealPlan: MealPlan)
}

@Dao
interface FoodLogDao {
    @Query("SELECT * FROM food_logs WHERE date = :date ORDER BY loggedAt ASC")
    fun getForDate(date: String): Flow<List<FoodLog>>

    @Query("SELECT * FROM food_logs WHERE date BETWEEN :start AND :end ORDER BY date, loggedAt ASC")
    fun getForRange(start: String, end: String): Flow<List<FoodLog>>

    @Query("SELECT SUM(calories) FROM food_logs WHERE date = :date")
    fun getTotalCalories(date: String): Flow<Float?>

    @Query("SELECT SUM(protein) FROM food_logs WHERE date = :date")
    fun getTotalProtein(date: String): Flow<Float?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: FoodLog): Long

    @Update
    suspend fun update(log: FoodLog)

    @Delete
    suspend fun delete(log: FoodLog)
}

@Dao
interface WeightLogDao {
    @Query("SELECT * FROM weight_logs ORDER BY date DESC LIMIT :limit")
    fun getRecent(limit: Int = 30): Flow<List<WeightLog>>

    @Query("SELECT * FROM weight_logs WHERE date = :date LIMIT 1")
    suspend fun getForDate(date: String): WeightLog?

    @Query("SELECT * FROM weight_logs ORDER BY date DESC LIMIT 1")
    suspend fun getLatest(): WeightLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: WeightLog): Long

    @Delete
    suspend fun delete(log: WeightLog)
}

@Dao
interface WaterLogDao {
    @Query("SELECT SUM(amountMl) FROM water_logs WHERE date = :date")
    fun getTotalForDate(date: String): Flow<Int?>

    @Query("SELECT * FROM water_logs WHERE date = :date ORDER BY loggedAt ASC")
    fun getForDate(date: String): Flow<List<WaterLog>>

    @Insert
    suspend fun insert(log: WaterLog): Long
}

@Dao
interface DailySummaryDao {
    @Query("SELECT * FROM daily_summaries WHERE date = :date")
    fun getForDate(date: String): Flow<DailySummary?>

    @Query("SELECT * FROM daily_summaries WHERE date BETWEEN :start AND :end ORDER BY date ASC")
    fun getForRange(start: String, end: String): Flow<List<DailySummary>>

    @Query("SELECT streakDay FROM daily_summaries ORDER BY date DESC LIMIT 1")
    suspend fun getCurrentStreak(): Int?

    @Query("SELECT MAX(streakDay) FROM daily_summaries")
    suspend fun getLongestStreak(): Int?

    @Upsert
    suspend fun upsert(summary: DailySummary)
}

@Dao
interface GroceryItemDao {
    @Query("SELECT * FROM grocery_items WHERE weekStartDate = :weekStart ORDER BY category, name ASC")
    fun getForWeek(weekStart: String): Flow<List<GroceryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<GroceryItem>)

    @Update
    suspend fun update(item: GroceryItem)

    @Query("DELETE FROM grocery_items WHERE weekStartDate = :weekStart")
    suspend fun deleteForWeek(weekStart: String)
}

@Dao
interface FridgeItemDao {
    @Query("SELECT * FROM fridge_items ORDER BY category, name ASC")
    fun getAll(): Flow<List<FridgeItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FridgeItem)

    @Delete
    suspend fun delete(item: FridgeItem)

    @Query("DELETE FROM fridge_items")
    suspend fun deleteAll()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, type ASC")
    fun getAll(): Flow<List<Achievement>>

    @Upsert
    suspend fun upsert(achievement: Achievement)

    @Upsert
    suspend fun upsertAll(achievements: List<Achievement>)
}

@Dao
interface NutrientTargetDao {
    @Query("SELECT * FROM nutrient_targets WHERE id = 1")
    fun getTargets(): Flow<NutrientTarget?>

    @Query("SELECT * FROM nutrient_targets WHERE id = 1")
    suspend fun getTargetsOnce(): NutrientTarget?

    @Upsert
    suspend fun upsert(targets: NutrientTarget)
}

// ═══════════════════════════════════════════════════════════════
// DATABASE
// ═══════════════════════════════════════════════════════════════

@Database(
    entities = [
        UserProfile::class,
        Food::class,
        Recipe::class,
        RecipeIngredient::class,
        MealPlan::class,
        FoodLog::class,
        WeightLog::class,
        WaterLog::class,
        DailySummary::class,
        GroceryItem::class,
        FridgeItem::class,
        Achievement::class,
        NutrientTarget::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class NutritionDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun foodDao(): FoodDao
    abstract fun recipeDao(): RecipeDao
    abstract fun recipeIngredientDao(): RecipeIngredientDao
    abstract fun mealPlanDao(): MealPlanDao
    abstract fun foodLogDao(): FoodLogDao
    abstract fun weightLogDao(): WeightLogDao
    abstract fun waterLogDao(): WaterLogDao
    abstract fun dailySummaryDao(): DailySummaryDao
    abstract fun groceryItemDao(): GroceryItemDao
    abstract fun fridgeItemDao(): FridgeItemDao
    abstract fun achievementDao(): AchievementDao
    abstract fun nutrientTargetDao(): NutrientTargetDao
}
