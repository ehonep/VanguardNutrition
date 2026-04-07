package com.vanguard.nutrition.service

import android.content.Context
import android.net.Uri
import com.vanguard.nutrition.data.database.*
import com.vanguard.nutrition.data.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val foodLogDao: FoodLogDao,
    private val weightLogDao: WeightLogDao,
    private val dailySummaryDao: DailySummaryDao,
    private val userProfileDao: UserProfileDao,
    private val nutrientTargetDao: NutrientTargetDao
) {

    /**
     * Export food logs for a date range as CSV
     */
    suspend fun exportFoodLogsCsv(uri: Uri, days: Int = 30): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val endDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val startDate = LocalDate.now().minusDays(days.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)

                context.contentResolver.openOutputStream(uri)?.use { output ->
                    val writer = OutputStreamWriter(output)

                    // Header
                    writer.write("Datum,Mahlzeit,Name,Menge (g),Kalorien,Protein (g),Kohlenhydrate (g),Fett (g),Ballaststoffe (g),Quelle\n")

                    // Collect logs from Flow
                    foodLogDao.getForRange(startDate, endDate).collect { logs ->
                        logs.forEach { log ->
                            writer.write(buildString {
                                append(log.date).append(",")
                                append(log.mealType.name).append(",")
                                append("\"${log.customName.replace("\"", "\"\"")}\"").append(",")
                                append(log.amountG).append(",")
                                append(String.format("%.1f", log.calories)).append(",")
                                append(String.format("%.1f", log.protein)).append(",")
                                append(String.format("%.1f", log.carbs)).append(",")
                                append(String.format("%.1f", log.fat)).append(",")
                                append(String.format("%.1f", log.fiber)).append(",")
                                append(log.source).append("\n")
                            })
                        }
                    }

                    writer.flush()
                }
                true
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * Export weight history as CSV
     */
    suspend fun exportWeightCsv(uri: Uri): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    val writer = OutputStreamWriter(output)

                    writer.write("Datum,Gewicht (kg),Körperfett (%),Muskelmasse (kg),Wasser (%),Quelle\n")

                    weightLogDao.getRecent(365).collect { logs ->
                        logs.sortedBy { it.date }.forEach { log ->
                            writer.write(buildString {
                                append(log.date).append(",")
                                append(String.format("%.1f", log.weightKg)).append(",")
                                append(log.bodyFatPercent?.let { String.format("%.1f", it) } ?: "").append(",")
                                append(log.muscleMassKg?.let { String.format("%.1f", it) } ?: "").append(",")
                                append(log.waterPercent?.let { String.format("%.1f", it) } ?: "").append(",")
                                append(log.source).append("\n")
                            })
                        }
                    }

                    writer.flush()
                }
                true
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * Export full profile + targets as JSON-like text
     */
    suspend fun exportProfileSummary(uri: Uri): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val profile = userProfileDao.getProfileOnce() ?: return@withContext false
                val targets = nutrientTargetDao.getTargetsOnce() ?: return@withContext false

                context.contentResolver.openOutputStream(uri)?.use { output ->
                    val writer = OutputStreamWriter(output)
                    writer.write(buildString {
                        appendLine("═══════ VANGUARD NUTRITION — PROFIL EXPORT ═══════")
                        appendLine()
                        appendLine("Name: ${profile.name}")
                        appendLine("Alter: ${profile.age}")
                        appendLine("Geschlecht: ${profile.gender}")
                        appendLine("Grösse: ${profile.heightCm.toInt()} cm")
                        appendLine("Gewicht: ${profile.weightKg} kg")
                        appendLine("Aktivität: ${profile.activityLevel}")
                        appendLine("Ziel: ${profile.goal}")
                        appendLine("Ernährungsform: ${profile.dietaryRestriction}")
                        appendLine("Allergien: ${profile.allergies}")
                        appendLine("Ausgeschlossen: ${profile.excludedFoods}")
                        appendLine("Mahlzeiten/Tag: ${profile.mealsPerDay}")
                        appendLine()
                        appendLine("═══════ TÄGLICHE ZIELE ═══════")
                        appendLine()
                        appendLine("Kalorien: ${targets.calories.toInt()} kcal")
                        appendLine("Protein: ${targets.proteinG.toInt()}g")
                        appendLine("Kohlenhydrate: ${targets.carbsG.toInt()}g")
                        appendLine("Fett: ${targets.fatG.toInt()}g")
                        appendLine("Ballaststoffe: ${targets.fiberG.toInt()}g")
                        appendLine("Wasser: ${targets.waterMl}ml")
                        appendLine()
                        appendLine("Protein/Mahlzeit: ${targets.proteinPerMealG.toInt()}g")
                        appendLine("Post-Workout Carbs: ${targets.postWorkoutCarbsG.toInt()}g")
                        appendLine()
                        appendLine("═══════ MIKRONÄHRSTOFF-ZIELE ═══════")
                        appendLine()
                        appendLine("Vitamin A: ${targets.vitaminAMcg.toInt()} mcg")
                        appendLine("Vitamin C: ${targets.vitaminCMg.toInt()} mg")
                        appendLine("Vitamin D: ${targets.vitaminDMcg.toInt()} mcg")
                        appendLine("Calcium: ${targets.calciumMg.toInt()} mg")
                        appendLine("Eisen: ${targets.ironMg.toInt()} mg")
                        appendLine("Magnesium: ${targets.magnesiumMg.toInt()} mg")
                        appendLine("Zink: ${targets.zincMg.toInt()} mg")
                        appendLine("Omega-3: ${targets.omega3Mg.toInt()} mg")
                        appendLine("Kalium: ${targets.potassiumMg.toInt()} mg")
                    })
                    writer.flush()
                }
                true
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * Import food logs from CSV
     */
    suspend fun importFoodLogsCsv(uri: Uri): Int {
        return withContext(Dispatchers.IO) {
            var imported = 0
            try {
                val lines = context.contentResolver.openInputStream(uri)?.use { input ->
                    val reader = BufferedReader(InputStreamReader(input))
                    reader.readLine() // Skip header
                    reader.readLines()
                } ?: emptyList()

                for (line in lines) {
                    try {
                        val cols = parseCsvLine(line)
                        if (cols.size >= 9) {
                            foodLogDao.insert(
                                FoodLog(
                                    date = cols[0],
                                    mealType = MealType.valueOf(cols[1]),
                                    customName = cols[2],
                                    amountG = cols[3].toFloatOrNull() ?: 0f,
                                    calories = cols[4].toFloatOrNull() ?: 0f,
                                    protein = cols[5].toFloatOrNull() ?: 0f,
                                    carbs = cols[6].toFloatOrNull() ?: 0f,
                                    fat = cols[7].toFloatOrNull() ?: 0f,
                                    fiber = cols[8].toFloatOrNull() ?: 0f,
                                    source = cols.getOrElse(9) { "csv_import" }
                                )
                            )
                            imported++
                        }
                    } catch (_: Exception) { /* Skip invalid lines */ }
                }
            } catch (_: Exception) { }
            imported
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false

        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(current.toString().trim())
                    current = StringBuilder()
                }
                else -> current.append(char)
            }
        }
        result.add(current.toString().trim())
        return result
    }
}
