package hr.algebra.androidfinal.domain.model

/** Aggregated macro-nutrient totals for a set of FoodLogEntry records (e.g., today). */
data class MacroTotals(
    val kcal: Int = 0,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0
) {
    companion object {
        fun from(entries: List<FoodLogEntry>): MacroTotals = MacroTotals(
            kcal     = entries.sumOf { it.kcal },
            proteinG = entries.sumOf { it.proteinG },
            carbsG   = entries.sumOf { it.carbsG },
            fatG     = entries.sumOf { it.fatG }
        )
    }
}