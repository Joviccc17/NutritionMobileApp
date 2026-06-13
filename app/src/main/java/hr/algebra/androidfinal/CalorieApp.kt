package hr.algebra.androidfinal

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.appcompat.app.AppCompatDelegate
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import hr.algebra.androidfinal.data.local.prefs.PrefsManager
import hr.algebra.androidfinal.service.notify.AlarmScheduler
import hr.algebra.androidfinal.service.work.DailyResetWorker
import hr.algebra.androidfinal.util.Constants
import java.util.concurrent.TimeUnit

class CalorieApp : Application() {

    companion object {
        /**
         * App-wide SharedPreferences wrapper. Available to any component after
         * Application.onCreate() completes. Use CalorieApp.prefs everywhere
         * instead of instantiating PrefsManager per-call.
         */
        lateinit var prefs: PrefsManager
            private set
    }

    override fun onCreate() {
        super.onCreate()
        prefs = PrefsManager(this)
        applyNightMode()
        createNotificationChannels()
        scheduleBackgroundWork()
    }

    private fun applyNightMode() {
        AppCompatDelegate.setDefaultNightMode(prefs.nightMode)
    }

    private fun createNotificationChannels() {
        val reminderChannel = NotificationChannel(
            Constants.NOTIF_CHANNEL_REMINDERS,
            getString(R.string.notification_channel_reminders),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = getString(R.string.notification_channel_reminders_desc)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(reminderChannel)
    }

    /**
     * Kicks off recurring background work.
     *
     * WorkManager PeriodicWorkRequest (I5 minimal — Worker):
     *   Enqueued with KEEP policy so re-launches don't stack duplicate workers.
     *   Minimum period is 15 min (WorkManager constraint); production would use 1 day.
     *
     * AlarmManager (I6 minimal):
     *   Scheduled only after onboarding so no alarm fires before a user exists.
     *   BootReceiver re-arms this after every device reboot.
     */
    private fun scheduleBackgroundWork() {
        // WorkManager periodic worker
        val periodicWork = PeriodicWorkRequestBuilder<DailyResetWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            Constants.WORK_NAME_DAILY_RESET,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicWork
        )

        // AlarmManager reminder — only schedule when a user profile already exists
        if (prefs.isOnboarded) {
            AlarmScheduler.schedule(this)
        }
    }
}