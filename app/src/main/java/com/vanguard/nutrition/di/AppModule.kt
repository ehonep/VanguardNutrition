package com.vanguard.nutrition.di

import android.content.Context
import androidx.room.Room
import com.vanguard.nutrition.data.database.*
import com.vanguard.nutrition.data.preferences.UserPreferences
import com.vanguard.nutrition.data.preferences.dataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): NutritionDatabase {
        return Room.databaseBuilder(
            context,
            NutritionDatabase::class.java,
            "vanguard_nutrition.db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideUserPreferences(
        @ApplicationContext context: Context
    ): UserPreferences {
        return UserPreferences(context.dataStore)
    }

    // ═══════════════════════════════════════════════════════════
    // DAOs
    // ═══════════════════════════════════════════════════════════

    @Provides fun provideUserProfileDao(db: NutritionDatabase) = db.userProfileDao()
    @Provides fun provideFoodDao(db: NutritionDatabase) = db.foodDao()
    @Provides fun provideRecipeDao(db: NutritionDatabase) = db.recipeDao()
    @Provides fun provideRecipeIngredientDao(db: NutritionDatabase) = db.recipeIngredientDao()
    @Provides fun provideMealPlanDao(db: NutritionDatabase) = db.mealPlanDao()
    @Provides fun provideFoodLogDao(db: NutritionDatabase) = db.foodLogDao()
    @Provides fun provideWeightLogDao(db: NutritionDatabase) = db.weightLogDao()
    @Provides fun provideWaterLogDao(db: NutritionDatabase) = db.waterLogDao()
    @Provides fun provideDailySummaryDao(db: NutritionDatabase) = db.dailySummaryDao()
    @Provides fun provideGroceryItemDao(db: NutritionDatabase) = db.groceryItemDao()
    @Provides fun provideFridgeItemDao(db: NutritionDatabase) = db.fridgeItemDao()
    @Provides fun provideAchievementDao(db: NutritionDatabase) = db.achievementDao()
    @Provides fun provideNutrientTargetDao(db: NutritionDatabase) = db.nutrientTargetDao()
}
