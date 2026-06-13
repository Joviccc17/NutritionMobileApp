package hr.algebra.androidfinal.data.local.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.provider.BaseColumns
import hr.algebra.androidfinal.data.local.DbContract.FoodItemTable
import hr.algebra.androidfinal.domain.model.FoodItem
import hr.algebra.androidfinal.domain.model.FoodSource

class FoodItemDao(private val db: SQLiteDatabase) : Crud<FoodItem> {

    override fun insert(item: FoodItem): Long =
        db.insert(FoodItemTable.TABLE_NAME, null, item.toContentValues())

    override fun update(item: FoodItem): Int =
        db.update(
            FoodItemTable.TABLE_NAME,
            item.toContentValues(),
            "${BaseColumns._ID} = ?",
            arrayOf(item.id.toString())
        )

    override fun delete(id: Long): Int =
        db.delete(FoodItemTable.TABLE_NAME, "${BaseColumns._ID} = ?", arrayOf(id.toString()))

    override fun getById(id: Long): FoodItem? {
        val cursor = db.query(
            FoodItemTable.TABLE_NAME, null,
            "${BaseColumns._ID} = ?", arrayOf(id.toString()),
            null, null, null, "1"
        )
        return cursor.use { if (it.moveToFirst()) it.toFoodItem() else null }
    }

    override fun getAll(): List<FoodItem> {
        val cursor = db.query(
            FoodItemTable.TABLE_NAME, null, null, null, null, null,
            "${FoodItemTable.COL_NAME} ASC"
        )
        return cursor.use { c ->
            buildList { while (c.moveToNext()) add(c.toFoodItem()) }
        }
    }

    fun findByBarcode(barcode: String): FoodItem? {
        val cursor = db.query(
            FoodItemTable.TABLE_NAME, null,
            "${FoodItemTable.COL_OFF_BARCODE} = ?", arrayOf(barcode),
            null, null, null, "1"
        )
        return cursor.use { if (it.moveToFirst()) it.toFoodItem() else null }
    }

    private fun FoodItem.toContentValues() = ContentValues().apply {
        put(FoodItemTable.COL_NAME,          name)
        put(FoodItemTable.COL_KCAL_PER_100G, kcalPer100g)
        put(FoodItemTable.COL_PROTEIN,       proteinPer100g)
        put(FoodItemTable.COL_CARBS,         carbsPer100g)
        put(FoodItemTable.COL_FAT,           fatPer100g)
        put(FoodItemTable.COL_SOURCE,        source.name)
        put(FoodItemTable.COL_OFF_BARCODE,   offBarcode)
    }

    private fun android.database.Cursor.toFoodItem() = FoodItem(
        id            = getLong(getColumnIndexOrThrow(BaseColumns._ID)),
        name          = getString(getColumnIndexOrThrow(FoodItemTable.COL_NAME)),
        kcalPer100g   = getDouble(getColumnIndexOrThrow(FoodItemTable.COL_KCAL_PER_100G)),
        proteinPer100g = getDouble(getColumnIndexOrThrow(FoodItemTable.COL_PROTEIN)),
        carbsPer100g  = getDouble(getColumnIndexOrThrow(FoodItemTable.COL_CARBS)),
        fatPer100g    = getDouble(getColumnIndexOrThrow(FoodItemTable.COL_FAT)),
        source        = FoodSource.valueOf(getString(getColumnIndexOrThrow(FoodItemTable.COL_SOURCE))),
        offBarcode    = getString(getColumnIndexOrThrow(FoodItemTable.COL_OFF_BARCODE))
    )
}