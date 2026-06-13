package hr.algebra.androidfinal.service.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import hr.algebra.androidfinal.CalorieApp
import hr.algebra.androidfinal.service.notify.AlarmScheduler

/**
 * I5 minimal — BroadcastReceiver for a system broadcast (BOOT_COMPLETED).
 *
 * AlarmManager alarms do not persist across device reboots. This receiver re-arms
 * the reminder alarm each time the device boots — provided the user has completed
 * onboarding (no alarm is needed before any user data exists).
 *
 * android:exported="true" in the manifest is REQUIRED here because BOOT_COMPLETED
 * is a system-level broadcast sent by the OS (not by this app). Only exported receivers
 * can receive broadcasts from other processes. Contrast this with ReminderReceiver
 * (exported=false) which only ever receives intents from this app's own AlarmManager
 * PendingIntent — this distinction is the I6 "exported flag" defense talking point.
 *
 * RECEIVE_BOOT_COMPLETED permission in the manifest is also required — it is a normal
 * (install-time) permission, not a dangerous one, so no runtime request is needed.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (CalorieApp.prefs.isOnboarded) {
            AlarmScheduler.schedule(context)
        }
    }
}