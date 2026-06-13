package hr.algebra.androidfinal.ui.addfood

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import hr.algebra.androidfinal.data.repository.FoodSearchRepository
import hr.algebra.androidfinal.domain.model.FoodItem
import hr.algebra.androidfinal.ui.common.UiState

class FoodSearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FoodSearchRepository(application)

    val results: LiveData<UiState<List<FoodItem>>> = repo.results

    fun search(query: String) = repo.search(query)

    fun cancelPending() = repo.cancelPending()

    override fun onCleared() {
        super.onCleared()
        repo.release()   // stops the HandlerThread ("off-net") — prevents thread leak
    }
}