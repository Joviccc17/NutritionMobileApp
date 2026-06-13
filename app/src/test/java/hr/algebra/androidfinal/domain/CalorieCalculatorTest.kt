package hr.algebra.androidfinal.domain

import hr.algebra.androidfinal.domain.model.ActivityLevel
import hr.algebra.androidfinal.domain.model.Gender
import hr.algebra.androidfinal.domain.model.Goal
import hr.algebra.androidfinal.domain.model.User
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * JVM unit tests for CalorieCalculator — no emulator/device required.
 *
 * All expected values are hand-computed from the spec formulas so that the tests
 * act as living documentation of the math.
 *
 * Run with: ./gradlew test   (or right-click → Run in Android Studio)
 */
class CalorieCalculatorTest {

    // ── Fixtures ──────────────────────────────────────────────────────────────

    /** Male, 30 y/o, 180 cm, 80 kg */
    private val maleUser = User(
        name          = "Test Male",
        age           = 30,
        gender        = Gender.MALE,
        heightCm      = 180.0,
        weightKg      = 80.0,
        activityLevel = ActivityLevel.SEDENTARY,
        goal          = Goal.MAINTAIN
    )

    /** Female, 25 y/o, 165 cm, 60 kg */
    private val femaleUser = User(
        name          = "Test Female",
        age           = 25,
        gender        = Gender.FEMALE,
        heightCm      = 165.0,
        weightKg      = 60.0,
        activityLevel = ActivityLevel.SEDENTARY,
        goal          = Goal.MAINTAIN
    )

    private val delta = 0.01   // floating-point tolerance for bmr/tdee comparisons

    // ── BMR ───────────────────────────────────────────────────────────────────

    @Test
    fun `bmr male formula gives expected result`() {
        // 10*80 + 6.25*180 − 5*30 + 5 = 800 + 1125 − 150 + 5 = 1780
        assertEquals(1780.0, CalorieCalculator.bmr(maleUser), delta)
    }

    @Test
    fun `bmr female formula gives expected result`() {
        // 10*60 + 6.25*165 − 5*25 − 161 = 600 + 1031.25 − 125 − 161 = 1345.25
        assertEquals(1345.25, CalorieCalculator.bmr(femaleUser), delta)
    }

    // ── TDEE — all four activity levels ───────────────────────────────────────

    @Test
    fun `tdee sedentary multiplies bmr by 1_2`() {
        val bmr = CalorieCalculator.bmr(maleUser)   // 1780
        assertEquals(1780.0 * 1.2, CalorieCalculator.tdee(bmr, ActivityLevel.SEDENTARY), delta)
    }

    @Test
    fun `tdee lightly active multiplies bmr by 1_375`() {
        val bmr = CalorieCalculator.bmr(maleUser)   // 1780
        assertEquals(1780.0 * 1.375, CalorieCalculator.tdee(bmr, ActivityLevel.LIGHTLY_ACTIVE), delta)
    }

    @Test
    fun `tdee moderately active multiplies bmr by 1_55`() {
        val bmr = CalorieCalculator.bmr(maleUser)   // 1780
        assertEquals(1780.0 * 1.55, CalorieCalculator.tdee(bmr, ActivityLevel.MODERATELY_ACTIVE), delta)
    }

    @Test
    fun `tdee very active multiplies bmr by 1_725`() {
        val bmr = CalorieCalculator.bmr(maleUser)   // 1780
        assertEquals(1780.0 * 1.725, CalorieCalculator.tdee(bmr, ActivityLevel.VERY_ACTIVE), delta)
    }

    // ── dailyTarget — goal adjustments ────────────────────────────────────────

    @Test
    fun `dailyTarget lose weight subtracts 500 from tdee`() {
        val user = maleUser.copy(activityLevel = ActivityLevel.MODERATELY_ACTIVE, goal = Goal.LOSE_WEIGHT)
        // TDEE = 1780 * 1.55 = 2759; target = 2759 − 500 = 2259
        assertEquals(2259, CalorieCalculator.dailyTarget(user))
    }

    @Test
    fun `dailyTarget maintain equals tdee`() {
        val user = maleUser.copy(activityLevel = ActivityLevel.MODERATELY_ACTIVE, goal = Goal.MAINTAIN)
        // TDEE = 1780 * 1.55 = 2759
        assertEquals(2759, CalorieCalculator.dailyTarget(user))
    }

    @Test
    fun `dailyTarget gain weight adds 500 to tdee`() {
        val user = maleUser.copy(activityLevel = ActivityLevel.MODERATELY_ACTIVE, goal = Goal.GAIN_WEIGHT)
        // TDEE = 1780 * 1.55 = 2759; target = 2759 + 500 = 3259
        assertEquals(3259, CalorieCalculator.dailyTarget(user))
    }

    @Test
    fun `dailyTarget female lightly active lose weight`() {
        val user = femaleUser.copy(activityLevel = ActivityLevel.LIGHTLY_ACTIVE, goal = Goal.LOSE_WEIGHT)
        // BMR = 1345.25; TDEE = 1345.25 * 1.375 = 1849.72; target = 1849.72 − 500 = 1350 (rounded)
        assertEquals(1350, CalorieCalculator.dailyTarget(user))
    }

    // ── Round-trip consistency ────────────────────────────────────────────────

    @Test
    fun `dailyTarget result stored on user matches recalculation`() {
        val target = CalorieCalculator.dailyTarget(maleUser)
        val userWithTarget = maleUser.copy(dailyTargetKcal = target)
        assertEquals(CalorieCalculator.dailyTarget(userWithTarget), userWithTarget.dailyTargetKcal)
    }

    // ── Edge cases ────────────────────────────────────────────────────────────

    @Test
    fun `very young user does not crash or produce negative bmr`() {
        val user = maleUser.copy(age = 1)
        val result = CalorieCalculator.bmr(user)
        assert(result > 0) { "BMR must be positive for any realistic input, got $result" }
    }

    @Test
    fun `very low weight does not crash`() {
        val user = femaleUser.copy(weightKg = 30.0)
        val result = CalorieCalculator.dailyTarget(user)
        assert(result > 0) { "Daily target must be positive, got $result" }
    }
}