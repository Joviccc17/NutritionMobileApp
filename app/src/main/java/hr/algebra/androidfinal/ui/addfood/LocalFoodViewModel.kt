package hr.algebra.androidfinal.ui.addfood

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import hr.algebra.androidfinal.data.repository.FoodItemRepository
import hr.algebra.androidfinal.domain.model.FoodItem

class LocalFoodViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FoodItemRepository(application)

    private val _query = MutableLiveData("")

    val filtered: LiveData<List<FoodItem>> = MediatorLiveData<List<FoodItem>>().apply {
        addSource(repo.items) { applyFilter(repo.items.value, _query.value) }
        addSource(_query)     { applyFilter(repo.items.value, _query.value) }
    }

    init {
        repo.loadAll()
    }

    fun setQuery(query: String) {
        _query.value = query.trim()
    }

    private fun MediatorLiveData<List<FoodItem>>.applyFilter(
        items: List<FoodItem>?,
        query: String?
    ) {
        val all = items ?: emptyList()
        value = if (query.isNullOrBlank()) all
                else all.filter { it.name.contains(query, ignoreCase = true) }
    }
}
