package hr.algebra.androidfinal.ui.addfood

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import hr.algebra.androidfinal.data.repository.FoodLogRepository
import hr.algebra.androidfinal.domain.model.FoodLogEntry

class AddFoodViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FoodLogRepository(application)

    fun insert(entry: FoodLogEntry, onComplete: (Long) -> Unit) =
        repo.insert(entry, onComplete)

    override fun onCleared() {
        super.onCleared()
        repo.release()
    }
}