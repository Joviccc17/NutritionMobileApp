package hr.algebra.androidfinal.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import hr.algebra.androidfinal.data.local.CalorieDbHelper
import hr.algebra.androidfinal.data.local.dao.UserDao
import hr.algebra.androidfinal.domain.model.User
import java.util.concurrent.Executors

class UserRepository(context: Context) {

    private val db       = CalorieDbHelper.getInstance(context).writableDatabase
    private val dao      = UserDao(db)
    private val executor = Executors.newSingleThreadExecutor()

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> get() = _user

    fun load() {
        executor.execute { _user.postValue(dao.getFirst()) }
    }

    /** Inserts if no user exists; updates the existing row otherwise. Returns the row id. */
    fun insertOrUpdate(user: User, onComplete: ((Long) -> Unit)? = null) {
        executor.execute {
            val id = dao.insertOrUpdate(user)
            _user.postValue(dao.getFirst())
            onComplete?.let { android.os.Handler(android.os.Looper.getMainLooper()).post { it(id) } }
        }
    }

    fun update(user: User) {
        executor.execute {
            dao.update(user)
            _user.postValue(dao.getFirst())
        }
    }

    fun delete(id: Long) {
        executor.execute {
            dao.delete(id)
            _user.postValue(null)
        }
    }
}