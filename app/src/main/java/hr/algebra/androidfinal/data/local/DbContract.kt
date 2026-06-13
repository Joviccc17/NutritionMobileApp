package hr.algebra.androidfinal.data.local

import android.provider.BaseColumns

object DbContract {

    object UserTable : BaseColumns {
        const val TABLE_NAME          = "user"
        const val COL_NAME            = "name"
        const val COL_AGE             = "age"
        const val COL_GENDER          = "gender"
        const val COL_HEIGHT_CM       = "height_cm"
        const val COL_WEIGHT_KG       = "weight_kg"
        const val COL_ACTIVITY_LEVEL  = "activity_level"
        const val COL_GOAL            = "goal"
        const val COL_DAILY_TARGET    = "daily_target_kcal"

        const val SQL_CREATE = """
            CREATE TABLE $TABLE_NAME (
                ${BaseColumns._ID}  INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME           TEXT    NOT NULL,
                $COL_AGE            INTEGER NOT NULL,
                $COL_GENDER         TEXT    NOT NULL,
                $COL_HEIGHT_CM      REAL    NOT NULL,
                $COL_WEIGHT_KG      REAL    NOT NULL,
                $COL_ACTIVITY_LEVEL TEXT    NOT NULL,
                $COL_GOAL           TEXT    NOT NULL,
                $COL_DAILY_TARGET   INTEGER NOT NULL DEFAULT 2000
            )
        """
    }

    object FoodItemTable : BaseColumns {
        const val TABLE_NAME        = "food_item"
        const val COL_NAME          = "name"
        const val COL_KCAL_PER_100G = "kcal_per_100g"
        const val COL_PROTEIN       = "protein_per_100g"
        const val COL_CARBS         = "carbs_per_100g"
        const val COL_FAT           = "fat_per_100g"
        const val COL_SOURCE        = "source"
        const val COL_OFF_BARCODE   = "off_barcode"

        const val SQL_CREATE = """
            CREATE TABLE $TABLE_NAME (
                ${BaseColumns._ID}  INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME           TEXT    NOT NULL,
                $COL_KCAL_PER_100G  REAL    NOT NULL,
                $COL_PROTEIN        REAL    NOT NULL DEFAULT 0,
                $COL_CARBS          REAL    NOT NULL DEFAULT 0,
                $COL_FAT            REAL    NOT NULL DEFAULT 0,
                $COL_SOURCE         TEXT    NOT NULL DEFAULT 'MANUAL',
                $COL_OFF_BARCODE    TEXT
            )
        """
    }

    object FoodLogTable : BaseColumns {
        const val TABLE_NAME        = "food_log"
        const val COL_FOOD_ITEM_ID  = "food_item_id"
        const val COL_NAME_SNAPSHOT = "name_snapshot"
        const val COL_KCAL          = "kcal"
        const val COL_PROTEIN_G     = "protein_g"
        const val COL_CARBS_G       = "carbs_g"
        const val COL_FAT_G         = "fat_g"
        const val COL_LOGGED_AT     = "logged_at_epoch"
        const val COL_LOG_DATE      = "log_date"

        const val SQL_CREATE = """
            CREATE TABLE $TABLE_NAME (
                ${BaseColumns._ID}  INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FOOD_ITEM_ID   INTEGER,
                $COL_NAME_SNAPSHOT  TEXT    NOT NULL,
                $COL_KCAL           INTEGER NOT NULL,
                $COL_PROTEIN_G      INTEGER NOT NULL DEFAULT 0,
                $COL_CARBS_G        INTEGER NOT NULL DEFAULT 0,
                $COL_FAT_G          INTEGER NOT NULL DEFAULT 0,
                $COL_LOGGED_AT      INTEGER NOT NULL,
                $COL_LOG_DATE       TEXT    NOT NULL,
                FOREIGN KEY($COL_FOOD_ITEM_ID) REFERENCES ${FoodItemTable.TABLE_NAME}(${BaseColumns._ID}) ON DELETE SET NULL
            )
        """

        const val SQL_CREATE_INDEX = """
            CREATE INDEX idx_food_log_date ON $TABLE_NAME ($COL_LOG_DATE)
        """
    }
}
