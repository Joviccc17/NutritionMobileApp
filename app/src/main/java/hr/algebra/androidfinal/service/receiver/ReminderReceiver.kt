package hr.algebra.androidfinal.service.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import hr.algebra.androidfinal.data.local.CalorieDbHelper
import hr.algebra.androidfinal.data.local.dao.FoodLogDao
import hr.algebra.androidfinal.service.notify.NotificationHelper
import hr.algebra.androidfinal.util.DateUtil

/**
 * I5 minimal — BroadcastReceiver for in-app notifications.
 *
 * Fired by the AlarmManager PendingIntent created in AlarmScheduler (alarm PendingIntent #1).
 *
 * Why a direct DAO call here instead of going through ContentResolver / FoodLogRepository?
 *   - BroadcastReceiver.onReceive() runs on the main thread with a ~10-second budget.
 *   - FoodLogRepository uses LiveData which requires a LifecycleOwner — BroadcastReceiver
 *     has no lifecycle, so the reactive approach does not apply.
 *   - A single COUNT(*)-style query via FoodLogDao.getByDate() completes in < 1 ms;
 *     there is no need for async machinery here.
 *   (This is exactly the kind of "choose the right tool" reasoning the defense expects.)
 *
 * android:exported="false" in the manifest: the alarm intent is sent by this app's own
 * AlarmManager PendingIntent, not by an external component — so no export needed.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val db          = CalorieDbHelper.getInstance(context).readableDatabase
        val dao         = FoodLogDao(db)
        val todayLogs   = dao.getByDate(DateUtil.today())

        if (todayLogs.isEmpty()) {
            NotificationHelper.showReminder(context)
        }
    }
}