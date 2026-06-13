package hr.algebra.androidfinal.domain.model

/**
 * TDEE activity multipliers from the Mifflin-St Jeor specification.
 * The multiplier is carried on the enum so the calculator never hard-codes
 * magic numbers — it just reads level.multiplier.
 */
enum class ActivityLevel(val multiplier: Double) {
    SEDENTARY(1.2),
    LIGHTLY_ACTIVE(1.375),
    MODERATELY_ACTIVE(1.55),
    VERY_ACTIVE(1.725)
}