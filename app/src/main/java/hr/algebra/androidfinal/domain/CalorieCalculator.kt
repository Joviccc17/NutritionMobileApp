package hr.algebra.androidfinal.domain

import hr.algebra.androidfinal.domain.model.ActivityLevel
import hr.algebra.androidfinal.domain.model.Gender
import hr.algebra.androidfinal.domain.model.User
import kotlin.math.roundToInt

/**
 * Pure-function calorie calculator — no Android dependencies, fully unit-testable on the JVM.
 *
 * Formula (Mifflin-St Jeor):
 *   Men:   BMR = 10·weight(kg) + 6.25·height(cm) − 5·age + 5
 *   Women: BMR = 10·weight(kg) + 6.25·height(cm) − 5·age − 161
 *
 * TDEE = BMR × activity multiplier
 * Daily target = TDEE + goal.kcalDelta  (−500 / 0 / +500)
 */
object CalorieCalculator {

    /**
     * Basal Metabolic Rate — calories burned at complete rest.
     * Inputs must already be in kg and cm (validated at the UI boundary, not here).
     */
    fun bmr(user: User): Double {
        val base = 10.0 * user.weightKg + 6.25 * user.heightCm - 5.0 * user.age
        return when (user.gender) {
            Gender.MALE   -> base + 5.0
            Gender.FEMALE -> base - 161.0
        }
    }

    /** Total Daily Energy Expenditure = BMR scaled by the activity multiplier. */
    fun tdee(bmr: Double, activityLevel: ActivityLevel): Double =
        bmr * activityLevel.multiplier

    /**
     * Final personalized daily calorie target.
     * Rounding happens once here so every consumer (onboarding preview, DB, dashboard) agrees.
     */
    fun dailyTarget(user: User): Int {
        val bmr  = bmr(user)
        val tdee = tdee(bmr, user.activityLevel)
        return (tdee + user.goal.kcalDelta).roundToInt()
    }
}