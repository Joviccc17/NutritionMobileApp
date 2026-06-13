package hr.algebra.androidfinal.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import hr.algebra.androidfinal.CalorieApp
import hr.algebra.androidfinal.MainActivity
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.data.repository.UserRepository
import hr.algebra.androidfinal.databinding.ActivityOnboardingBinding

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private val viewModel: OnboardingViewModel by viewModels()
    private lateinit var pagerAdapter: OnboardingPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pagerAdapter = OnboardingPagerAdapter(this)
        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.isUserInputEnabled = false

        TabLayoutMediator(binding.tabDots, binding.viewPager) { _, _ -> }.attach()

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateNavButtons(position)
            }
        })

        binding.btnBack.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (current > 0) binding.viewPager.currentItem = current - 1
        }

        binding.btnNext.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (validateCurrentStep(current)) {
                if (current < pagerAdapter.itemCount - 1) {
                    binding.viewPager.currentItem = current + 1
                } else {
                    finishOnboarding()
                }
            }
        }
    }

    private fun updateNavButtons(position: Int) {
        binding.btnBack.visibility = if (position > 0) View.VISIBLE else View.GONE
        binding.btnNext.setText(
            if (position == pagerAdapter.itemCount - 1) R.string.btn_finish else R.string.btn_next
        )
    }

    private fun validateCurrentStep(position: Int): Boolean {
        val valid = when (position) {
            0    -> viewModel.isStep1Valid()
            1    -> viewModel.isStep2Valid()
            else -> viewModel.isStep3Valid()
        }
        if (!valid) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show()
        }
        return valid
    }

    private fun finishOnboarding() {
        val user = viewModel.buildUser()
        CalorieApp.prefs.apply {
            userName        = user.name
            dailyTargetKcal = user.dailyTargetKcal
        }
        UserRepository(applicationContext).insertOrUpdate(user) { userId ->
            CalorieApp.prefs.apply {
                this.userId  = userId
                isOnboarded  = true
            }
            startActivity(Intent(this@OnboardingActivity, MainActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            finish()
        }
    }
}