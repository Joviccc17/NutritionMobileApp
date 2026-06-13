package hr.algebra.androidfinal.data.repository

import android.content.ContentValues
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import hr.algebra.androidfinal.data.provider.FoodLogContract
import hr.algebra.androidfinal.domain.model.FoodLogEntry
import hr.algebra.androidfinal.domain.model.MacroTotals
import hr.algebra.androidfinal.util.DateUtil
import java.util.concurrent.Executors

/**
 * ContentResolver-based client for FoodLog.
 *
 * All reads/writes go through the ContentProvider, never touching SQLite
 * directly — this is the I4-desired ContentResolver / ContentProvider split.
 *
 * A ContentObserver on the foodlog URI keeps todayLog up-to-date whenever
 * another component (AddFoodActivity, DailyResetWorker, adb shell content)
 * mutates the data.
 */
class FoodLogRepository(private val context: Context) {

    private val resolver = context.contentResolver
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _todayLog = MutableLiveData<List<FoodLogEntry>>(emptyList())
    val todayLog: LiveData<List<FoodLogEntry>> get() = _todayLog

    val todayTotals: LiveData<MacroTotals> = MediatorLiveData<MacroTotals>().apply {
        addSource(_todayLog) { value = MacroTotals.from(it) }
    }

    private val observer = object : ContentObserver(mainHandler) {
        override fun onChange(selfChange: Boolean) {
            refreshToday()
        }
    }

    init {
        resolver.registerContentObserver(FoodLogContract.CONTENT_URI, true, observer)
        refreshToday()
    }

    fun refreshToday() {
        executor.execute {
            val entries = queryByDate(DateUtil.today())
            _todayLog.postValue(entries)
        }
    }

    fun insert(entry: FoodLogEntry, onComplete: ((Long) -> Unit)? = null) {
        executor.execute {
            val values = entry.toContentValues()
            val uri = resolver.insert(FoodLogContract.CONTENT_URI, values)
            val id  = uri?.lastPathSegment?.toLongOrNull() ?: -1L
            onComplete?.let { mainHandler.post { it(id) } }
        }
    }

    fun delete(id: Long, onComplete: (() -> Unit)? = null) {
        executor.execute {
            val uri = android.content.ContentUris.withAppendedId(FoodLogContract.CONTENT_URI, id)
            resolver.delete(uri, null, null)
            onComplete?.let { mainHandler.post { it() } }
        }
    }

    fun getByDate(logDate: String, onResult: (List<FoodLogEntry>) -> Unit) {
        executor.execute {
            val result = queryByDate(logDate)
            mainHandler.post { onResult(result) }
        }
    }

    /**
     * Returns every food-log entry sorted by date DESC then time ASC — used by
     * HistoryFragment to display a full chronological record.
     */
    fun getAllSortedByDate(onResult: (List<FoodLogEntry>) -> Unit) {
        executor.execute {
            val cursor = resolver.query(
                FoodLogContract.CONTENT_URI,
                null, null, null,
                "${FoodLogContract.COL_LOG_DATE} DESC, ${FoodLogContract.COL_LOGGED_AT} ASC"
            )
            val entries = cursor?.use { c ->
                buildList {
                    while (c.moveToNext()) add(c.toFoodLogEntry())
                }
            } ?: emptyList()
            mainHandler.post { onResult(entries) }
        }
    }

    fun release() {
        resolver.unregisterContentObserver(observer)
    }

    private fun queryByDate(logDate: String): List<FoodLogEntry> {
        val cursor = resolver.query(
            FoodLogContract.CONTENT_URI,
            null,
            "${FoodLogContract.COL_LOG_DATE} = ?",
            arrayOf(logDate),
            "${FoodLogContract.COL_LOGGED_AT} ASC"
        ) ?: return emptyList()
        return cursor.use { c ->
            buildList { while (c.moveToNext()) add(c.toFoodLogEntry()) }
        }
    }

    private fun android.database.Cursor.toFoodLogEntry() = FoodLogEntry(
        id            = getLong(getColumnIndexOrThrow(FoodLogContract.COL_ID)),
        foodItemId    = getLong(getColumnIndexOrThrow(FoodLogContract.COL_FOOD_ITEM_ID)),
        nameSnapshot  = getString(getColumnIndexOrThrow(FoodLogContract.COL_NAME_SNAPSHOT)),
        kcal          = getInt(getColumnIndexOrThrow(FoodLogContract.COL_KCAL)),
        proteinG      = getInt(getColumnIndexOrThrow(FoodLogContract.COL_PROTEIN_G)),
        carbsG        = getInt(getColumnIndexOrThrow(FoodLogContract.COL_CARBS_G)),
        fatG          = getInt(getColumnIndexOrThrow(FoodLogContract.COL_FAT_G)),
        loggedAtEpoch = getLong(getColumnIndexOrThrow(FoodLogContract.COL_LOGGED_AT)),
        logDate       = getString(getColumnIndexOrThrow(FoodLogContract.COL_LOG_DATE))
    )

    private fun FoodLogEntry.toContentValues() = ContentValues().apply {
        put(FoodLogContract.COL_FOOD_ITEM_ID,  if (foodItemId == 0L) null else foodItemId)
        put(FoodLogContract.COL_NAME_SNAPSHOT, nameSnapshot)
        put(FoodLogContract.COL_KCAL,          kcal)
        put(FoodLogContract.COL_PROTEIN_G,     proteinG)
        put(FoodLogContract.COL_CARBS_G,       carbsG)
        put(FoodLogContract.COL_FAT_G,         fatG)
        put(FoodLogContract.COL_LOGGED_AT,     loggedAtEpoch)
        put(FoodLogContract.COL_LOG_DATE,      logDate)
    }
}