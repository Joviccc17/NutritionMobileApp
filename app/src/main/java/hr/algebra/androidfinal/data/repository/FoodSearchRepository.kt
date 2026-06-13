package hr.algebra.androidfinal.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import hr.algebra.androidfinal.data.remote.OpenFoodFactsClient
import hr.algebra.androidfinal.domain.model.FoodItem
import hr.algebra.androidfinal.ui.common.UiState
import hr.algebra.androidfinal.util.NetworkUtil

/**
 * Bridges the UI and the OpenFoodFactsClient.
 *
 * Exposes a single LiveData<UiState<...>> that the Fragment observes; the client
 * callback always arrives on the main thread (posted by mainHandler inside the
 * client), so _results.value (not postValue) is safe here.
 */
class FoodSearchRepository(private val context: Context) {

    private val client = OpenFoodFactsClient()

    private val _results = MutableLiveData<UiState<List<FoodItem>>>(UiState.Empty)
    val results: LiveData<UiState<List<FoodItem>>> get() = _results

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            _results.value = UiState.Empty
            return
        }

        if (!NetworkUtil.isOnline(context)) {
            _results.value = UiState.Error(ERROR_OFFLINE)
            return
        }

        client.cancelPending()
        _results.value = UiState.Loading

        client.search(trimmed) { result ->
            _results.value = result.fold(
                onSuccess = { items ->
                    if (items.isEmpty()) UiState.Empty else UiState.Success(items)
                },
                onFailure = { e ->
                    UiState.Error(e.message ?: "Unknown error")
                }
            )
        }
    }

    fun cancelPending() = client.cancelPending()

    /** Call from ViewModel.onCleared() to stop the HandlerThread. */
    fun release() = client.quit()

    companion object {
        const val ERROR_OFFLINE = "offline"
    }
}