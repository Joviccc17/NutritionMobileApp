package hr.algebra.androidfinal.util

object Constants {

    // SharedPreferences file name
    const val APP_PREFS = "calorie_tracker_prefs"

    // SharedPreferences keys
    const val KEY_IS_ONBOARDED = "is_onboarded"
    const val KEY_USER_ID = "user_id"
    const val KEY_DAILY_TARGET_KCAL = "daily_target_kcal"
    const val KEY_USER_NAME = "user_name"
    const val KEY_REMINDER_HOUR = "reminder_hour"
    const val KEY_REMINDER_MINUTE = "reminder_minute"
    const val KEY_NIGHT_MODE = "night_mode"

    // Notification
    const val NOTIF_CHANNEL_REMINDERS = "reminders"
    const val NOTIF_ID_DAILY_REMINDER = 1001

    // PendingIntent request codes
    const val RC_ADD_FOOD               = 1000
    const val RC_REMINDER_ALARM         = 2001
    const val RC_BOOT_ALARM_RESCHEDULE  = 2002
    const val RC_NOTIFICATION_TAP       = 3001  // PendingIntent #2 — activity (content intent)
    const val RC_NOTIF_ACTION_LOG       = 3002  // PendingIntent #3 — notification action button

    // WorkManager work names
    const val WORK_NAME_DAILY_RESET = "daily_reset"

    // Network
    const val OFF_BASE_URL = "https://world.openfoodfacts.org/cgi/search.pl"
    const val OFF_SEARCH_QUERY_PARAMS = "search_simple=1&action=process&json=1&page_size=20"
    const val NETWORK_CONNECT_TIMEOUT_MS = 10_000
    const val NETWORK_READ_TIMEOUT_MS = 15_000

    // Defaults
    const val DEFAULT_REMINDER_HOUR = 13
    const val DEFAULT_REMINDER_MINUTE = 0

    // Database
    const val DB_NAME = "calorie_tracker.db"
    const val DB_VERSION = 1

    // Content provider authority
    const val PROVIDER_AUTHORITY = "hr.algebra.androidfinal.provider"

    // Date/time formats
    const val LOG_DATE_FORMAT = "yyyy-MM-dd"
    const val TIME_DISPLAY_FORMAT = "HH:mm"
}