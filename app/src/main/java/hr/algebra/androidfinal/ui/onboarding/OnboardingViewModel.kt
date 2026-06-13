package hr.algebra.androidfinal.ui.onboarding

import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import hr.algebra.androidfinal.domain.CalorieCalculator
import hr.algebra.androidfinal.domain.model.ActivityLevel
import hr.algebra.androidfinal.domain.model.Gender
import hr.algebra.androidfinal.domain.model.Goal
import hr.algebra.androidfinal.domain.model.User

class OnboardingViewModel : ViewModel() {

    val name          = MutableLiveData<String>("")
    val age           = MutableLiveData<Int?>(null)
    val gender        = MutableLiveData<Gender?>(null)
    val heightCm      = MutableLiveData<Double?>(null)
    val weightKg      = MutableLiveData<Double?>(null)
    val activityLevel = MutableLiveData<ActivityLevel?>(null)
    val goal          = MutableLiveData<Goal?>(null)

    val dailyTargetPreview = MediatorLiveData<Int?>().apply {
        val recalc = {
            val u = buildUserOrNull()
            value = u?.let { CalorieCalculator.dailyTarget(it) }
        }
        addSource(age)           { recalc() }
        addSource(gender)        { recalc() }
        addSource(heightCm)      { recalc() }
        addSource(weightKg)      { recalc() }
        addSource(activityLevel) { recalc() }
        addSource(goal)          { recalc() }
    }

    fun isStep1Valid(): Boolean =
        name.value.orEmpty().isNotBlank() &&
        (age.value ?: 0) in 10..120 &&
        gender.value != null

    fun isStep2Valid(): Boolean =
        (heightCm.value ?: 0.0) in 50.0..300.0 &&
        (weightKg.value ?: 0.0) in 20.0..500.0 &&
        activityLevel.value != null

    fun isStep3Valid(): Boolean = goal.value != null

    fun buildUser(): User {
        val target = dailyTargetPreview.value
            ?: CalorieCalculator.dailyTarget(buildUserOrNull()!!)
        return User(
            id              = -1L,
            name            = name.value!!.trim(),
            age             = age.value!!,
            gender          = gender.value!!,
            heightCm        = heightCm.value!!,
            weightKg        = weightKg.value!!,
            activityLevel   = activityLevel.value!!,
            goal            = goal.value!!,
            dailyTargetKcal = target
        )
    }

    private fun buildUserOrNull(): User? {
        return User(
            id              = -1L,
            name            = name.value.orEmpty(),
            age             = age.value ?: return null,
            gender          = gender.value ?: return null,
            heightCm        = heightCm.value ?: return null,
            weightKg        = weightKg.value ?: return null,
            activityLevel   = activityLevel.value ?: return null,
            goal            = goal.value ?: return null,
            dailyTargetKcal = 0
        )
    }
}