package hr.algebra.androidfinal.data.local.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.provider.BaseColumns
import hr.algebra.androidfinal.data.local.DbContract.UserTable
import hr.algebra.androidfinal.domain.model.ActivityLevel
import hr.algebra.androidfinal.domain.model.Gender
import hr.algebra.androidfinal.domain.model.Goal
import hr.algebra.androidfinal.domain.model.User

class UserDao(private val db: SQLiteDatabase) : Crud<User> {

    override fun insert(item: User): Long =
        db.insert(UserTable.TABLE_NAME, null, item.toContentValues())

    override fun update(item: User): Int =
        db.update(
            UserTable.TABLE_NAME,
            item.toContentValues(),
            "${BaseColumns._ID} = ?",
            arrayOf(item.id.toString())
        )

    override fun delete(id: Long): Int =
        db.delete(UserTable.TABLE_NAME, "${BaseColumns._ID} = ?", arrayOf(id.toString()))

    override fun getById(id: Long): User? {
        val cursor = db.query(
            UserTable.TABLE_NAME, null,
            "${BaseColumns._ID} = ?", arrayOf(id.toString()),
            null, null, null, "1"
        )
        return cursor.use { if (it.moveToFirst()) it.toUser() else null }
    }

    override fun getAll(): List<User> {
        val cursor = db.query(UserTable.TABLE_NAME, null, null, null, null, null, null)
        return cursor.use { c ->
            buildList { while (c.moveToNext()) add(c.toUser()) }
        }
    }

    fun getFirst(): User? {
        val cursor = db.query(
            UserTable.TABLE_NAME, null, null, null, null, null,
            "${BaseColumns._ID} ASC", "1"
        )
        return cursor.use { if (it.moveToFirst()) it.toUser() else null }
    }

    fun insertOrUpdate(user: User): Long {
        val existing = getFirst()
        return if (existing == null) {
            insert(user)
        } else {
            update(user.copy(id = existing.id))
            existing.id
        }
    }

    private fun User.toContentValues() = ContentValues().apply {
        put(UserTable.COL_NAME,           name)
        put(UserTable.COL_AGE,            age)
        put(UserTable.COL_GENDER,         gender.name)
        put(UserTable.COL_HEIGHT_CM,      heightCm)
        put(UserTable.COL_WEIGHT_KG,      weightKg)
        put(UserTable.COL_ACTIVITY_LEVEL, activityLevel.name)
        put(UserTable.COL_GOAL,           goal.name)
        put(UserTable.COL_DAILY_TARGET,   dailyTargetKcal)
    }

    private fun android.database.Cursor.toUser() = User(
        id              = getLong(getColumnIndexOrThrow(BaseColumns._ID)),
        name            = getString(getColumnIndexOrThrow(UserTable.COL_NAME)),
        age             = getInt(getColumnIndexOrThrow(UserTable.COL_AGE)),
        gender          = Gender.valueOf(getString(getColumnIndexOrThrow(UserTable.COL_GENDER))),
        heightCm        = getDouble(getColumnIndexOrThrow(UserTable.COL_HEIGHT_CM)),
        weightKg        = getDouble(getColumnIndexOrThrow(UserTable.COL_WEIGHT_KG)),
        activityLevel   = ActivityLevel.valueOf(getString(getColumnIndexOrThrow(UserTable.COL_ACTIVITY_LEVEL))),
        goal            = Goal.valueOf(getString(getColumnIndexOrThrow(UserTable.COL_GOAL))),
        dailyTargetKcal = getInt(getColumnIndexOrThrow(UserTable.COL_DAILY_TARGET))
    )
}