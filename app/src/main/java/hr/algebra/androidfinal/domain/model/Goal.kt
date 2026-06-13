package hr.algebra.androidfinal.domain.model

/**
 * User weight goal with its calorie delta relative to TDEE.
 * Carrying kcalDelta on the enum means the calculator adds it without a when-block.
 */
enum class Goal(val kcalDelta: Int) {
    LOSE_WEIGHT(-500),
    MAINTAIN(0),
    GAIN_WEIGHT(500)
}