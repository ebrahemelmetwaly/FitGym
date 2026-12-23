package com.example.fitgym.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Calendar

/**
 * Workout-day reminders + rest-finished notifications for FitGym v3.
 *
 * Day numbering used everywhere in this file is the same one stored in
 * UserSettings.reminderDays: Calendar.DAY_OF_WEEK values, i.e.
 * 1 = Sunday, 2 = Monday, 3 = Tuesday, 4 = Wednesday, 5 = Thursday,
 * 6 = Friday, 7 = Saturday. Callers can pass settings.reminderDays as-is.
 *
 * How it works:
 * - [scheduleWorkoutReminders] persists the configuration in its own
 *   SharedPreferences file and arms ONE alarm for the next occurrence.
 * - [WorkoutReminderReceiver] shows the notification when the alarm fires,
 *   then re-arms the following occurrence from the persisted configuration.
 * - [ReminderBootReceiver] re-arms the alarm after a device reboot
 *   (alarms do not survive reboot).
 * - Exact alarms are used when the platform allows them
 *   (AlarmManager.canScheduleExactAlarms on Android 12+); otherwise it falls
 *   back to an inexact setAndAllowWhileIdle alarm, which Android may deliver
 *   a few minutes late. A SecurityException from the exact call is also
 *   caught and downgraded the same way.
 *
 * AndroidManifest declares the required permissions (POST_NOTIFICATIONS,
 * SCHEDULE_EXACT_ALARM, RECEIVE_BOOT_COMPLETED, VIBRATE) and both receivers
 * (.util.WorkoutReminderReceiver exported=false, .util.ReminderBootReceiver
 * exported=true with the BOOT_COMPLETED filter). USE_EXACT_ALARM is
 * intentionally NOT used: Google Play restricts it to alarm-clock/calendar
 * apps, so the inexact fallback above is the normal path on Android 14+
 * unless the user grants "Alarms & reminders" in system settings.
 */
object WorkoutReminders {

    const val CHANNEL_ID_REMINDERS = "workout_reminders"
    const val CHANNEL_ID_REST = "rest_timer"

    private const val ACTION_WORKOUT_REMINDER =
        "com.example.fitgym.action.WORKOUT_REMINDER"

    private const val REQUEST_CODE_REMINDER = 4201
    private const val NOTIFICATION_ID_REMINDER = 4201
    private const val NOTIFICATION_ID_REST = 4202

    private const val PREFS_NAME = "fitgym_reminders"
    private const val KEY_ENABLED = "reminder_enabled"
    private const val KEY_DAYS = "reminder_days_csv"
    private const val KEY_HOUR = "reminder_hour"
    private const val KEY_MINUTE = "reminder_minute"

    /** Creates the notification channels (no-op before Android 8.0). Safe to call repeatedly. */
    fun ensureNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val reminders = NotificationChannel(
            CHANNEL_ID_REMINDERS,
            "تذكير التمرين",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تنبيه في أيام التمرين اللي اخترتها"
        }
        val rest = NotificationChannel(
            CHANNEL_ID_REST,
            "انتهاء الراحة",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تنبيه لما مؤقّت الراحة يخلص"
        }
        manager.createNotificationChannels(listOf(reminders, rest))
    }

    /**
     * Persists the reminder configuration and (re)arms the next alarm.
     * Passing enabled=false or an empty [days] set cancels any pending alarm.
     *
     * @param days Calendar.DAY_OF_WEEK values: 1=Sunday .. 7=Saturday.
     * @return epoch millis of the next scheduled reminder, or null if none.
     */
    fun scheduleWorkoutReminders(
        context: Context,
        enabled: Boolean,
        days: Set<Int>,
        hour: Int,
        minute: Int
    ): Long? {
        val appContext = context.applicationContext
        val validDays = days.filter { it in 1..7 }.toSet()
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)

        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .putString(KEY_DAYS, validDays.sorted().joinToString(","))
            .putInt(KEY_HOUR, safeHour)
            .putInt(KEY_MINUTE, safeMinute)
            .apply()

        val alarmManager =
            appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                ?: return null
        val pendingIntent = reminderPendingIntent(appContext)

        if (!enabled || validDays.isEmpty()) {
            alarmManager.cancel(pendingIntent)
            return null
        }

        val nextMillis = nextReminderMillis(validDays, safeHour, safeMinute)
            ?: run {
                alarmManager.cancel(pendingIntent)
                return null
            }

        ensureNotificationChannels(appContext)
        armAlarm(alarmManager, nextMillis, pendingIntent)
        return nextMillis
    }

    /**
     * Cancels the pending reminder alarm and marks reminders disabled in
     * storage, keeping the stored days/time so re-enabling restores them.
     */
    fun cancelWorkoutReminders(context: Context) {
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val days = storedDays(prefs)
        scheduleWorkoutReminders(
            context = context,
            enabled = false,
            days = days,
            hour = prefs.getInt(KEY_HOUR, 18),
            minute = prefs.getInt(KEY_MINUTE, 0)
        )
    }

    /**
     * Re-arms the alarm from the persisted configuration.
     * Called by the receivers after firing and after reboot.
     */
    fun rescheduleFromStorage(context: Context): Long? {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(KEY_ENABLED, false)
        val days = storedDays(prefs)
        val hour = prefs.getInt(KEY_HOUR, 18)
        val minute = prefs.getInt(KEY_MINUTE, 0)
        return scheduleWorkoutReminders(appContext, enabled, days, hour, minute)
    }

    /**
     * Pure calculation of the next occurrence strictly after [nowMillis].
     * @param days Calendar.DAY_OF_WEEK values: 1=Sunday .. 7=Saturday.
     */
    fun nextReminderMillis(
        days: Set<Int>,
        hour: Int,
        minute: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        val validDays = days.filter { it in 1..7 }.toSet()
        if (validDays.isEmpty()) return null

        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // At most 8 probes: today (if still ahead) through the same day next week.
        repeat(8) {
            if (calendar.get(Calendar.DAY_OF_WEEK) in validDays &&
                calendar.timeInMillis > nowMillis
            ) {
                return calendar.timeInMillis
            }
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return null
    }

    /** Shows the "rest is over" notification immediately. */
    fun showRestFinishedNotification(context: Context) {
        val appContext = context.applicationContext
        ensureNotificationChannels(appContext)
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID_REST)
            .setSmallIcon(smallIconRes(appContext))
            .setContentTitle("الراحة خلصت ⏰")
            .setContentText("يلا على المجموعة اللي بعدها 💪")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(launchAppPendingIntent(appContext, REQUEST_CODE_REMINDER + 1))
            .setAutoCancel(true)
            .build()
        notifyIfAllowed(appContext, NOTIFICATION_ID_REST, notification)
    }

    /** Shows the workout-day reminder notification. Called by [WorkoutReminderReceiver]. */
    internal fun showWorkoutReminderNotification(context: Context) {
        val appContext = context.applicationContext
        ensureNotificationChannels(appContext)
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID_REMINDERS)
            .setSmallIcon(smallIconRes(appContext))
            .setContentTitle("وقت التمرين 🏋️")
            .setContentText("النهارده يوم تمرينك في FitGym. يلا نبدأ!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(launchAppPendingIntent(appContext, REQUEST_CODE_REMINDER + 2))
            .setAutoCancel(true)
            .build()
        notifyIfAllowed(appContext, NOTIFICATION_ID_REMINDER, notification)
    }

    // -- internals -----------------------------------------------------------

    private fun storedDays(prefs: SharedPreferences): Set<Int> =
        prefs.getString(KEY_DAYS, "")
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.filter { it in 1..7 }
            ?.toSet()
            ?: emptySet()

    private fun armAlarm(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        if (canExact) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
                return
            } catch (_: SecurityException) {
                // Exact-alarm permission was revoked between check and call:
                // fall through to the inexact alarm below.
            }
        }
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    private fun reminderPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WorkoutReminderReceiver::class.java)
            .setAction(ACTION_WORKOUT_REMINDER)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_REMINDER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun launchAppPendingIntent(context: Context, requestCode: Int): PendingIntent? {
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            ?: return null
        return PendingIntent.getActivity(
            context,
            requestCode,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun smallIconRes(context: Context): Int {
        val appIcon = context.applicationInfo.icon
        return if (appIcon != 0) appIcon else android.R.drawable.ic_dialog_info
    }

    private fun notifyIfAllowed(
        context: Context,
        notificationId: Int,
        notification: android.app.Notification
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Permission not granted: silently skip. The alarm chain still
            // reschedules, so reminders start working once it is granted.
            return
        }
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked between the check above and posting.
        }
    }

}

/**
 * Fires when a workout-day alarm triggers: shows the notification, then
 * re-arms the next occurrence. Declared in AndroidManifest (exported=false).
 */
class WorkoutReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        WorkoutReminders.showWorkoutReminderNotification(context)
        WorkoutReminders.rescheduleFromStorage(context)
    }
}

/**
 * Re-arms the reminder alarm after reboot. Declared in AndroidManifest
 * with the BOOT_COMPLETED intent-filter.
 */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            WorkoutReminders.rescheduleFromStorage(context)
        }
    }
}
