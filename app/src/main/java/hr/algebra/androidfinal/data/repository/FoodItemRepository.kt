package hr.algebra.androidfinal.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import hr.algebra.androidfinal.data.local.CalorieDbHelper
import hr.algebra.androidfinal.data.local.dao.FoodItemDao
import hr.algebra.androidfinal.domain.model.FoodItem
import java.util.concurrent.Executors

class FoodItemRepository(context: Context) {

    private val db       = CalorieDbHelper.getInstance(context).writableDatabase
    private val dao      = FoodItemDao(db)
    private val executor = Executors.newSingleThreadExecutor()

    private val _items = MutableLiveData<List<FoodItem>>(emptyList())
    val items: LiveData<List<FoodItem>> get() = _items

    fun loadAll() {
        executor.execute { _items.postValue(dao.getAll()) }
    }

    fun insert(item: FoodItem, onComplete: ((Long) -> Unit)? = null) {
        executor.execute {
            val id = dao.insert(item)
            _items.postValue(dao.getAll())
            onComplete?.let { android.os.Handler(android.os.Looper.getMainLooper()).post { it(id) } }
        }
    }

    fun update(item: FoodItem) {
        executor.execute {
            dao.update(item)
            _items.postValue(dao.getAll())
        }
    }

    fun delete(id: Long) {
        executor.execute {
            dao.delete(id)
            _items.postValue(dao.getAll())
        }
    }

    fun getById(id: Long, onResult: (FoodItem?) -> Unit) {
        executor.execute {
            val item = dao.getById(id)
            android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(item) }
        }
    }

    fun findByBarcode(barcode: String, onResult: (FoodItem?) -> Unit) {
        executor.execute {
            val item = dao.findByBarcode(barcode)
            android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(item) }
        }
    }
}