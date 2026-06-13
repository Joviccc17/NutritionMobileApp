package hr.algebra.androidfinal.data.provider

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri
import hr.algebra.androidfinal.data.local.CalorieDbHelper
import hr.algebra.androidfinal.data.local.dao.FoodLogDao

/**
 * ContentProvider exposing the food_log table.
 *
 * Why a ContentProvider here instead of a direct DAO call?
 *   1. ContentResolver.notifyChange() broadcasts changes to all registered
 *      ContentObservers, so FoodLogRepository updates its LiveData without polling.
 *   2. The provider / resolver boundary is the I4-desired separation-of-concerns
 *      demonstration: the repository (client) never touches SQLite directly.
 *
 * Note: ContentProvider.onCreate() is called before Application.onCreate() on
 * some startup paths, so CalorieDbHelper is initialised lazily here rather than
 * relying on the application singleton.
 */
class FoodLogProvider : ContentProvider() {

    private val dao: FoodLogDao by lazy {
        FoodLogDao(CalorieDbHelper.getInstance(context!!).writableDatabase)
    }

    override fun onCreate(): Boolean = true   // lazy init — nothing to do here

    override fun getType(uri: Uri): String = when (uriMatcher.match(uri)) {
        FOODLOG    -> FoodLogContract.MIME_DIR
        FOODLOG_ID -> FoodLogContract.MIME_ITEM
        else       -> throw IllegalArgumentException("Unknown URI: $uri")
    }

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor {
        val db = CalorieDbHelper.getInstance(context!!).readableDatabase
        val cursor = when (uriMatcher.match(uri)) {
            FOODLOG -> db.query(
                "food_log", projection, selection, selectionArgs, null, null,
                sortOrder ?: "logged_at_epoch ASC"
            )
            FOODLOG_ID -> db.query(
                "food_log", projection,
                "_id = ?", arrayOf(ContentUris.parseId(uri).toString()),
                null, null, null
            )
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        cursor.setNotificationUri(context!!.contentResolver, uri)
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (uriMatcher.match(uri) != FOODLOG) throw IllegalArgumentException("Unknown URI: $uri")
        val id = CalorieDbHelper.getInstance(context!!).writableDatabase
            .insert("food_log", null, values)
        if (id != -1L) context!!.contentResolver.notifyChange(FoodLogContract.CONTENT_URI, null)
        return ContentUris.withAppendedId(FoodLogContract.CONTENT_URI, id)
    }

    override fun update(
        uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?
    ): Int {
        val rows = when (uriMatcher.match(uri)) {
            FOODLOG -> CalorieDbHelper.getInstance(context!!).writableDatabase
                .update("food_log", values, selection, selectionArgs)
            FOODLOG_ID -> CalorieDbHelper.getInstance(context!!).writableDatabase
                .update("food_log", values, "_id = ?",
                    arrayOf(ContentUris.parseId(uri).toString()))
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        if (rows > 0) context!!.contentResolver.notifyChange(FoodLogContract.CONTENT_URI, null)
        return rows
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        val rows = when (uriMatcher.match(uri)) {
            FOODLOG -> CalorieDbHelper.getInstance(context!!).writableDatabase
                .delete("food_log", selection, selectionArgs)
            FOODLOG_ID -> CalorieDbHelper.getInstance(context!!).writableDatabase
                .delete("food_log", "_id = ?",
                    arrayOf(ContentUris.parseId(uri).toString()))
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        if (rows > 0) context!!.contentResolver.notifyChange(FoodLogContract.CONTENT_URI, null)
        return rows
    }

    companion object {
        private const val FOODLOG    = 1
        private const val FOODLOG_ID = 2

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(FoodLogContract.AUTHORITY, FoodLogContract.PATH,       FOODLOG)
            addURI(FoodLogContract.AUTHORITY, "${FoodLogContract.PATH}/#", FOODLOG_ID)
        }
    }
}