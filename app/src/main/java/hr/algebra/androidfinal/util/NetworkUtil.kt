package hr.algebra.androidfinal.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

object NetworkUtil {

    /**
     * Returns true when the active network has both INTERNET and VALIDATED
     * capabilities (I6 — ConnectivityManager system-service usage).
     *
     * VALIDATED means Android has confirmed the network actually reaches the
     * internet (not just a captive portal), making it safer than checking
     * isConnected() alone.
     */
    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps    = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
               caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}