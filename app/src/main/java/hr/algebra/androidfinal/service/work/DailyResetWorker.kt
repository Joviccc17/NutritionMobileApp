package hr.algebra.androidfinal.service.work

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import hr.algebra.androidfinal.CalorieApp
import hr.algebra.androidfinal.service.notify.AlarmScheduler

/**
 * I5 minimal — WorkManager Worker.
 *
 * Scheduled as a PeriodicWorkRequest in CalorieApp (period ≥ 15 min, WorkManager minimum).
 * In production the period would be 24 hours; set to 15 min during testing to verify it fires.
 *
 * Uses Worker (synchronous, runs on WorkManager's background thread) rather than
 * CoroutineWorker — no coroutines anywhere in this project (I5 defense talking point:
 * "We chose the threading model that best matches the mechanism we're demonstrating for
 * each category: Handler/Looper for network, Worker for background jobs").
 *
 * Responsibilities:
 *   - Re-arm the reminder alarm so it reflects any user-changed reminder time
 *     (setInexactRepeating self-repeats, but if the hour was changed the new alarm
 *     won't take effect until a manual re-schedule).
 *
 * doWork() must return within 10 minutes; AlarmScheduler.schedule() returns immediately.
 */
class DailyResetWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        if (CalorieApp.prefs.isOnboarded) {
            AlarmScheduler.schedule(applicationContext)
        }
        return Result.success()
    }
}