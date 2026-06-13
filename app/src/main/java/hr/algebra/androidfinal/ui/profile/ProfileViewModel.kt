package hr.algebra.androidfinal.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import hr.algebra.androidfinal.CalorieApp
import hr.algebra.androidfinal.data.repository.UserRepository
import hr.algebra.androidfinal.domain.CalorieCalculator
import hr.algebra.androidfinal.domain.model.User

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepo = UserRepository(application)
    val user: LiveData<User?> = userRepo.user

    init {
        userRepo.load()
    }

    /**
     * Recomputes the daily target, persists to DB and static prefs, and
     * posts the updated User back through [user] LiveData.
     */
    fun save(user: User) {
        val target  = CalorieCalculator.dailyTarget(user)
        val updated = user.copy(dailyTargetKcal = target)
        userRepo.insertOrUpdate(updated)
        CalorieApp.prefs.dailyTargetKcal = target
        CalorieApp.prefs.userName        = updated.name
    }
}