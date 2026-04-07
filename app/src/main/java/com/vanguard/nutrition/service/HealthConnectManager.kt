package com.vanguard.nutrition.service

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HydrationRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.WeightRecord as HCWeightRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.vanguard.nutrition.data.database.WeightLogDao
import com.vanguard.nutrition.data.model.WeightLog
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local data class for weight records read from Health Connect.
 */
data class WeightRecord(
    val date: String,
    val weightKg: Float,
    val bodyFatPercent: Float?
)

@Singleton
class HealthConnectManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private var healthConnectClient: HealthConnectClient? = null

    private fun getClient(): HealthConnectClient? {
        if (healthConnectClient == null) {
            healthConnectClient = try {
                HealthConnectClient.getOrCreate(context)
            } catch (e: Exception) {
                null
            }
        }
        return healthConnectClient
    }

    /**
     * Check if Health Connect is available (installed) on this device.
     */
    suspend fun isAvailable(): Boolean {
        return try {
            val status = HealthConnectClient.getSdkStatus(context)
            status == HealthConnectClient.SDK_AVAILABLE
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Returns the set of Health Connect permissions required by this app.
     */
    suspend fun requestPermissions(): Set<String> {
        return setOf(
            HealthPermission.getReadPermission(HCWeightRecord::class),
            HealthPermission.getWritePermission(HCWeightRecord::class),
            HealthPermission.getReadPermission(HydrationRecord::class),
            HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class),
            HealthPermission.getReadPermission(StepsRecord::class)
        )
    }

    /**
     * Read recent weight records from Health Connect.
     * @param days Number of days to look back (default 7)
     * @return List of [WeightRecord] sorted by date descending, or empty if unavailable
     */
    suspend fun readWeight(days: Int = 7): List<WeightRecord> {
        val client = getClient() ?: return emptyList()

        return try {
            val now = Instant.now()
            val startTime = now.atZone(ZoneId.systemDefault())
                .minusDays(days.toLong())
                .toInstant()

            val request = ReadRecordsRequest(
                recordType = HCWeightRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, now)
            )

            val response = client.readRecords(request)

            response.records.map { record ->
                val date = record.time
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .format(dateFormatter)

                WeightRecord(
                    date = date,
                    weightKg = record.weight.inKilograms.toFloat(),
                    bodyFatPercent = null // Health Connect WeightRecord does not include body fat
                )
            }.sortedByDescending { it.date }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Read total water intake in milliliters for a given date.
     * @param date Date string in "yyyy-MM-dd" format
     * @return Total water intake in ml, or 0 if unavailable
     */
    suspend fun readWaterIntake(date: String): Int {
        val client = getClient() ?: return 0

        return try {
            val localDate = LocalDate.parse(date, dateFormatter)
            val zone = ZoneId.systemDefault()
            val startTime = localDate.atStartOfDay(zone).toInstant()
            val endTime = localDate.plusDays(1).atStartOfDay(zone).toInstant()

            val request = ReadRecordsRequest(
                recordType = HydrationRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )

            val response = client.readRecords(request)

            response.records.sumOf { record ->
                record.volume.inMilliliters.toLong()
            }.toInt()
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Read total active calories burned for a given date.
     * @param date Date string in "yyyy-MM-dd" format
     * @return Total calories burned, or 0 if unavailable
     */
    suspend fun readActiveCalories(date: String): Int {
        val client = getClient() ?: return 0

        return try {
            val localDate = LocalDate.parse(date, dateFormatter)
            val zone = ZoneId.systemDefault()
            val startTime = localDate.atStartOfDay(zone).toInstant()
            val endTime = localDate.plusDays(1).atStartOfDay(zone).toInstant()

            val request = ReadRecordsRequest(
                recordType = TotalCaloriesBurnedRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )

            val response = client.readRecords(request)

            response.records.sumOf { record ->
                record.energy.inKilocalories.toLong()
            }.toInt()
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Read total step count for a given date.
     * @param date Date string in "yyyy-MM-dd" format
     * @return Total steps, or 0 if unavailable
     */
    suspend fun readSteps(date: String): Int {
        val client = getClient() ?: return 0

        return try {
            val localDate = LocalDate.parse(date, dateFormatter)
            val zone = ZoneId.systemDefault()
            val startTime = localDate.atStartOfDay(zone).toInstant()
            val endTime = localDate.plusDays(1).atStartOfDay(zone).toInstant()

            val request = ReadRecordsRequest(
                recordType = StepsRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )

            val response = client.readRecords(request)

            response.records.sumOf { record ->
                record.count
            }.toInt()
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Write a weight record to Health Connect.
     * @param weightKg Weight in kilograms
     * @param bodyFatPercent Optional body fat percentage (not stored in HC WeightRecord)
     */
    suspend fun writeWeight(weightKg: Float, bodyFatPercent: Float?) {
        val client = getClient() ?: return

        try {
            val now = Instant.now()
            val zone = ZoneId.systemDefault()

            val record = HCWeightRecord(
                time = now,
                zoneOffset = zone.rules.getOffset(now),
                weight = androidx.health.connect.client.units.Mass.kilograms(weightKg.toDouble())
            )

            client.insertRecords(listOf(record))
        } catch (e: Exception) {
            // Silently fail — caller should handle via isAvailable() check
        }
    }

    /**
     * Sync weight data from Health Connect into the local Room database.
     * Reads the last 7 days and upserts records that don't already exist.
     * @param weightLogDao The Room DAO for weight logs
     */
    suspend fun syncWeightToApp(weightLogDao: WeightLogDao) {
        val records = readWeight(days = 7)
        if (records.isEmpty()) return

        try {
            for (record in records) {
                val existing = weightLogDao.getForDate(record.date)
                if (existing == null) {
                    weightLogDao.insert(
                        WeightLog(
                            date = record.date,
                            weightKg = record.weightKg,
                            bodyFatPercent = record.bodyFatPercent,
                            source = "health_connect"
                        )
                    )
                }
            }
        } catch (e: Exception) {
            // Sync failed — will retry on next sync attempt
        }
    }
}
