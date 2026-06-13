package hr.algebra.androidfinal.domain.model

/**
 * A reusable food definition. Nutrients are stored per 100 g so that the serving
 * size (entered when logging) can scale them correctly.
 *
 * offBarcode is non-null only for items fetched from Open Food Facts.
 */
data class FoodItem(
    val id: Long = 0L,
    val name: String,
    val kcalPer100g: Double,
    val proteinPer100g: Double = 0.0,
    val carbsPer100g: Double = 0.0,
    val fatPer100g: Double = 0.0,
    val source: FoodSource = FoodSource.MANUAL,
    val offBarcode: String? = null
) {
    /** Scale nutrient values to the given serving size in grams. Returns a new FoodItem. */
    fun forServingG(servingGrams: Double): FoodItem {
        val factor = servingGrams / 100.0
        return copy(
            kcalPer100g     = kcalPer100g * factor,
            proteinPer100g  = proteinPer100g * factor,
            carbsPer100g    = carbsPer100g * factor,
            fatPer100g      = fatPer100g * factor
        )
    }
}