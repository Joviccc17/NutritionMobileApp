package hr.algebra.androidfinal.data.local.prefs

import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Typed generic getter. Uses the runtime type of [default] to dispatch to the
 * correct SharedPreferences read method, keeping call-sites clean and type-safe.
 *
 * Usage: val name = prefs.get(KEY_USER_NAME, "")
 */
@Suppress("UNCHECKED_CAST")
inline fun <reified T> SharedPreferences.get(key: String, default: T): T =
    when (default) {
        is Boolean -> getBoolean(key, default) as T
        is Int     -> getInt(key, default) as T
        is Long    -> getLong(key, default) as T
        is Float   -> getFloat(key, default) as T
        is String  -> (getString(key, default) ?: default) as T
        else       -> throw IllegalArgumentException("SharedPreferences.get: unsupported type ${T::class.simpleName}")
    }

/**
 * Typed generic setter. Dispatches to the correct SharedPreferences.Editor put
 * method and commits asynchronously via apply().
 *
 * Usage: prefs.put(KEY_USER_NAME, "Ana")
 */
@Suppress("UNCHECKED_CAST")
inline fun <reified T> SharedPreferences.put(key: String, value: T) {
    edit {
        when (value) {
            is Boolean -> putBoolean(key, value)
            is Int     -> putInt(key, value)
            is Long    -> putLong(key, value)
            is Float   -> putFloat(key, value)
            is String  -> putString(key, value)
            else       -> throw IllegalArgumentException("SharedPreferences.put: unsupported type ${T::class.simpleName}")
        }
    }
}

/** Removes a single key from the store. */
fun SharedPreferences.remove(key: String) = edit { remove(key) }

/** Wipes all stored values — used by the "Clear All Data" setting. */
fun SharedPreferences.clearAll() = edit { clear() }