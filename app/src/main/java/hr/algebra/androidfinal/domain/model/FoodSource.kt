package hr.algebra.androidfinal.domain.model

/** Where a FoodItem record originated — used to decide UI presentation. */
enum class FoodSource {
    MANUAL,           // typed in by the user
    OPEN_FOOD_FACTS   // fetched from the OFF REST API
}