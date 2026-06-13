package hr.algebra.androidfinal.ui.addfood

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class AddFoodPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment = when (position) {
        0    -> ManualEntryFragment()
        1    -> ApiSearchFragment()
        else -> LocalFoodFragment()
    }
}