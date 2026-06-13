package hr.algebra.androidfinal.domain.model

/**
 * Core user profile. Inputs come from the onboarding flow; dailyTargetKcal is
 * computed by CalorieCalculator and stored so the dashboard never re-derives it.
 *
 * id = 0 means not yet persisted to the database.
 */
data class User(
    val id: Long = 0L,
    val name: String,
    val age: Int,
    val gender: Gender,
    val heightCm: Double,
    val weightKg: Double,
    val activityLevel: ActivityLevel,
    val goal: Goal,
    val dailyTargetKcal: Int = 0
)