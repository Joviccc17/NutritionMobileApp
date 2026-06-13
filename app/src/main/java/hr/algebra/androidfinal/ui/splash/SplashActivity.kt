package hr.algebra.androidfinal.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import hr.algebra.androidfinal.CalorieApp
import hr.algebra.androidfinal.MainActivity
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.ActivitySplashBinding
import hr.algebra.androidfinal.ui.onboarding.OnboardingActivity
import hr.algebra.androidfinal.util.animation.popIn
import hr.algebra.androidfinal.util.animation.slideUp

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.ivLogo.popIn()
        binding.tvAppName.slideUp()

        val splashDelay = resources.getInteger(R.integer.splash_delay_ms).toLong()
        mainHandler.postDelayed(::navigateNext, splashDelay)
    }

    private fun navigateNext() {
        val destination = if (CalorieApp.prefs.isOnboarded) {
            Intent(this, MainActivity::class.java)
        } else {
            Intent(this, OnboardingActivity::class.java)
        }
        startActivity(destination)
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacksAndMessages(null)
    }
}