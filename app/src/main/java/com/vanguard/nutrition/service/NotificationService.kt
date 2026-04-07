package com.vanguard.nutrition.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.vanguard.nutrition.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_ID = "vanguard_nutrition_reminders"
        const val CHANNEL_NAME = "VanguardNutrition"

        const val EXTRA_TITLE = "notification_title"
        const val EXTRA_MESSAGE = "notification_message"
        const val EXTRA_NOTIFICATION_ID = "notification_id"

        private const val REQUEST_MEAL_BASE = 1000
        private const val REQUEST_WATER = 2000
        private const val REQUEST_WEEKLY_REVIEW = 3000
    }

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Erinnerungen fuer Mahlzeiten, Wasser und Wochen-Reviews"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Schedule a meal reminder at a specific time.
     * @param mealType The type of meal (e.g. "Fruehstueck", "Mittagessen", "Abendessen")
     * @param time Time in "HH:mm" format
     */
    fun scheduleMealReminder(mealType: String, time: String) {
        val parts = time.split(":")
        if (parts.size != 2) return

        val hour = parts[0].toIntOrNull() ?: return
        val minute = parts[1].toIntOrNull() ?: return

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val title = "Mahlzeit-Erinnerung"
        val message = "Zeit fuer dein $mealType! Vergiss nicht zu loggen."
        val requestCode = REQUEST_MEAL_BASE + mealType.hashCode().and(0xFF)

        val pendingIntent = createAlarmPendingIntent(title, message, requestCode)

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } catch (e: SecurityException) {
            // Exact alarm permission not granted on Android 12+
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    /**
     * Schedule a repeating water reminder.
     * @param intervalHours Interval in hours between reminders (default 2)
     */
    fun scheduleWaterReminder(intervalHours: Int = 2) {
        val title = "Wasser trinken!"
        val message = "Bleib hydratisiert — trink ein Glas Wasser."
        val requestCode = REQUEST_WATER

        val pendingIntent = createAlarmPendingIntent(title, message, requestCode)

        val intervalMillis = intervalHours * 60L * 60L * 1000L
        val triggerAt = System.currentTimeMillis() + intervalMillis

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            intervalMillis,
            pendingIntent
        )
    }

    /**
     * Schedule a weekly review notification for every Sunday at 20:00.
     */
    fun scheduleWeeklyReview() {
        val title = "Wochen-Review"
        val message = "Schau dir deine Woche an und plane die naechste!"
        val requestCode = REQUEST_WEEKLY_REVIEW

        val calendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.WEEK_OF_YEAR, 1)
            }
        }

        val pendingIntent = createAlarmPendingIntent(title, message, requestCode)

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY * 7,
            pendingIntent
        )
    }

    /**
     * Cancel all scheduled alarm reminders.
     */
    fun cancelAll() {
        // Cancel water reminder
        val waterIntent = createAlarmPendingIntent("", "", REQUEST_WATER)
        alarmManager.cancel(waterIntent)

        // Cancel weekly review
        val weeklyIntent = createAlarmPendingIntent("", "", REQUEST_WEEKLY_REVIEW)
        alarmManager.cancel(weeklyIntent)

        // Cancel meal reminders for common meal types
        val mealTypes = listOf(
            "Fruehstueck", "Mittagessen", "Abendessen",
            "Snack", "Pre-Workout", "Post-Workout"
        )
        for (mealType in mealTypes) {
            val requestCode = REQUEST_MEAL_BASE + mealType.hashCode().and(0xFF)
            val intent = createAlarmPendingIntent("", "", requestCode)
            alarmManager.cancel(intent)
        }

        notificationManager.cancelAll()
    }

    internal fun showNotification(title: String, message: String, notificationId: Int) {
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    private fun createAlarmPendingIntent(
        title: String,
        message: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, NutritionReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_NOTIFICATION_ID, requestCode)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

/**
 * BroadcastReceiver that handles scheduled alarm intents
 * and shows the corresponding notification.
 */
class NutritionReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(NotificationService.EXTRA_TITLE) ?: return
        val message = intent.getStringExtra(NotificationService.EXTRA_MESSAGE) ?: return
        val notificationId = intent.getIntExtra(NotificationService.EXTRA_NOTIFICATION_ID, 0)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Ensure channel exists (receiver may be triggered after reboot)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = notificationManager.getNotificationChannel(NotificationService.CHANNEL_ID)
            if (channel == null) {
                val newChannel = NotificationChannel(
                    NotificationService.CHANNEL_ID,
                    NotificationService.CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                )
                notificationManager.createNotificationChannel(newChannel)
            }
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NotificationService.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}
