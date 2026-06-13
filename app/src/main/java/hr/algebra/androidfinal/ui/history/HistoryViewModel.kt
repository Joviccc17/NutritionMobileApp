package hr.algebra.androidfinal.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import hr.algebra.androidfinal.data.repository.FoodLogRepository
import hr.algebra.androidfinal.domain.model.FoodLogEntry

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FoodLogRepository(application)

    private val _items = MutableLiveData<List<HistoryItem>>(emptyList())
    val items: LiveData<List<HistoryItem>> get() = _items

    init {
        load()
    }

    fun load() {
        repo.getAllSortedByDate { entries ->
            _items.value = groupByDate(entries)
        }
    }

    override fun onCleared() {
        super.onCleared()
        repo.release()
    }

    private fun groupByDate(entries: List<FoodLogEntry>): List<HistoryItem> {
        if (entries.isEmpty()) return emptyList()

        val result      = mutableListOf<HistoryItem>()
        var currentDate = ""
        var dayKcal     = 0
        var headerIdx   = -1

        for (entry in entries) {
            if (entry.logDate != currentDate) {
                if (headerIdx >= 0) {
                    result[headerIdx] =
                        (result[headerIdx] as HistoryItem.DayHeader).copy(totalKcal = dayKcal)
                }
                currentDate = entry.logDate
                dayKcal     = 0
                headerIdx   = result.size
                result.add(HistoryItem.DayHeader(currentDate, 0))
            }
            dayKcal += entry.kcal
            result.add(HistoryItem.Entry(entry))
        }
        if (headerIdx >= 0) {
            result[headerIdx] =
                (result[headerIdx] as HistoryItem.DayHeader).copy(totalKcal = dayKcal)
        }
        return result
    }
}