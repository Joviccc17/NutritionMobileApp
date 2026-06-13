package hr.algebra.androidfinal.data.provider

import android.net.Uri
import android.provider.BaseColumns
import hr.algebra.androidfinal.util.Constants

/**
 * Shared constants used by both FoodLogProvider (server side) and
 * FoodLogRepository (ContentResolver client side).
 */
object FoodLogContract {

    const val AUTHORITY   = Constants.PROVIDER_AUTHORITY
    const val PATH        = "foodlog"

    val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH")

    const val MIME_DIR  = "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH"
    const val MIME_ITEM = "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH"

    // Column names — mirrors DbContract.FoodLogTable so callers don't depend on DbContract
    const val COL_ID            = BaseColumns._ID
    const val COL_FOOD_ITEM_ID  = "food_item_id"
    const val COL_NAME_SNAPSHOT = "name_snapshot"
    const val COL_KCAL          = "kcal"
    const val COL_PROTEIN_G     = "protein_g"
    const val COL_CARBS_G       = "carbs_g"
    const val COL_FAT_G         = "fat_g"
    const val COL_LOGGED_AT     = "logged_at_epoch"
    const val COL_LOG_DATE      = "log_date"
}