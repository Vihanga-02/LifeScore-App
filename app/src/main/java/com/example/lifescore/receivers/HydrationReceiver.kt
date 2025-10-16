package com.example.lifescore.receivers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.lifescore.utils.NotificationHelper

/**
 * Broadcast receiver for hydration reminders.
 * Shows the notification and reschedules the next exact alarm reliably.
 */
class HydrationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_HYDRATION_REMINDER -> {
                // 1. Show the notification
                val notificationHelper = NotificationHelper(context)
                notificationHelper.showHydrationReminder()

                // 2. Reschedule the next alarm based on the interval passed in the intent
                val intervalMillis = intent.getLongExtra(EXTRA_INTERVAL_MILLIS, 0L)

                if (intervalMillis > 0) {
                    scheduleNextAlarm(context, intervalMillis)
                }
            }
        }
    }

    /**
     * Schedules the next exact alarm using chaining.
     */
    private fun scheduleNextAlarm(context: Context, intervalMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // --- FIX: Add check for exact alarm permission on API 31+ ---
        // If permission is revoked (or not granted), stop the chain.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            return
        }
        // --- END FIX ---

        // Create the intent for the next reminder
        val intent = Intent(context, HydrationReceiver::class.java).apply {
            action = ACTION_HYDRATION_REMINDER
            // CRITICAL: Pass the interval again for the next recurrence
            putExtra(EXTRA_INTERVAL_MILLIS, intervalMillis)
        }

        // Use a unique request code (0 in this case, but should ideally be dynamic for multiple alarms)
        val pendingIntent = PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nextTriggerTime = System.currentTimeMillis() + intervalMillis

        // Use setExactAndAllowWhileIdle() for reliable scheduling, even in Doze Mode (M and above)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextTriggerTime,
                pendingIntent
            )
        } else {
            // Fallback for older APIs (Pre-M)
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                nextTriggerTime,
                pendingIntent
            )
        }
    }

    companion object {
        const val ACTION_HYDRATION_REMINDER = "com.yourpackage.lifescore.HYDRATION_REMINDER"
        const val EXTRA_INTERVAL_MILLIS = "com.yourpackage.lifescore.INTERVAL_MILLIS"
    }
}
