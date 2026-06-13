package hr.algebra.androidfinal.data.local.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.provider.BaseColumns
import hr.algebra.androidfinal.data.local.DbContract.FoodLogTable
import hr.algebra.androidfinal.domain.model.FoodLogEntry

class FoodLogDao(private val db: SQLiteDatabase) : Crud<FoodLogEntry> {

    override fun insert(item: FoodLogEntry): Long =
        db.insert(FoodLogTable.TABLE_NAME, null, item.toContentValues())

    override fun update(item: FoodLogEntry): Int =
        db.update(
            FoodLogTable.TABLE_NAME,
            item.toContentValues(),
            "${BaseColumns._ID} = ?",
            arrayOf(item.id.toString())
        )

    override fun delete(id: Long): Int =
        db.delete(FoodLogTable.TABLE_NAME, "${BaseColumns._ID} = ?", arrayOf(id.toString()))

    override fun getById(id: Long): FoodLogEntry? {
        val cursor = db.query(
            FoodLogTable.TABLE_NAME, null,
            "${BaseColumns._ID} = ?", arrayOf(id.toString()),
            null, null, null, "1"
        )
        return cursor.use { if (it.moveToFirst()) it.toFoodLogEntry() else null }
    }

    override fun getAll(): List<FoodLogEntry> {
        val cursor = db.query(
            FoodLogTable.TABLE_NAME, null, null, null, null, null,
            "${FoodLogTable.COL_LOGGED_AT} DESC"
        )
        return cursor.use { c ->
            buildList { while (c.moveToNext()) add(c.toFoodLogEntry()) }
        }
    }

    fun getByDate(logDate: String): List<FoodLogEntry> {
        val cursor = db.query(
            FoodLogTable.TABLE_NAME, null,
            "${FoodLogTable.COL_LOG_DATE} = ?", arrayOf(logDate),
            null, null,
            "${FoodLogTable.COL_LOGGED_AT} ASC"
        )
        return cursor.use { c ->
            buildList { while (c.moveToNext()) add(c.toFoodLogEntry()) }
        }
    }

    fun getDistinctDates(): List<String> {
        val cursor = db.query(
            true,
            FoodLogTable.TABLE_NAME,
            arrayOf(FoodLogTable.COL_LOG_DATE),
            null, null,
            FoodLogTable.COL_LOG_DATE,
            null,
            "${FoodLogTable.COL_LOG_DATE} DESC",
            null
        )
        return cursor.use { c ->
            buildList { while (c.moveToNext()) add(c.getString(0)) }
        }
    }

    private fun FoodLogEntry.toContentValues() = ContentValues().apply {
        put(FoodLogTable.COL_FOOD_ITEM_ID,  if (foodItemId == 0L) null else foodItemId)
        put(FoodLogTable.COL_NAME_SNAPSHOT, nameSnapshot)
        put(FoodLogTable.COL_KCAL,          kcal)
        put(FoodLogTable.COL_PROTEIN_G,     proteinG)
        put(FoodLogTable.COL_CARBS_G,       carbsG)
        put(FoodLogTable.COL_FAT_G,         fatG)
        put(FoodLogTable.COL_LOGGED_AT,     loggedAtEpoch)
        put(FoodLogTable.COL_LOG_DATE,      logDate)
    }

    private fun android.database.Cursor.toFoodLogEntry() = FoodLogEntry(
        id            = getLong(getColumnIndexOrThrow(BaseColumns._ID)),
        foodItemId    = getLong(getColumnIndexOrThrow(FoodLogTable.COL_FOOD_ITEM_ID)),
        nameSnapshot  = getString(getColumnIndexOrThrow(FoodLogTable.COL_NAME_SNAPSHOT)),
        kcal          = getInt(getColumnIndexOrThrow(FoodLogTable.COL_KCAL)),
        proteinG      = getInt(getColumnIndexOrThrow(FoodLogTable.COL_PROTEIN_G)),
        carbsG        = getInt(getColumnIndexOrThrow(FoodLogTable.COL_CARBS_G)),
        fatG          = getInt(getColumnIndexOrThrow(FoodLogTable.COL_FAT_G)),
        loggedAtEpoch = getLong(getColumnIndexOrThrow(FoodLogTable.COL_LOGGED_AT)),
        logDate       = getString(getColumnIndexOrThrow(FoodLogTable.COL_LOG_DATE))
    )
}