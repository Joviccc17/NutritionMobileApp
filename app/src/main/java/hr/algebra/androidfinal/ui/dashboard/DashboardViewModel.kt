package hr.algebra.androidfinal.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import hr.algebra.androidfinal.CalorieApp
import hr.algebra.androidfinal.data.repository.FoodLogRepository
import hr.algebra.androidfinal.domain.model.FoodLogEntry
import hr.algebra.androidfinal.domain.model.MacroTotals

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FoodLogRepository(application)

    val dailyTarget: Int
        get() = CalorieApp.prefs.dailyTargetKcal

    val userName: String
        get() = CalorieApp.prefs.userName

    val todayLog: LiveData<List<FoodLogEntry>> = repo.todayLog
    val todayTotals: LiveData<MacroTotals>     = repo.todayTotals

    fun deleteEntry(id: Long) = repo.delete(id)

    override fun onCleared() {
        super.onCleared()
        repo.release()
    }
}