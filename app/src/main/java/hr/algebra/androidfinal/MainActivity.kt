package hr.algebra.androidfinal

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import hr.algebra.androidfinal.databinding.ActivityMainBinding
import hr.algebra.androidfinal.ui.dashboard.DashboardFragment
import hr.algebra.androidfinal.ui.history.HistoryFragment
import hr.algebra.androidfinal.ui.profile.ProfileFragment
import hr.algebra.androidfinal.ui.settings.SettingsFragment

/**
 * Navigation host: DrawerLayout + MaterialToolbar + NavigationView.
 *
 * Fragment swapping strategy (I3 desired — dynamic fragments + back stack):
 *   - Dashboard is added once as the stack root (no back-stack entry).
 *   - Every other destination is replace() + addToBackStack(tag).
 *   - Navigating back to Dashboard via the drawer pops everything (inclusive)
 *     so the original Dashboard instance resurfaces without a back-stack entry.
 *
 * Back-press policy (OnBackPressedDispatcher, not deprecated onBackPressed):
 *   1. Drawer open   → close drawer.
 *   2. Back-stack ≥1 → pop one entry.
 *   3. Else          → finish() (exit).
 *
 * Rotation: currentDestinationId is saved in onSaveInstanceState; the
 * FragmentManager restores fragment instances automatically.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var toggle: ActionBarDrawerToggle
    private var currentDestinationId = R.id.nav_dashboard

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        setupDrawer()
        setupBackHandler()
        setupBackStackListener()

        if (savedInstanceState == null) {
            // First creation: add Dashboard as the persistent root (no back-stack entry)
            supportFragmentManager.beginTransaction()
                .add(R.id.nav_host, DashboardFragment(), TAG_DASHBOARD)
                .commit()
            syncNavUi(R.id.nav_dashboard)
        } else {
            // Rotation / process restore: FragmentManager already restored fragments;
            // just re-sync the toolbar title and checked drawer item.
            currentDestinationId = savedInstanceState.getInt(KEY_CURRENT_DEST, R.id.nav_dashboard)
            syncNavUi(currentDestinationId)
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        toggle.syncState()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        toggle.onConfigurationChanged(newConfig)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_CURRENT_DEST, currentDestinationId)
    }

    // -------------------------------------------------------------------------
    // Setup helpers
    // -------------------------------------------------------------------------

    private fun setupDrawer() {
        toggle = ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.toolbar,
            R.string.nav_drawer_open, R.string.nav_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)

        binding.navView.setNavigationItemSelectedListener { item ->
            navigateTo(item.itemId)
            true
        }
    }

    private fun setupBackHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    binding.drawerLayout.isDrawerOpen(GravityCompat.START) ->
                        binding.drawerLayout.closeDrawer(GravityCompat.START)
                    supportFragmentManager.backStackEntryCount > 0 ->
                        supportFragmentManager.popBackStack()
                    else -> finish()
                }
            }
        })
    }

    /**
     * Keeps the toolbar title and checked drawer item in sync whenever the
     * back stack changes — covers both programmatic navigation and hardware Back.
     */
    private fun setupBackStackListener() {
        supportFragmentManager.addOnBackStackChangedListener {
            val tag = supportFragmentManager.findFragmentById(R.id.nav_host)?.tag
            val destId = destIdForTag(tag)
            if (currentDestinationId != destId) {
                currentDestinationId = destId
                syncNavUi(destId)
            }
        }
    }

    // -------------------------------------------------------------------------
    // Navigation
    // -------------------------------------------------------------------------

    fun navigateTo(itemId: Int) {
        binding.drawerLayout.closeDrawer(GravityCompat.START)

        if (currentDestinationId == itemId) return

        if (itemId == R.id.nav_dashboard) {
            // Pop everything; the initial add() of DashboardFragment resurfaces.
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            currentDestinationId = R.id.nav_dashboard
            syncNavUi(R.id.nav_dashboard)
            return
        }

        val tag = tagForDest(itemId)
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.fade_in,  R.anim.fade_out,
                R.anim.fade_in,  R.anim.fade_out
            )
            .replace(R.id.nav_host, createFragment(itemId), tag)
            .addToBackStack(tag)
            .commit()

        currentDestinationId = itemId
        syncNavUi(itemId)
    }

    private fun createFragment(itemId: Int): Fragment = when (itemId) {
        R.id.nav_history  -> HistoryFragment()
        R.id.nav_profile  -> ProfileFragment()
        R.id.nav_settings -> SettingsFragment()
        else              -> DashboardFragment()
    }

    // -------------------------------------------------------------------------
    // UI sync helpers
    // -------------------------------------------------------------------------

    private fun syncNavUi(itemId: Int) {
        binding.navView.setCheckedItem(itemId)
        supportActionBar?.title = getString(titleResForDest(itemId))
    }

    private fun tagForDest(itemId: Int) = when (itemId) {
        R.id.nav_dashboard -> TAG_DASHBOARD
        R.id.nav_history   -> TAG_HISTORY
        R.id.nav_profile   -> TAG_PROFILE
        R.id.nav_settings  -> TAG_SETTINGS
        else               -> TAG_DASHBOARD
    }

    private fun destIdForTag(tag: String?) = when (tag) {
        TAG_DASHBOARD -> R.id.nav_dashboard
        TAG_HISTORY   -> R.id.nav_history
        TAG_PROFILE   -> R.id.nav_profile
        TAG_SETTINGS  -> R.id.nav_settings
        else          -> R.id.nav_dashboard
    }

    private fun titleResForDest(itemId: Int) = when (itemId) {
        R.id.nav_history  -> R.string.title_history
        R.id.nav_profile  -> R.string.title_profile
        R.id.nav_settings -> R.string.title_settings
        else              -> R.string.app_name
    }

    // -------------------------------------------------------------------------
    // Constants
    // -------------------------------------------------------------------------

    companion object {
        const val TAG_DASHBOARD   = "dashboard"
        const val TAG_HISTORY     = "history"
        const val TAG_PROFILE     = "profile"
        const val TAG_SETTINGS    = "settings"
        private const val KEY_CURRENT_DEST = "current_dest"
    }
}