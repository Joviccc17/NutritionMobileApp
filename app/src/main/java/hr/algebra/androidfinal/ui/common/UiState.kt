package hr.algebra.androidfinal.ui.common

/**
 * Generic wrapper for one-shot async results in LiveData.
 * Covers all UI states a screen may need to render without additional boolean flags.
 */
sealed class UiState<out T> {
    object Loading                        : UiState<Nothing>()
    data class Success<T>(val data: T)    : UiState<T>()
    object Empty                          : UiState<Nothing>()
    data class Error(val message: String) : UiState<Nothing>()
}