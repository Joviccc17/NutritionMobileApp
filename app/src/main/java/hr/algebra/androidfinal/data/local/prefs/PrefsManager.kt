package hr.algebra.androidfinal.data.local.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import hr.algebra.androidfinal.util.Constants

/**
 * Static SharedPreferences wrapper — fixed keys, app-controlled read/write.
 *
 * This is the "static" usage demonstrated for I4: keys are compile-time constants
 * defined in Constants.kt and each property has an explicit typed backing field.
 *
 * Contrast with Phase 12's PreferenceFragmentCompat, where keys are defined in
 * an XML preference screen and managed dynamically by the preference framework
 * (the "dynamic" usage).
 *
 * Initialized once in CalorieApp.onCreate() via CalorieApp.prefs; all other
 * components access it through CalorieApp.prefs (no DI framework needed for
 * a project of this scope).
 */
class PrefsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(Constants.APP_PREFS, Context.MODE_PRIVATE)

    // ── Onboarding / login state ──────────────────────────────────────────────

    /** Whether the user has completed the onboarding flow. */
    var isOnboarded: Boolean
        get() = prefs.get(Constants.KEY_IS_ONBOARDED, false)
        set(value) = prefs.put(Constants.KEY_IS_ONBOARDED, value)

    /** Row ID of the active user in the local SQLite database. -1 = no user. */
    var userId: Long
        get() = prefs.get(Constants.KEY_USER_ID, -1L)
        set(value) = prefs.put(Constants.KEY_USER_ID, value)

    // ── User profile quick-access (duplicated from DB for fast UI reads) ──────

    /** The user's display name, used in the greeting on the dashboard. */
    var userName: String
        get() = prefs.get(Constants.KEY_USER_NAME, "")
        set(value) = prefs.put(Constants.KEY_USER_NAME, value)

    /** Computed daily calorie target in kcal (Mifflin-St Jeor + TDEE + goal). */
    var dailyTargetKcal: Int
        get() = prefs.get(Constants.KEY_DAILY_TARGET_KCAL, 2000)
        set(value) = prefs.put(Constants.KEY_DAILY_TARGET_KCAL, value)

    // ── Notification / reminder ───────────────────────────────────────────────

    /** Hour of the day (0–23) at which the daily reminder alarm is scheduled. */
    var reminderHour: Int
        get() = prefs.get(Constants.KEY_REMINDER_HOUR, Constants.DEFAULT_REMINDER_HOUR)
        set(value) = prefs.put(Constants.KEY_REMINDER_HOUR, value)

    /** Minute of the hour for the reminder alarm. */
    var reminderMinute: Int
        get() = prefs.get(Constants.KEY_REMINDER_MINUTE, Constants.DEFAULT_REMINDER_MINUTE)
        set(value) = prefs.put(Constants.KEY_REMINDER_MINUTE, value)

    // ── Appearance ────────────────────────────────────────────────────────────

    /**
     * AppCompatDelegate night-mode constant stored as Int.
     * Values: MODE_NIGHT_FOLLOW_SYSTEM (-1), MODE_NIGHT_NO (1), MODE_NIGHT_YES (2).
     * Default: follow system setting.
     */
    var nightMode: Int
        get() = prefs.get(Constants.KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) = prefs.put(Constants.KEY_NIGHT_MODE, value)

    // ── Bulk operations ───────────────────────────────────────────────────────

    /**
     * Resets all user-specific preferences while retaining app-level settings
     * (e.g., theme). Called by the "Clear All Data" action in Settings.
     */
    fun clearUserData() {
        isOnboarded = false
        userId = -1L
        userName = ""
        dailyTargetKcal = 2000
        reminderHour = Constants.DEFAULT_REMINDER_HOUR
        reminderMinute = Constants.DEFAULT_REMINDER_MINUTE
    }
}
