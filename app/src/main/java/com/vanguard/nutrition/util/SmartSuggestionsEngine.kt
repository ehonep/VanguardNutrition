package com.vanguard.nutrition.util

import com.vanguard.nutrition.data.database.*
import com.vanguard.nutrition.data.model.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

data class SmartSuggestion(
    val type: SuggestionType,
    val title: String,
    val message: String,
    val priority: Int = 0 // Higher = more important
)

enum class SuggestionType {
    PROTEIN_LOW, CARBS_LOW, FAT_HIGH, CALORIES_LOW, CALORIES_HIGH,
    WATER_LOW, FIBER_LOW, MEAL_SKIPPED, CHEAT_BUDGET, PHASE_SWITCH,
    WEIGHT_STALL, GOOD_JOB, MICRO_DEFICIENCY, PRE_SLEEP_PROTEIN
}

@Singleton
class SmartSuggestionsEngine @Inject constructor(
    private val foodLogDao: FoodLogDao,
    private val nutrientTargetDao: NutrientTargetDao,
    private val waterLogDao: WaterLogDao,
    private val mealPlanDao: MealPlanDao,
    private val weightLogDao: WeightLogDao,
    private val userProfileDao: UserProfileDao,
    private val dailySummaryDao: DailySummaryDao
) {
    private val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    private val currentHour = LocalTime.now().hour

    suspend fun generateSuggestions(): List<SmartSuggestion> {
        val suggestions = mutableListOf<SmartSuggestion>()
        val targets = nutrientTargetDao.getTargetsOnce() ?: return suggestions
        val profile = userProfileDao.getProfileOnce() ?: return suggestions

        // Get today's intake so far
        val todayLogs = getTodayLogs()
        val totalCal = todayLogs.sumOf { it.calories.toDouble() }.toFloat()
        val totalProtein = todayLogs.sumOf { it.protein.toDouble() }.toFloat()
        val totalCarbs = todayLogs.sumOf { it.carbs.toDouble() }.toFloat()
        val totalFat = todayLogs.sumOf { it.fat.toDouble() }.toFloat()
        val totalFiber = todayLogs.sumOf { it.fiber.toDouble() }.toFloat()

        // Time-based progress expectations
        val dayProgress = (currentHour - 6f) / 16f // Assuming 6AM-10PM active window
        val expectedProgress = dayProgress.coerceIn(0.1f, 1f)

        // ═══════════════════════════════════════════════════════════
        // PROTEIN SUGGESTIONS
        // ═══════════════════════════════════════════════════════════
        val proteinProgress = totalProtein / targets.proteinG
        if (currentHour >= 14 && proteinProgress < expectedProgress * 0.7f) {
            val remaining = targets.proteinG - totalProtein
            suggestions.add(SmartSuggestion(
                type = SuggestionType.PROTEIN_LOW,
                title = "Protein nachziehen!",
                message = "Dir fehlen noch ${remaining.toInt()}g Protein heute. " +
                    "Tipp: ${getProteinSuggestion(remaining, profile.dietaryRestriction)}",
                priority = 9
            ))
        }

        // Pre-sleep protein check
        if (currentHour in 19..21 && totalProtein < targets.proteinG * 0.75f) {
            suggestions.add(SmartSuggestion(
                type = SuggestionType.PRE_SLEEP_PROTEIN,
                title = "Casein vor dem Schlaf",
                message = "30-40g Casein-Protein vor dem Schlafen steigert die " +
                    "nächtliche Muskelproteinsynthese um ~22%. Quark oder Casein-Shake ideal.",
                priority = 7
            ))
        }

        // ═══════════════════════════════════════════════════════════
        // CALORIE SUGGESTIONS
        // ═══════════════════════════════════════════════════════════
        val calProgress = totalCal / targets.calories
        if (currentHour >= 18 && calProgress < 0.5f) {
            suggestions.add(SmartSuggestion(
                type = SuggestionType.CALORIES_LOW,
                title = "Kalorien zu niedrig!",
                message = "Du hast erst ${totalCal.toInt()} von ${targets.calories.toInt()} kcal. " +
                    "Zu wenig essen bremst den Stoffwechsel. Plane noch ${(targets.calories - totalCal).toInt()} kcal ein.",
                priority = 8
            ))
        }

        if (calProgress > 1.1f && currentHour < 20) {
            suggestions.add(SmartSuggestion(
                type = SuggestionType.CALORIES_HIGH,
                title = "Kalorien-Ziel überschritten",
                message = "Du bist ${((calProgress - 1f) * 100).toInt()}% über dem Ziel. " +
                    "Kein Stress — halte die restlichen Mahlzeiten proteinreich und leicht.",
                priority = 5
            ))
        }

        // ═══════════════════════════════════════════════════════════
        // WATER
        // ═══════════════════════════════════════════════════════════
        val waterTarget = targets.waterMl
        // Water is collected as Flow, estimate based on time
        if (currentHour >= 15) {
            suggestions.add(SmartSuggestion(
                type = SuggestionType.WATER_LOW,
                title = "Wasser nicht vergessen",
                message = "Schon ${(waterTarget * expectedProgress).toInt()}ml getrunken? " +
                    "Dehydration senkt die kognitive Leistung um bis zu 25%.",
                priority = 4
            ))
        }

        // ═══════════════════════════════════════════════════════════
        // FIBER
        // ═══════════════════════════════════════════════════════════
        if (currentHour >= 16 && totalFiber < targets.fiberG * 0.3f) {
            suggestions.add(SmartSuggestion(
                type = SuggestionType.FIBER_LOW,
                title = "Mehr Ballaststoffe!",
                message = "Erst ${totalFiber.toInt()}g von ${targets.fiberG.toInt()}g Ballaststoffen. " +
                    "Tipp: Haferflocken, Linsen, Brokkoli oder Vollkornbrot einbauen.",
                priority = 3
            ))
        }

        // ═══════════════════════════════════════════════════════════
        // MEAL TRACKING
        // ═══════════════════════════════════════════════════════════
        val loggedMealTypes = todayLogs.map { it.mealType }.toSet()
        if (currentHour >= 10 && MealType.BREAKFAST !in loggedMealTypes) {
            suggestions.add(SmartSuggestion(
                type = SuggestionType.MEAL_SKIPPED,
                title = "Frühstück nicht geloggt",
                message = "Hast du dein Frühstück vergessen zu loggen? Konsistentes Tracking ist der Schlüssel zum Erfolg.",
                priority = 6
            ))
        }
        if (currentHour >= 15 && MealType.LUNCH !in loggedMealTypes) {
            suggestions.add(SmartSuggestion(
                type = SuggestionType.MEAL_SKIPPED,
                title = "Mittagessen fehlt",
                message = "Dein Mittagessen wurde noch nicht geloggt. Trag es nach, damit dein Tageswert stimmt.",
                priority = 6
            ))
        }

        // ═══════════════════════════════════════════════════════════
        // CHEAT MEAL BUDGET
        // ═══════════════════════════════════════════════════════════
        val cheatBudget = calculateCheatBudget(targets, profile)
        if (cheatBudget > 200) {
            suggestions.add(SmartSuggestion(
                type = SuggestionType.CHEAT_BUDGET,
                title = "Cheat-Budget: ${cheatBudget.toInt()} kcal",
                message = "Basierend auf deiner Wochen-Adherence hast du ${cheatBudget.toInt()} kcal Spielraum. " +
                    "Das entspricht z.B. ${getCheatExamples(cheatBudget)}.",
                priority = 2
            ))
        }

        // ═══════════════════════════════════════════════════════════
        // WEIGHT STALL DETECTION
        // ═══════════════════════════════════════════════════════════
        val weightStall = detectWeightStall(profile.goal)
        if (weightStall != null) {
            suggestions.add(weightStall)
        }

        // ═══════════════════════════════════════════════════════════
        // POSITIVE REINFORCEMENT
        // ═══════════════════════════════════════════════════════════
        if (currentHour >= 20 && calProgress in 0.9f..1.05f && proteinProgress >= 0.9f) {
            suggestions.add(SmartSuggestion(
                type = SuggestionType.GOOD_JOB,
                title = "Perfekter Tag!",
                message = "Kalorien und Protein im Ziel — genau so baut man Ergebnisse auf. Weiter so!",
                priority = 10
            ))
        }

        return suggestions.sortedByDescending { it.priority }
    }

    /**
     * Calculates weekly cheat meal budget based on adherence
     * If you've been 200kcal under target for 5 days = 1000kcal buffer
     */
    suspend fun calculateCheatBudget(targets: NutrientTarget, profile: UserProfile): Float {
        val weekStart = LocalDate.now().minusDays(6).format(DateTimeFormatter.ISO_LOCAL_DATE)
        val weekEnd = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)

        var totalDeficit = 0f
        for (i in 1..6) {
            val date = LocalDate.now().minusDays(i.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
            val logs = getTodayLogsForDate(date)
            val dayCal = logs.sumOf { it.calories.toDouble() }.toFloat()
            val deficit = targets.calories - dayCal
            if (deficit > 0) totalDeficit += deficit
        }

        // Cap at reasonable amount
        return totalDeficit.coerceIn(0f, 1500f)
    }

    /**
     * Detect if weight has stalled for 2+ weeks
     */
    private suspend fun detectWeightStall(goal: Goal): SmartSuggestion? {
        val latest = weightLogDao.getLatest() ?: return null
        val twoWeeksAgo = LocalDate.now().minusDays(14).format(DateTimeFormatter.ISO_LOCAL_DATE)
        val oldWeight = weightLogDao.getForDate(twoWeeksAgo) ?: return null

        val change = latest.weightKg - oldWeight.weightKg

        return when {
            goal == Goal.LOSE_FAT && change >= -0.2f && change <= 0.2f -> SmartSuggestion(
                type = SuggestionType.WEIGHT_STALL,
                title = "Gewichts-Plateau erkannt",
                message = "Dein Gewicht stagniert seit 2 Wochen. Optionen: " +
                    "1) Kalorien um 100-200 kcal senken, " +
                    "2) Refeed-Tag einlegen, " +
                    "3) NEAT erhöhen (mehr Schritte).",
                priority = 8
            )
            goal == Goal.BUILD_MUSCLE && change < 0.1f -> SmartSuggestion(
                type = SuggestionType.WEIGHT_STALL,
                title = "Aufbau zu langsam",
                message = "In 2 Wochen nur ${String.format("%.1f", change)}kg zugenommen. " +
                    "Erhöhe die Kalorien um 150-250 kcal, besonders Kohlenhydrate.",
                priority = 7
            )
            else -> null
        }
    }

    /**
     * Suggest phase switch based on time in current phase
     */
    suspend fun checkPhaseSwitch(): SmartSuggestion? {
        val profile = userProfileDao.getProfileOnce() ?: return null
        val daysSinceCreation = ((System.currentTimeMillis() - profile.createdAt) / 86400000).toInt()

        return when {
            profile.trainingPhase == TrainingPhase.CUT && daysSinceCreation > 84 -> SmartSuggestion(
                type = SuggestionType.PHASE_SWITCH,
                title = "Cut-Phase > 12 Wochen",
                message = "Nach 12+ Wochen Defizit sinkt der Stoffwechsel signifikant. " +
                    "Empfehlung: 2-4 Wochen Maintenance einlegen (Diet Break), dann weiter.",
                priority = 9
            )
            profile.trainingPhase == TrainingPhase.BULK && daysSinceCreation > 112 -> SmartSuggestion(
                type = SuggestionType.PHASE_SWITCH,
                title = "Bulk-Phase > 16 Wochen",
                message = "16+ Wochen Aufbau — Zeit für eine Mini-Cut? " +
                    "4-6 Wochen moderates Defizit verbessert die Insulinsensitivität für den nächsten Bulk.",
                priority = 7
            )
            else -> null
        }
    }

    /**
     * Auto-recalculate targets when weight changes significantly
     */
    suspend fun checkAutoRecalcNeeded(): Boolean {
        val profile = userProfileDao.getProfileOnce() ?: return false
        val latestWeight = weightLogDao.getLatest() ?: return false

        val weightDiff = kotlin.math.abs(latestWeight.weightKg - profile.weightKg)
        return weightDiff >= 2f // Recalc if weight changed 2kg+
    }

    /**
     * Generate daily score (0-100)
     */
    suspend fun calculateDailyScore(): Int {
        val targets = nutrientTargetDao.getTargetsOnce() ?: return 0
        val logs = getTodayLogs()

        val totalCal = logs.sumOf { it.calories.toDouble() }.toFloat()
        val totalProtein = logs.sumOf { it.protein.toDouble() }.toFloat()
        val mealsLogged = logs.map { it.mealType }.distinct().size

        // Scoring (out of 100)
        val calScore = (30 * (1f - kotlin.math.abs(totalCal - targets.calories) / targets.calories).coerceIn(0f, 1f)).toInt()
        val proteinScore = (30 * (totalProtein / targets.proteinG).coerceIn(0f, 1f)).toInt()
        val mealScore = (20 * (mealsLogged / 4f).coerceIn(0f, 1f)).toInt()
        val waterScore = 20 // Placeholder — would need water data

        return (calScore + proteinScore + mealScore + waterScore).coerceIn(0, 100)
    }

    /**
     * Save daily summary
     */
    suspend fun saveDailySummary() {
        val targets = nutrientTargetDao.getTargetsOnce() ?: return
        val profile = userProfileDao.getProfileOnce() ?: return
        val logs = getTodayLogs()
        val streak = dailySummaryDao.getCurrentStreak() ?: 0

        val totalCal = logs.sumOf { it.calories.toDouble() }.toFloat()
        val totalProtein = logs.sumOf { it.protein.toDouble() }.toFloat()
        val totalCarbs = logs.sumOf { it.carbs.toDouble() }.toFloat()
        val totalFat = logs.sumOf { it.fat.toDouble() }.toFloat()
        val totalFiber = logs.sumOf { it.fiber.toDouble() }.toFloat()
        val score = calculateDailyScore()

        val isTrainingDay = LocalDate.now().dayOfWeek.value <= 5 // Simple heuristic

        dailySummaryDao.upsert(
            DailySummary(
                date = today,
                totalCalories = totalCal,
                targetCalories = targets.calories,
                totalProtein = totalProtein,
                targetProtein = targets.proteinG,
                totalCarbs = totalCarbs,
                targetCarbs = targets.carbsG,
                totalFat = totalFat,
                targetFat = targets.fatG,
                totalFiber = totalFiber,
                totalWaterMl = 0, // Would need water log integration
                targetWaterMl = targets.waterMl,
                streakDay = if (score >= 60) streak + 1 else 0,
                score = score,
                isTrainingDay = isTrainingDay,
                trainingPhase = profile.trainingPhase
            )
        )
    }

    // ═══════════════════════════════════════════════════════════════
    // HELPERS
    // ═══════════════════════════════════════════════════════════════

    private suspend fun getTodayLogs(): List<FoodLog> {
        var result = emptyList<FoodLog>()
        foodLogDao.getForDate(today).collect { result = it; return@collect }
        return result
    }

    private suspend fun getTodayLogsForDate(date: String): List<FoodLog> {
        var result = emptyList<FoodLog>()
        foodLogDao.getForDate(date).collect { result = it; return@collect }
        return result
    }

    private fun getProteinSuggestion(remaining: Float, diet: DietaryRestriction): String {
        return when {
            remaining > 60 && diet == DietaryRestriction.VEGAN ->
                "Tofu-Stir-Fry (40g P) + Linsensuppe (25g P)"
            remaining > 60 ->
                "200g Pouletbrust (46g P) + 200g Quark (24g P)"
            remaining > 30 && diet == DietaryRestriction.VEGAN ->
                "250g Edamame (30g P) oder Seitan-Wrap"
            remaining > 30 ->
                "200g Quark (24g P) oder 150g Thunfisch (36g P)"
            diet == DietaryRestriction.VEGAN ->
                "Protein-Shake (25g P) oder 200g Tofu"
            else ->
                "Protein-Shake (25g P), 3 Eier (18g P) oder 150g Hüttenkäse"
        }
    }

    private fun getCheatExamples(budget: Float): String {
        return when {
            budget >= 1000 -> "eine Pizza (800kcal) oder ein Burger-Menü"
            budget >= 600 -> "ein Stück Kuchen + Eis oder ein Döner"
            budget >= 400 -> "ein Dessert oder eine kleine Pizza"
            else -> "ein Stück dunkle Schokolade oder eine Kugel Eis"
        }
    }
}
