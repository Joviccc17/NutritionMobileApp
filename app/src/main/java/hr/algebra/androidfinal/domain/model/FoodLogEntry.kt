package hr.algebra.androidfinal.domain.model

/**
 * A single meal log record tied to a specific calendar day.
 *
 * nameSnapshot / kcal / macros are copied from the source FoodItem at log time
 * so that editing or deleting a FoodItem never corrupts historical data.
 *
 * logDate is a yyyy-MM-dd string so today's entries can be queried with a cheap
 * string equality check rather than epoch range arithmetic.
 */
data class FoodLogEntry(
    val id: Long = 0L,
    val foodItemId: Long = 0L,
    val nameSnapshot: String,
    val kcal: Int,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
    val loggedAtEpoch: Long = System.currentTimeMillis(),
    val logDate: String = ""
)