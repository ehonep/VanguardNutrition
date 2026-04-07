package com.vanguard.nutrition.util

import com.vanguard.nutrition.data.model.*
import kotlin.math.roundToInt

/**
 * Science-backed Nutrition Engine
 *
 * Sources:
 * - ISSN Position Stand: Nutrient Timing (2017)
 * - Protein Distribution Study (Frontiers in Nutrition, 2024): +12% MPS with even distribution
 * - Pre-sleep Casein: 30-40g for overnight MPS
 * - Post-workout: 20-40g protein within 4-6h window
 * - Carbs: 1.2g/kg/h post-exercise OR 0.9g/kg carbs + 0.3g/kg protein
 * - TDEE: Mifflin-St Jeor + Adaptive adjustment (-10-15% after 8 weeks deficit)
 * - Fat: <10% saturated, Omega-3 with fat-containing meal
 * - Micronutrient RDAs: NIH Office of Dietary Supplements
 */
object NutritionEngine {

    // ═══════════════════════════════════════════════════════════
    // TDEE CALCULATION (Mifflin-St Jeor)
    // ═══════════════════════════════════════════════════════════

    fun calculateBMR(
        weightKg: Float,
        heightCm: Float,
        age: Int,
        gender: Gender
    ): Float {
        return when (gender) {
            Gender.MALE -> (10f * weightKg) + (6.25f * heightCm) - (5f * age) + 5f
            Gender.FEMALE -> (10f * weightKg) + (6.25f * heightCm) - (5f * age) - 161f
            Gender.OTHER -> (10f * weightKg) + (6.25f * heightCm) - (5f * age) - 78f // Average
        }
    }

    fun getActivityMultiplier(level: ActivityLevel): Float = when (level) {
        ActivityLevel.SEDENTARY -> 1.2f
        ActivityLevel.LIGHTLY_ACTIVE -> 1.375f
        ActivityLevel.MODERATELY_ACTIVE -> 1.55f
        ActivityLevel.VERY_ACTIVE -> 1.725f
        ActivityLevel.EXTRA_ACTIVE -> 1.9f
    }

    fun calculateTDEE(
        weightKg: Float,
        heightCm: Float,
        age: Int,
        gender: Gender,
        activityLevel: ActivityLevel
    ): Float {
        val bmr = calculateBMR(weightKg, heightCm, age, gender)
        return bmr * getActivityMultiplier(activityLevel)
    }

    /**
     * Adaptive TDEE: adjusts for metabolic adaptation
     * After 8+ weeks in deficit, metabolism can slow by 10-15%
     */
    fun calculateAdaptiveTDEE(
        baseTDEE: Float,
        weeksInDeficit: Int
    ): Float {
        val adaptationFactor = when {
            weeksInDeficit <= 2 -> 1.0f
            weeksInDeficit <= 4 -> 0.97f
            weeksInDeficit <= 8 -> 0.93f
            weeksInDeficit <= 12 -> 0.88f
            else -> 0.85f
        }
        return baseTDEE * adaptationFactor
    }

    // ═══════════════════════════════════════════════════════════
    // CALORIE TARGETS BY GOAL
    // ═══════════════════════════════════════════════════════════

    fun calculateTargetCalories(
        tdee: Float,
        goal: Goal,
        experienceLevel: ExperienceLevel,
        bodyFatPercent: Float? = null
    ): Int {
        val adjustment = when (goal) {
            Goal.LOSE_FAT -> {
                // Aggressive cut for higher BF%, moderate for lower
                val baseCut = -500f
                if (bodyFatPercent != null && bodyFatPercent > 25f) baseCut * 1.2f
                else baseCut
            }
            Goal.BUILD_MUSCLE -> when (experienceLevel) {
                ExperienceLevel.BEGINNER -> 400f    // Beginners can gain faster
                ExperienceLevel.INTERMEDIATE -> 300f
                ExperienceLevel.ADVANCED -> 200f     // Diminishing returns
            }
            Goal.LEAN_BULK -> when (experienceLevel) {
                ExperienceLevel.BEGINNER -> 300f
                ExperienceLevel.INTERMEDIATE -> 200f
                ExperienceLevel.ADVANCED -> 150f
            }
            Goal.MAINTAIN -> 0f
            Goal.RECOMP -> -100f  // Slight deficit for recomp
        }
        return (tdee + adjustment).roundToInt()
    }

    // ═══════════════════════════════════════════════════════════
    // MACRO CALCULATION
    // ═══════════════════════════════════════════════════════════

    data class MacroTargets(
        val calories: Int,
        val proteinG: Float,
        val carbsG: Float,
        val fatG: Float,
        val fiberG: Float
    )

    /**
     * Evidence-based macro split:
     * - Protein: 1.6-2.2 g/kg (ISSN recommendation)
     * - Fat: 20-35% of calories (minimum 0.5g/kg for hormonal health)
     * - Carbs: remaining calories
     * - Fiber: 14g per 1000 kcal
     */
    fun calculateMacros(
        targetCalories: Int,
        weightKg: Float,
        goal: Goal,
        isTrainingDay: Boolean = true,
        trainingPhase: TrainingPhase = TrainingPhase.MAINTENANCE
    ): MacroTargets {
        // Protein: always high for muscle preservation/growth
        val proteinPerKg = when (goal) {
            Goal.LOSE_FAT -> 2.2f         // Higher during cut to preserve muscle
            Goal.BUILD_MUSCLE -> 2.0f
            Goal.LEAN_BULK -> 2.0f
            Goal.MAINTAIN -> 1.8f
            Goal.RECOMP -> 2.2f
        }
        val proteinG = weightKg * proteinPerKg
        val proteinCal = proteinG * 4f

        // Fat: minimum 0.5g/kg, target 25-30% of calories
        val fatPercentage = when (goal) {
            Goal.LOSE_FAT -> 0.25f
            Goal.BUILD_MUSCLE -> 0.28f
            Goal.LEAN_BULK -> 0.27f
            Goal.MAINTAIN -> 0.30f
            Goal.RECOMP -> 0.25f
        }
        val fatCal = targetCalories * fatPercentage
        val fatG = (fatCal / 9f).coerceAtLeast(weightKg * 0.5f) // Min 0.5g/kg

        // Carbs: remaining calories
        val carbsCal = targetCalories - proteinCal - (fatG * 9f)
        val carbsG = (carbsCal / 4f).coerceAtLeast(50f) // Min 50g for brain function

        // Carb cycling: adjust for training/rest days
        val adjustedCarbs = if (isTrainingDay) {
            carbsG * 1.15f  // +15% carbs on training days
        } else {
            carbsG * 0.85f  // -15% carbs on rest days
        }

        val adjustedFat = if (!isTrainingDay) {
            fatG * 1.1f  // Slightly more fat on rest days
        } else fatG

        // Fiber: 14g per 1000 kcal (IOM recommendation)
        val fiberG = (targetCalories / 1000f * 14f).coerceIn(25f, 50f)

        return MacroTargets(
            calories = targetCalories,
            proteinG = proteinG,
            carbsG = adjustedCarbs,
            fatG = adjustedFat,
            fiberG = fiberG
        )
    }

    // ═══════════════════════════════════════════════════════════
    // PROTEIN TIMING (Science: 4 meals, even distribution)
    // ═══════════════════════════════════════════════════════════

    data class MealTimingPlan(
        val meals: List<TimedMeal>
    )

    data class TimedMeal(
        val mealType: MealType,
        val time: String,
        val proteinG: Float,
        val carbsG: Float,
        val fatG: Float,
        val calories: Int,
        val notes: String = ""
    )

    /**
     * Distribute protein evenly across 4 meals (0.25-0.4g/kg per meal)
     * every 3-4h for +12% MPS vs. skewed distribution
     * + Pre-sleep casein: 30-40g
     */
    fun generateMealTimingPlan(
        macros: MacroTargets,
        weightKg: Float,
        mealsPerDay: Int = 4,
        wakeUp: String = "06:00",
        sleep: String = "22:00",
        workoutTime: String = "17:00",
        isTrainingDay: Boolean = true
    ): MealTimingPlan {
        val proteinPerMeal = macros.proteinG / mealsPerDay
        val carbsPerMeal = macros.carbsG / mealsPerDay
        val fatPerMeal = macros.fatG / mealsPerDay

        val meals = mutableListOf<TimedMeal>()

        // Meal 1: Frühstück
        meals.add(
            TimedMeal(
                mealType = MealType.BREAKFAST,
                time = addHours(wakeUp, 1),
                proteinG = proteinPerMeal,
                carbsG = carbsPerMeal * 1.1f,  // Slightly more carbs AM
                fatG = fatPerMeal,
                calories = calculateMealCalories(proteinPerMeal, carbsPerMeal * 1.1f, fatPerMeal),
                notes = "Protein + Komplexe KH für Tagesenergie"
            )
        )

        // Meal 2: Mittagessen
        meals.add(
            TimedMeal(
                mealType = MealType.LUNCH,
                time = addHours(wakeUp, 5),
                proteinG = proteinPerMeal,
                carbsG = carbsPerMeal,
                fatG = fatPerMeal * 1.1f,
                calories = calculateMealCalories(proteinPerMeal, carbsPerMeal, fatPerMeal * 1.1f),
                notes = "Ausgewogene Mahlzeit, Gemüse-reich"
            )
        )

        if (isTrainingDay) {
            // Meal 3: Post-Workout
            meals.add(
                TimedMeal(
                    mealType = MealType.POST_WORKOUT,
                    time = addHours(workoutTime, 1),
                    proteinG = proteinPerMeal * 1.2f,  // More protein post-workout
                    carbsG = carbsPerMeal * 1.4f,       // More carbs for glycogen
                    fatG = fatPerMeal * 0.5f,            // Less fat for faster absorption
                    calories = calculateMealCalories(proteinPerMeal * 1.2f, carbsPerMeal * 1.4f, fatPerMeal * 0.5f),
                    notes = "Schnelle KH + Protein für Glykogen & MPS (20-40g Protein im 4-6h Fenster)"
                )
            )
        } else {
            // Meal 3: Nachmittag/Snack
            meals.add(
                TimedMeal(
                    mealType = MealType.SNACK,
                    time = addHours(wakeUp, 9),
                    proteinG = proteinPerMeal * 0.8f,
                    carbsG = carbsPerMeal * 0.7f,
                    fatG = fatPerMeal * 1.3f,
                    calories = calculateMealCalories(proteinPerMeal * 0.8f, carbsPerMeal * 0.7f, fatPerMeal * 1.3f),
                    notes = "Leichter Snack, mehr gesunde Fette"
                )
            )
        }

        // Meal 4: Abendessen (Pre-Sleep focus)
        meals.add(
            TimedMeal(
                mealType = MealType.DINNER,
                time = addHours(sleep, -2),
                proteinG = proteinPerMeal * 1.1f,  // Slightly more for overnight MPS
                carbsG = carbsPerMeal * 0.7f,       // Less carbs evening
                fatG = fatPerMeal,
                calories = calculateMealCalories(proteinPerMeal * 1.1f, carbsPerMeal * 0.7f, fatPerMeal),
                notes = "Casein-reiches Protein (Quark, Käse) für Nacht-MPS (30-40g)"
            )
        )

        return MealTimingPlan(meals = meals)
    }

    private fun calculateMealCalories(protein: Float, carbs: Float, fat: Float): Int {
        return ((protein * 4f) + (carbs * 4f) + (fat * 9f)).roundToInt()
    }

    private fun addHours(time: String, hours: Int): String {
        val parts = time.split(":")
        val h = (parts[0].toInt() + hours).mod(24)
        val m = parts.getOrElse(1) { "00" }
        return String.format("%02d:%s", h, m)
    }

    // ═══════════════════════════════════════════════════════════
    // MICRONUTRIENT TARGETS (by gender & age)
    // ═══════════════════════════════════════════════════════════

    fun calculateMicroTargets(
        gender: Gender,
        age: Int,
        isPregnant: Boolean = false
    ): NutrientTarget {
        val isMale = gender == Gender.MALE

        return NutrientTarget(
            vitaminAMcg = if (isMale) 900f else if (isPregnant) 770f else 700f,
            vitaminCMg = if (isMale) 90f else if (isPregnant) 85f else 75f,
            vitaminDMcg = if (age > 70) 20f else 15f,
            vitaminEMg = 15f,
            calciumMg = when {
                age < 19 -> 1300f
                age > 50 && !isMale -> 1200f
                age > 70 -> 1200f
                else -> 1000f
            },
            ironMg = when {
                isMale -> 8f
                isPregnant -> 27f
                age < 51 -> 18f
                else -> 8f
            },
            magnesiumMg = if (isMale) 420f else if (isPregnant) 360f else 320f,
            zincMg = if (isMale) 11f else if (isPregnant) 11f else 8f,
            omega3Mg = if (isMale) 1600f else 1100f,
            potassiumMg = if (isMale) 3400f else 2600f
        )
    }

    // ═══════════════════════════════════════════════════════════
    // DEFICIENCY DETECTION
    // ═══════════════════════════════════════════════════════════

    /**
     * Analyze food logs over 7-14 days to detect nutrient deficiencies.
     * Flags nutrients consistently below 50% RDA.
     * Reports to Prime App for supplement adjustment.
     */
    fun detectDeficiencies(
        avgDailyIntake: Map<String, Float>,
        targets: NutrientTarget
    ): List<NutrientDeficiencyAlert> {
        val alerts = mutableListOf<NutrientDeficiencyAlert>()

        val checks = mapOf(
            "Vitamin D" to Pair(avgDailyIntake["vitaminD"] ?: 0f, targets.vitaminDMcg),
            "Eisen" to Pair(avgDailyIntake["iron"] ?: 0f, targets.ironMg),
            "Calcium" to Pair(avgDailyIntake["calcium"] ?: 0f, targets.calciumMg),
            "Magnesium" to Pair(avgDailyIntake["magnesium"] ?: 0f, targets.magnesiumMg),
            "Zink" to Pair(avgDailyIntake["zinc"] ?: 0f, targets.zincMg),
            "Omega-3" to Pair(avgDailyIntake["omega3"] ?: 0f, targets.omega3Mg),
            "Vitamin C" to Pair(avgDailyIntake["vitaminC"] ?: 0f, targets.vitaminCMg),
            "Vitamin A" to Pair(avgDailyIntake["vitaminA"] ?: 0f, targets.vitaminAMcg),
            "Kalium" to Pair(avgDailyIntake["potassium"] ?: 0f, targets.potassiumMg)
        )

        for ((nutrient, pair) in checks) {
            val (intake, target) = pair
            if (target > 0f) {
                val percent = intake / target
                if (percent < 0.5f) {
                    alerts.add(
                        NutrientDeficiencyAlert(
                            nutrient = nutrient,
                            currentIntake = intake,
                            targetIntake = target,
                            deficitPercent = (1f - percent) * 100f,
                            suggestedSupplement = getSuggestedSupplement(nutrient),
                            suggestedDosage = getSuggestedDosage(nutrient, target - intake),
                            syncToPrimeApp = true
                        )
                    )
                }
            }
        }

        return alerts.sortedByDescending { it.deficitPercent }
    }

    private fun getSuggestedSupplement(nutrient: String): String = when (nutrient) {
        "Vitamin D" -> "Vitamin D3 + K2"
        "Eisen" -> "Eisenbisglycinat"
        "Calcium" -> "Calciumcitrat"
        "Magnesium" -> "Magnesiumglycinat"
        "Zink" -> "Zinkpicolinat"
        "Omega-3" -> "Fischöl EPA/DHA oder Algenöl"
        "Vitamin C" -> "Ascorbinsäure"
        "Vitamin A" -> "Beta-Carotin"
        "Kalium" -> "Kaliumcitrat (oder mehr Bananen/Kartoffeln)"
        else -> ""
    }

    private fun getSuggestedDosage(nutrient: String, deficit: Float): String = when (nutrient) {
        "Vitamin D" -> "${(deficit * 40).roundToInt()} IE/Tag" // 1mcg = 40 IE
        "Eisen" -> "${deficit.roundToInt()} mg/Tag"
        "Calcium" -> "${deficit.roundToInt()} mg/Tag"
        "Magnesium" -> "${deficit.roundToInt()} mg/Tag"
        "Zink" -> "${deficit.roundToInt()} mg/Tag"
        "Omega-3" -> "${deficit.roundToInt()} mg EPA+DHA/Tag"
        "Vitamin C" -> "${deficit.roundToInt()} mg/Tag"
        else -> ""
    }

    // ═══════════════════════════════════════════════════════════
    // WATER INTAKE CALCULATION
    // ═══════════════════════════════════════════════════════════

    /**
     * Base: 35ml per kg body weight
     * + 500ml per hour of exercise
     * + adjustment for hot weather (future: weather API)
     */
    fun calculateWaterTarget(
        weightKg: Float,
        exerciseHours: Float = 1f,
        isHotWeather: Boolean = false
    ): Int {
        val base = (weightKg * 35f).roundToInt()
        val exercise = (exerciseHours * 500f).roundToInt()
        val weather = if (isHotWeather) 500 else 0
        return base + exercise + weather
    }

    // ═══════════════════════════════════════════════════════════
    // TRAINING PHASE SYNC (Synergy with Hypertrophy App)
    // ═══════════════════════════════════════════════════════════

    fun adjustForTrainingPhase(
        baseMacros: MacroTargets,
        phase: TrainingPhase,
        isTrainingDay: Boolean
    ): MacroTargets {
        return when (phase) {
            TrainingPhase.BULK -> baseMacros.copy(
                calories = (baseMacros.calories * 1.1f).roundToInt(),
                carbsG = baseMacros.carbsG * 1.15f
            )
            TrainingPhase.CUT -> baseMacros.copy(
                calories = (baseMacros.calories * 0.85f).roundToInt(),
                carbsG = baseMacros.carbsG * 0.8f,
                proteinG = baseMacros.proteinG * 1.1f // Higher protein to preserve muscle
            )
            TrainingPhase.DELOAD -> baseMacros.copy(
                calories = (baseMacros.calories * 0.95f).roundToInt()
            )
            TrainingPhase.MAINTENANCE -> baseMacros
        }
    }

    // ═══════════════════════════════════════════════════════════
    // ADHERENCE SCORE (0-100)
    // ═══════════════════════════════════════════════════════════

    fun calculateDailyScore(
        actualCalories: Float,
        targetCalories: Float,
        actualProtein: Float,
        targetProtein: Float,
        actualWaterMl: Int,
        targetWaterMl: Int,
        mealsLogged: Int,
        mealsPlanned: Int
    ): Int {
        // Calorie adherence (within ±10% = perfect)
        val calRatio = if (targetCalories > 0) actualCalories / targetCalories else 0f
        val calScore = when {
            calRatio in 0.9f..1.1f -> 30f
            calRatio in 0.8f..1.2f -> 20f
            calRatio in 0.7f..1.3f -> 10f
            else -> 0f
        }

        // Protein adherence (within ±10% = perfect)
        val proRatio = if (targetProtein > 0) actualProtein / targetProtein else 0f
        val proScore = when {
            proRatio >= 0.9f -> 30f
            proRatio >= 0.8f -> 20f
            proRatio >= 0.7f -> 10f
            else -> 0f
        }

        // Water
        val waterRatio = if (targetWaterMl > 0) actualWaterMl.toFloat() / targetWaterMl else 0f
        val waterScore = (waterRatio * 20f).coerceAtMost(20f)

        // Meal logging adherence
        val logRatio = if (mealsPlanned > 0) mealsLogged.toFloat() / mealsPlanned else 0f
        val logScore = (logRatio * 20f).coerceAtMost(20f)

        return (calScore + proScore + waterScore + logScore).roundToInt().coerceIn(0, 100)
    }
}
