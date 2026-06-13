package hr.algebra.androidfinal.ui.settings

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import hr.algebra.androidfinal.CalorieApp
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.data.local.CalorieDbHelper
import hr.algebra.androidfinal.data.local.dao.UserDao
import hr.algebra.androidfinal.data.provider.FoodLogContract
import hr.algebra.androidfinal.service.notify.AlarmScheduler
import hr.algebra.androidfinal.ui.onboarding.OnboardingActivity
import java.util.concurrent.Executors

/**
 * I3 minimal — Settings screen (PreferenceFragmentCompat host).
 * I4 minimal — dynamic SharedPreferences.
 *
 * "Dynamic" contrast with PrefsManager (static):
 *   PrefsManager uses a fixed set of typed properties backed by compile-time
 *   constant keys from Constants.kt — the app controls every read/write explicitly.
 *   This fragment uses PreferenceManager.getDefaultSharedPreferences() with keys
 *   defined in res/xml/preferences.xml — the preference framework manages the
 *   read/write lifecycle; keys are string literals in XML, not in Kotlin.
 *   Both write to SharedPreferences; the structural difference is who owns the keys.
 */
class SettingsFragment : PreferenceFragmentCompat(),
    SharedPreferences.OnSharedPreferenceChangeListener {

    private val executor = Executors.newSingleThreadExecutor()

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)

        // Wire the "Clear All Data" preference to a confirmation dialog.
        // No XML handler for this — it requires custom logic (confirmation + navigation).
        findPreference<Preference>(PREF_CLEAR_DATA)?.setOnPreferenceClickListener {
            showClearDataDialog()
            true
        }
    }

    override fun onResume() {
        super.onResume()
        preferenceScreen.sharedPreferences
            ?.registerOnSharedPreferenceChangeListener(this)
    }

    override fun onPause() {
        super.onPause()
        preferenceScreen.sharedPreferences
            ?.unregisterOnSharedPreferenceChangeListener(this)
    }

    // ── OnSharedPreferenceChangeListener (I4 dynamic demonstration) ───────────

    /**
     * Called whenever a preference value changes (user interaction or programmatic).
     * This is the reactive half of "dynamic SharedPreferences" — the app responds
     * immediately to key changes without polling.
     */
    override fun onSharedPreferenceChanged(prefs: SharedPreferences, key: String?) {
        when (key) {
            PREF_THEME            -> applyTheme(prefs)
            PREF_REMINDER_ENABLED,
            PREF_REMINDER_HOUR    -> rescheduleReminder(prefs)
        }
    }

    // ── Theme ─────────────────────────────────────────────────────────────────

    private fun applyTheme(prefs: SharedPreferences) {
        val mode = when (prefs.getString(PREF_THEME, "system")) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark"  -> AppCompatDelegate.MODE_NIGHT_YES
            else    -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        // Mirror into PrefsManager so CalorieApp.applyNightMode() works on next launch.
        CalorieApp.prefs.nightMode = mode
        // Apply immediately — recreates all activities for the new theme.
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    // ── Reminder ──────────────────────────────────────────────────────────────

    private fun rescheduleReminder(prefs: SharedPreferences) {
        val enabled = prefs.getBoolean(PREF_REMINDER_ENABLED, true)
        if (enabled) {
            val hour = prefs.getString(PREF_REMINDER_HOUR, "13")?.toIntOrNull()
                ?: CalorieApp.prefs.reminderHour
            // Mirror into PrefsManager so AlarmScheduler and BootReceiver read consistently.
            CalorieApp.prefs.reminderHour = hour
            AlarmScheduler.schedule(requireContext())
        } else {
            AlarmScheduler.cancel(requireContext())
        }
    }

    // ── Clear all data ────────────────────────────────────────────────────────

    private fun showClearDataDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.dialog_clear_data_title)
            .setMessage(R.string.dialog_clear_data_message)
            .setPositiveButton(R.string.btn_confirm) { _, _ -> clearAllData() }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    /**
     * Wipes all food logs (via ContentResolver → ContentProvider → FoodLogDao)
     * and the user row (direct DAO call — no ContentProvider for User), then
     * clears static prefs and navigates to onboarding on the main thread.
     */
    private fun clearAllData() {
        val appContext = requireContext().applicationContext
        executor.execute {
            // Food logs go through the provider so the ContentObserver fires and LiveData clears.
            appContext.contentResolver.delete(FoodLogContract.CONTENT_URI, null, null)
            // User has no ContentProvider; hit the DAO directly.
            val userId = CalorieApp.prefs.userId
            if (userId != -1L) {
                val db = CalorieDbHelper.getInstance(appContext).writableDatabase
                UserDao(db).delete(userId)
            }
            Handler(Looper.getMainLooper()).post {
                CalorieApp.prefs.clearUserData()
                AlarmScheduler.cancel(appContext)
                val intent = Intent(appContext, OnboardingActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
        }
    }

    // ── Constants ─────────────────────────────────────────────────────────────

    companion object {
        const val PREF_THEME            = "pref_theme"
        const val PREF_REMINDER_ENABLED = "pref_reminder_enabled"
        const val PREF_REMINDER_HOUR    = "pref_reminder_hour"
        const val PREF_CLEAR_DATA       = "pref_clear_data"
    }
}