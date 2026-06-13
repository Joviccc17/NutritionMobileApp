package hr.algebra.androidfinal.ui.addfood

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.tabs.TabLayoutMediator
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.ActivityAddFoodBinding

/**
 * Launched from DashboardFragment FAB via an explicit Intent.
 * Returns RESULT_OK after a successful food log insertion so the caller
 * can show confirmation feedback (the ContentObserver in FoodLogRepository
 * handles the live-data refresh automatically).
 *
 * EXTRA_LOG_DATE carries the target date (yyyy-MM-dd) so both tabs always
 * log against the correct day even if midnight passes while the screen is open.
 */
class AddFoodActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddFoodBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddFoodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.title_add_food)
        }

        val adapter = AddFoodPagerAdapter(this)
        binding.viewPager.adapter = adapter

        val tabTitles = listOf(R.string.tab_manual_entry, R.string.tab_search_food, R.string.tab_local_food)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.setText(tabTitles[position])
        }.attach()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_LOG_DATE = "extra_log_date"
    }
}