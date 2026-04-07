package com.vanguard.nutrition.ui.screens.weeklyreview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.*
import com.vanguard.nutrition.data.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

// ═══════════════════════════════════════════════════════════════
// DATA MODELS
// ═══════════════════════════════════════════════════════════════

data class DayReview(
    val date: String,
    val dayName: String,
    val calories: Float,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val waterMl: Int,
    val score: Int,
    val isTrainingDay: Boolean
)

data class WeeklyReviewState(
    val isLoading: Boolean = true,
    val weekLabel: String = "",

    // Tage
    val weekDays: List<DayReview> = emptyList(),

    // Durchschnitte
    val avgCalories: Float = 0f,
    val avgProtein: Float = 0f,
    val avgCarbs: Float = 0f,
    val avgFat: Float = 0f,

    // Ziele
    val targetCalories: Float = 2500f,
    val targetProtein: Float = 160f,
    val targetCarbs: Float = 300f,
    val targetFat: Float = 80f,

    // Bester / Schlechtester Tag
    val bestDay: String = "",
    val worstDay: String = "",

    // Gewicht
    val weightStart: Float = 0f,
    val weightEnd: Float = 0f,
    val weightChange: Float = 0f,

    // Wasser
    val avgWaterMl: Int = 0,
    val targetWaterMl: Int = 3000,

    // Score & Statistiken
    val avgScore: Int = 0,
    val totalLoggedMeals: Int = 0,
    val streakDays: Int = 0,

    // Erkenntnisse
    val suggestions: List<String> = emptyList(),

    // User-Ziel
    val userGoal: Goal = Goal.MAINTAIN
)

// ═══════════════════════════════════════════════════════════════
// VIEWMODEL
// ═══════════════════════════════════════════════════════════════

@HiltViewModel
class WeeklyReviewViewModel @Inject constructor(
    private val foodLogDao: FoodLogDao,
    private val dailySummaryDao: DailySummaryDao,
    private val weightLogDao: WeightLogDao,
    private val waterLogDao: WaterLogDao,
    private val nutrientTargetDao: NutrientTargetDao,
    private val userProfileDao: UserProfileDao
) : ViewModel() {

    private val _state = MutableStateFlow(WeeklyReviewState())
    val state = _state.asStateFlow()

    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    // Letzte abgeschlossene Woche (Montag bis Sonntag)
    private val lastSunday: LocalDate = LocalDate.now()
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
        .let { if (it == LocalDate.now()) it.minusWeeks(1) else it }
    private val lastMonday: LocalDate = lastSunday.minusDays(6)

    private val dayNames = mapOf(
        DayOfWeek.MONDAY to "Montag",
        DayOfWeek.TUESDAY to "Dienstag",
        DayOfWeek.WEDNESDAY to "Mittwoch",
        DayOfWeek.THURSDAY to "Donnerstag",
        DayOfWeek.FRIDAY to "Freitag",
        DayOfWeek.SATURDAY to "Samstag",
        DayOfWeek.SUNDAY to "Sonntag"
    )

    private val dayNamesShort = mapOf(
        DayOfWeek.MONDAY to "Mo",
        DayOfWeek.TUESDAY to "Di",
        DayOfWeek.WEDNESDAY to "Mi",
        DayOfWeek.THURSDAY to "Do",
        DayOfWeek.FRIDAY to "Fr",
        DayOfWeek.SATURDAY to "Sa",
        DayOfWeek.SUNDAY to "So"
    )

    init {
        loadWeeklyData()
    }

    private fun loadWeeklyData() {
        val startStr = lastMonday.format(formatter)
        val endStr = lastSunday.format(formatter)

        // Wochenlabel setzen
        val monthNames = arrayOf(
            "", "Januar", "Februar", "März", "April", "Mai", "Juni",
            "Juli", "August", "September", "Oktober", "November", "Dezember"
        )
        val weekLabel = "${lastMonday.dayOfMonth}. ${monthNames[lastMonday.monthValue]} – " +
                "${lastSunday.dayOfMonth}. ${monthNames[lastSunday.monthValue]} ${lastSunday.year}"
        _state.value = _state.value.copy(weekLabel = weekLabel)

        // Profil + Targets laden
        viewModelScope.launch {
            val profile = userProfileDao.getProfileOnce()
            val targets = nutrientTargetDao.getTargetsOnce()

            if (targets != null) {
                _state.value = _state.value.copy(
                    targetCalories = targets.calories,
                    targetProtein = targets.proteinG,
                    targetCarbs = targets.carbsG,
                    targetFat = targets.fatG,
                    targetWaterMl = targets.waterMl
                )
            }

            if (profile != null) {
                _state.value = _state.value.copy(userGoal = profile.goal)
            }

            // Streak laden
            val streak = dailySummaryDao.getCurrentStreak() ?: 0
            _state.value = _state.value.copy(streakDays = streak)
        }

        // DailySummaries fuer die Woche
        viewModelScope.launch {
            dailySummaryDao.getForRange(startStr, endStr).collect { summaries ->
                val dates = (0L..6L).map { lastMonday.plusDays(it) }
                val summaryMap = summaries.associateBy { it.date }

                val dayReviews = dates.map { date ->
                    val dateStr = date.format(formatter)
                    val summary = summaryMap[dateStr]
                    DayReview(
                        date = dateStr,
                        dayName = dayNames[date.dayOfWeek] ?: "",
                        calories = summary?.totalCalories ?: 0f,
                        protein = summary?.totalProtein ?: 0f,
                        carbs = summary?.totalCarbs ?: 0f,
                        fat = summary?.totalFat ?: 0f,
                        waterMl = summary?.totalWaterMl ?: 0,
                        score = summary?.score ?: 0,
                        isTrainingDay = summary?.isTrainingDay ?: false
                    )
                }

                val daysWithData = dayReviews.filter { it.calories > 0 }
                val count = daysWithData.size.coerceAtLeast(1)

                val avgCalories = daysWithData.sumOf { it.calories.toDouble() }.toFloat() / count
                val avgProtein = daysWithData.sumOf { it.protein.toDouble() }.toFloat() / count
                val avgCarbs = daysWithData.sumOf { it.carbs.toDouble() }.toFloat() / count
                val avgFat = daysWithData.sumOf { it.fat.toDouble() }.toFloat() / count
                val avgWater = daysWithData.sumOf { it.waterMl } / count
                val avgScore = if (daysWithData.isNotEmpty()) {
                    daysWithData.sumOf { it.score } / count
                } else 0

                val bestDay = daysWithData.maxByOrNull { it.score }
                val worstDay = daysWithData.minByOrNull { it.score }

                val currentState = _state.value
                val suggestions = generateSuggestions(
                    dayReviews = dayReviews,
                    avgCalories = avgCalories,
                    avgProtein = avgProtein,
                    avgCarbs = avgCarbs,
                    avgFat = avgFat,
                    avgWater = avgWater,
                    targetCalories = currentState.targetCalories,
                    targetProtein = currentState.targetProtein,
                    targetCarbs = currentState.targetCarbs,
                    targetFat = currentState.targetFat,
                    targetWater = currentState.targetWaterMl,
                    bestDay = bestDay,
                    userGoal = currentState.userGoal
                )

                _state.value = _state.value.copy(
                    weekDays = dayReviews,
                    avgCalories = avgCalories,
                    avgProtein = avgProtein,
                    avgCarbs = avgCarbs,
                    avgFat = avgFat,
                    avgWaterMl = avgWater,
                    avgScore = avgScore,
                    bestDay = bestDay?.let { "${dayNamesShort[LocalDate.parse(it.date, formatter).dayOfWeek]} (Score ${it.score})" } ?: "—",
                    worstDay = worstDay?.let { "${dayNamesShort[LocalDate.parse(it.date, formatter).dayOfWeek]} (Score ${it.score})" } ?: "—",
                    suggestions = suggestions,
                    isLoading = false
                )
            }
        }

        // Food Logs fuer Mahlzeiten-Anzahl
        viewModelScope.launch {
            foodLogDao.getForRange(startStr, endStr).collect { logs ->
                _state.value = _state.value.copy(totalLoggedMeals = logs.size)
            }
        }

        // Gewichtsdaten
        viewModelScope.launch {
            weightLogDao.getRecent(14).collect { weights ->
                if (weights.isNotEmpty()) {
                    val weekWeights = weights.filter { log ->
                        val logDate = LocalDate.parse(log.date, formatter)
                        !logDate.isBefore(lastMonday) && !logDate.isAfter(lastSunday)
                    }.sortedBy { it.date }

                    if (weekWeights.isNotEmpty()) {
                        val start = weekWeights.first().weightKg
                        val end = weekWeights.last().weightKg
                        _state.value = _state.value.copy(
                            weightStart = start,
                            weightEnd = end,
                            weightChange = end - start
                        )
                    } else if (weights.isNotEmpty()) {
                        // Fallback: letztes bekanntes Gewicht
                        val latest = weights.first().weightKg
                        _state.value = _state.value.copy(
                            weightStart = latest,
                            weightEnd = latest,
                            weightChange = 0f
                        )
                    }
                }
            }
        }
    }

    private fun generateSuggestions(
        dayReviews: List<DayReview>,
        avgCalories: Float,
        avgProtein: Float,
        avgCarbs: Float,
        avgFat: Float,
        avgWater: Int,
        targetCalories: Float,
        targetProtein: Float,
        targetCarbs: Float,
        targetFat: Float,
        targetWater: Int,
        bestDay: DayReview?,
        userGoal: Goal
    ): List<String> {
        val suggestions = mutableListOf<String>()
        val daysWithData = dayReviews.filter { it.calories > 0 }

        // Protein-Analyse
        if (targetProtein > 0f) {
            val proteinPercent = ((avgProtein / targetProtein) * 100).toInt()
            if (proteinPercent < 85) {
                val deficit = (100 - proteinPercent)
                suggestions.add(
                    "Protein war ${deficit}% unter Ziel — mehr Hühnchen, Quark oder Whey einbauen"
                )
            } else if (proteinPercent in 95..105) {
                suggestions.add("Protein-Ziel fast perfekt getroffen — weiter so!")
            }
        }

        // Kalorien-Analyse
        if (targetCalories > 0f) {
            val calPercent = ((avgCalories / targetCalories) * 100).toInt()
            when {
                calPercent > 115 -> suggestions.add(
                    "Kalorien im Schnitt ${calPercent - 100}% über Ziel — Portionsgrössen überprüfen"
                )
                calPercent < 80 -> suggestions.add(
                    "Kalorien deutlich unter Ziel (${calPercent}%) — das bremst den Fortschritt"
                )
                calPercent in 95..105 -> suggestions.add(
                    "Kalorien-Adherenz hervorragend (${calPercent}%) — Ziel optimal getroffen"
                )
            }
        }

        // Wasser-Analyse
        if (targetWater > 0) {
            val waterDaysHit = daysWithData.count { it.waterMl >= targetWater }
            if (waterDaysHit < daysWithData.size) {
                suggestions.add(
                    "Wasser-Ziel nur $waterDaysHit/${daysWithData.size} Tagen erreicht — Erinnerungen nutzen"
                )
            } else if (daysWithData.isNotEmpty()) {
                suggestions.add("Wasser-Ziel jeden Tag erreicht — top Hydration!")
            }
        }

        // Bester Tag
        if (bestDay != null && bestDay.score > 0) {
            val bestDayName = dayNames[LocalDate.parse(bestDay.date, formatter).dayOfWeek] ?: ""
            suggestions.add(
                "Bester Tag: $bestDayName (Score ${bestDay.score}) — analysiere was du anders gemacht hast"
            )
        }

        // Fett-Analyse
        if (targetFat > 0f) {
            val fatPercent = ((avgFat / targetFat) * 100).toInt()
            if (fatPercent > 120) {
                suggestions.add(
                    "Fett-Konsum ${fatPercent - 100}% über Ziel — versteckte Fette beachten (Saucen, Öl)"
                )
            }
        }

        // Trainingstage vs. Ruhetage
        val trainingDays = daysWithData.filter { it.isTrainingDay }
        val restDays = daysWithData.filter { !it.isTrainingDay }
        if (trainingDays.isNotEmpty() && restDays.isNotEmpty()) {
            val avgCalTraining = trainingDays.map { it.calories }.average()
            val avgCalRest = restDays.map { it.calories }.average()
            if (avgCalTraining < avgCalRest && userGoal != Goal.LOSE_FAT) {
                suggestions.add(
                    "An Trainingstagen weniger gegessen als an Ruhetagen — Timing optimieren"
                )
            }
        }

        // Ziel-spezifische Tipps
        when (userGoal) {
            Goal.LOSE_FAT -> {
                if (targetCalories > 0f && avgCalories > targetCalories * 1.05f) {
                    suggestions.add(
                        "Beim Fettabbau ist Kaloriendefizit entscheidend — Wochenenden besser planen"
                    )
                }
            }
            Goal.BUILD_MUSCLE, Goal.LEAN_BULK -> {
                if (targetProtein > 0f && avgProtein < targetProtein * 0.9f) {
                    suggestions.add(
                        "Für Muskelaufbau: Protein auf mindestens ${targetProtein.toInt()}g/Tag bringen"
                    )
                }
            }
            else -> { /* MAINTAIN, RECOMP — keine zusätzlichen Tipps */ }
        }

        // Konsistenz
        val loggedDays = daysWithData.size
        if (loggedDays < 5) {
            suggestions.add(
                "Nur $loggedDays/7 Tage getrackt — Konsistenz ist der Schlüssel zum Erfolg"
            )
        } else if (loggedDays == 7) {
            suggestions.add("Alle 7 Tage getrackt — perfekte Konsistenz!")
        }

        return suggestions.take(6) // Maximal 6 Vorschläge
    }
}
