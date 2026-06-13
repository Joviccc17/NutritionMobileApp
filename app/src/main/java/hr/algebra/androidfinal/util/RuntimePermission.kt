package hr.algebra.androidfinal.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * I6 desired — the manifest-only vs runtime permission contrast in code.
 *
 * POST_NOTIFICATIONS (API 33 / TIRAMISU) is a *dangerous* permission:
 *   - Still declared in the manifest (required on all API levels).
 *   - But on API 33+ it must also be requested at runtime via
 *     registerForActivityResult(RequestPermission()), just like CAMERA or READ_CONTACTS.
 *   - On API 26–32 the grant is implicit at install; no runtime dialog ever appears.
 *
 * Compare with INTERNET / ACCESS_NETWORK_STATE / RECEIVE_BOOT_COMPLETED — all *normal*
 * (install-time) permissions that are never requested at runtime and never revocable by
 * the user after install. This distinction is the I6 defense talking point.
 */
object RuntimePermission {

    /**
     * Returns true if the app may post notifications.
     * Always true on API < 33 (implicitly granted by the manifest declaration).
     */
    fun isNotificationGranted(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
}