package hr.algebra.androidfinal.service.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import hr.algebra.androidfinal.CalorieApp
import hr.algebra.androidfinal.service.receiver.ReminderReceiver
import hr.algebra.androidfinal.util.Constants
import java.util.Calendar

/**
 * I6 minimal — AlarmManager + PendingIntent scheduling.
 *
 * PendingIntent #1 — alarm PendingIntent:
 *   getBroadcast() targeting ReminderReceiver, used with AlarmManager.setInexactRepeating().
 *
 * Why setInexactRepeating (not setExact / setExactAndAllowWhileIdle)?
 *   - setExact / setExactAndAllowWhileIdle requires SCHEDULE_EXACT_ALARM permission on API 31+,
 *     which triggers an extra runtime approval flow (and may be revoked by the user).
 *   - A "have you logged food today?" reminder does not need precise timing; firing anywhere
 *     within a one-hour window around 13:00 is perfectly acceptable.
 *   - Mention this trade-off at defense (I6 — permission minimization principle).
 *
 * Survival: AlarmManager alarms are cleared on device reboot. BootReceiver re-arms
 * the alarm after every BOOT_COMPLETED broadcast.
 */
object AlarmScheduler {

    /**
     * Schedules (or reschedules) the daily reminder.
     * Safe to call multiple times — AlarmManager replaces the existing PendingIntent
     * when the same request code and FLAG_UPDATE_CURRENT are used.
     */
    fun schedule(context: Context) {
        val prefs  = CalorieApp.prefs
        val triggerMs = nextTriggerMs(prefs.reminderHour, prefs.reminderMinute)

        val pendingIntent = buildBroadcastPi(context, false) ?: return
        val alarmManager  = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // RTC_WAKEUP: wakes the CPU if sleeping; fires even when screen is off.
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerMs,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    /** Cancels the scheduled alarm (e.g., user disables reminders in Settings). */
    fun cancel(context: Context) {
        val pendingIntent = buildBroadcastPi(context, noCreate = true) ?: return
        val alarmManager  = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }

    // ─────────────────────────────────────────────────────────────────────────

    private fun buildBroadcastPi(context: Context, noCreate: Boolean): PendingIntent? {
        val flags = PendingIntent.FLAG_IMMUTABLE or
                if (noCreate) PendingIntent.FLAG_NO_CREATE
                else          PendingIntent.FLAG_UPDATE_CURRENT
        return PendingIntent.getBroadcast(
            context,
            Constants.RC_REMINDER_ALARM,
            Intent(context, ReminderReceiver::class.java),
            flags
        )
    }

    private fun nextTriggerMs(hour: Int, minute: Int): Long {
        val now    = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE,      minute)
            set(Calendar.SECOND,      0)
            set(Calendar.MILLISECOND, 0)
        }
        // If the target time has already passed today, schedule for tomorrow.
        if (!target.after(now)) target.add(Calendar.DAY_OF_YEAR, 1)
        return target.timeInMillis
    }
}