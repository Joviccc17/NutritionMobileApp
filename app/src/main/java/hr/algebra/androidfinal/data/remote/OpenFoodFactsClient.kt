package hr.algebra.androidfinal.data.remote

import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import hr.algebra.androidfinal.domain.model.FoodItem
import hr.algebra.androidfinal.util.Constants
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * I5 desired — the sole networking component in the app.
 *
 * Threading story (three objects, one pattern):
 *   1. HandlerThread("off-net")  — a background Thread that owns its own Looper.
 *      It sits idle until work is posted and never blocks the UI thread.
 *   2. bgHandler                 — a Handler whose Looper is the HandlerThread's.
 *      Posting a Runnable here runs it on the background thread.
 *   3. mainHandler               — a Handler whose Looper is the main Looper.
 *      Used only to post results back so that callers can safely touch Views.
 *
 * The HttpURLConnection call is synchronous and blocking — that is fine because
 * it runs entirely on the HandlerThread, never touching the main thread.
 *
 * Lifecycle: call quit() in ViewModel.onCleared() to stop the HandlerThread and
 * free its Looper.  Failing to do so leaks a Thread and its Looper.
 */
class OpenFoodFactsClient {

    private val handlerThread = HandlerThread("off-net").apply { start() }
    private val bgHandler     = Handler(handlerThread.looper)
    private val mainHandler   = Handler(Looper.getMainLooper())

    fun search(query: String, callback: (Result<List<FoodItem>>) -> Unit) {
        bgHandler.post {
            var connection: HttpURLConnection? = null
            try {
                connection = buildUrl(query).openConnection() as HttpURLConnection
                connection.connectTimeout = Constants.NETWORK_CONNECT_TIMEOUT_MS
                connection.readTimeout    = Constants.NETWORK_READ_TIMEOUT_MS
                connection.requestMethod  = "GET"

                val code = connection.responseCode
                if (code != HttpURLConnection.HTTP_OK) {
                    val errBody = connection.errorStream?.bufferedReader()?.readText() ?: ""
                    throw IOException("HTTP $code $errBody")
                }

                val body  = connection.inputStream.bufferedReader().readText()
                val items = FoodJsonParser.parse(body)

                mainHandler.post { callback(Result.success(items)) }

            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            } finally {
                connection?.disconnect()
            }
        }
    }

    /** Drops any pending search that has not yet started so stale queries don't race. */
    fun cancelPending() {
        bgHandler.removeCallbacksAndMessages(null)
    }

    /** Must be called when the owning ViewModel is cleared to stop the background thread. */
    fun quit() {
        handlerThread.quit()
    }

    private fun buildUrl(query: String): URL {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        return URL("${Constants.OFF_BASE_URL}?search_terms=$encoded&${Constants.OFF_SEARCH_QUERY_PARAMS}")
    }
}