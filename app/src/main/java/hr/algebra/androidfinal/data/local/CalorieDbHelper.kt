package hr.algebra.androidfinal.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import hr.algebra.androidfinal.util.Constants

class CalorieDbHelper private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, Constants.DB_NAME, null, Constants.DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(DbContract.UserTable.SQL_CREATE.trimIndent())
        db.execSQL(DbContract.FoodItemTable.SQL_CREATE.trimIndent())
        db.execSQL(DbContract.FoodLogTable.SQL_CREATE.trimIndent())
        db.execSQL(DbContract.FoodLogTable.SQL_CREATE_INDEX.trimIndent())
        seedFoodItems(db)
    }

    private fun seedFoodItems(db: SQLiteDatabase) {
        val t = DbContract.FoodItemTable.TABLE_NAME
        val insert = { name: String, kcal: Double, protein: Double, carbs: Double, fat: Double ->
            db.execSQL(
                "INSERT INTO $t (name, kcal_per_100g, protein_per_100g, carbs_per_100g, fat_per_100g, source) " +
                "VALUES (?, ?, ?, ?, ?, 'MANUAL')",
                arrayOf(name, kcal, protein, carbs, fat)
            )
        }

        // name                      kcal    protein  carbs   fat   (all per 100 g)
        insert("Chicken breast",     165.0,  31.0,    0.0,    3.6)
        insert("Potato (boiled)",     87.0,   1.9,   20.0,    0.1)
        insert("Apple",               52.0,   0.3,   14.0,    0.2)
        insert("Greek yogurt",        97.0,   9.0,    3.6,    5.0)
        insert("Egg (whole)",        155.0,  13.0,    1.1,   11.0)
        insert("Brown rice (cooked)",112.0,   2.6,   24.0,    0.9)
        insert("Salmon (raw)",       208.0,  20.0,    0.0,   13.0)
        insert("Banana",              89.0,   1.1,   23.0,    0.3)
        insert("Oats (dry)",         389.0,  17.0,   66.0,    7.0)
        insert("Broccoli",            34.0,   2.8,    7.0,    0.4)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // v1 → v2+: drop and recreate (development migration strategy).
        // For production, write ALTER TABLE / data-migration scripts instead.
        db.execSQL("DROP TABLE IF EXISTS ${DbContract.FoodLogTable.TABLE_NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${DbContract.FoodItemTable.TABLE_NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${DbContract.UserTable.TABLE_NAME}")
        onCreate(db)
    }

    companion object {
        @Volatile private var instance: CalorieDbHelper? = null

        fun getInstance(context: Context): CalorieDbHelper =
            instance ?: synchronized(this) {
                instance ?: CalorieDbHelper(context).also { instance = it }
            }
    }
}
