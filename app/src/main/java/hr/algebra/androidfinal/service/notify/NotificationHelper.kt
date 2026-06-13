package hr.algebra.androidfinal.service.notify

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import hr.algebra.androidfinal.MainActivity
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.ui.addfood.AddFoodActivity
import hr.algebra.androidfinal.util.Constants
import hr.algebra.androidfinal.util.DateUtil

/**
 * I6 minimal — NotificationManager usage.
 *
 * Three PendingIntents in one notification (covers all three types the spec names):
 *
 *   PendingIntent #1 (alarm)   — getBroadcast() in AlarmScheduler → ReminderReceiver.
 *   PendingIntent #2 (activity)— getActivity() below → MainActivity (contentIntent:
 *                                fires when the user taps the notification banner).
 *   PendingIntent #3 (action)  — getActivity() below → AddFoodActivity (notification
 *                                action button: "Log Food" shortcut directly from the shade).
 *
 * FLAG_IMMUTABLE (required on API 31+): prevents other apps from modifying the embedded
 * Intent — part of the I6 security hardening discussion at defense.
 */
object NotificationHelper {

    fun showReminder(context: Context) {
        // Guard: on API 33+ POST_NOTIFICATIONS must be granted at runtime.
        // On 26–32 this block is never entered (isNotificationGranted returns true).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        // PendingIntent #2 — activity (content intent: tap notification → open MainActivity)
        val openMain = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            Constants.RC_NOTIFICATION_TAP,
            openMain,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // PendingIntent #3 — notification action (tap "Log Food" → open AddFoodActivity)
        val logFood = Intent(context, AddFoodActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra(AddFoodActivity.EXTRA_LOG_DATE, DateUtil.today())
        }
        val actionIntent = PendingIntent.getActivity(
            context,
            Constants.RC_NOTIF_ACTION_LOG,
            logFood,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, Constants.NOTIF_CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_reminder_title))
            .setContentText(context.getString(R.string.notification_reminder_text))
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_add, context.getString(R.string.btn_log_food), actionIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(Constants.NOTIF_ID_DAILY_REMINDER, notification)
    }
}