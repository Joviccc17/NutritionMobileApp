package hr.algebra.androidfinal.ui.dashboard

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import hr.algebra.androidfinal.CalorieApp
import hr.algebra.androidfinal.MainActivity
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.FragmentDashboardBinding
import hr.algebra.androidfinal.domain.model.FoodLogEntry
import hr.algebra.androidfinal.ui.addfood.AboutDialogFragment
import hr.algebra.androidfinal.ui.addfood.AddFoodActivity
import hr.algebra.androidfinal.util.DateUtil
import hr.algebra.androidfinal.util.RuntimePermission
import hr.algebra.androidfinal.util.animation.slideUp

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by activityViewModels()
    private lateinit var adapter: FoodLogAdapter

    // Activity Result API — explicit Intent to AddFoodActivity (I3 minimal)
    private val addFoodLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            // ContentObserver in FoodLogRepository refreshes LiveData automatically;
            // no manual reload needed — just confirm to the user.
        }
    }

    /**
     * I6 desired — runtime POST_NOTIFICATIONS permission request.
     *
     * Why here (and not in MainActivity / Application)?
     *   Dashboard is the first screen the user sees after onboarding, so it's the
     *   natural moment to explain *why* we want to show notifications (meal reminders).
     *   The system dialog fires only once; subsequent calls are silently ignored when
     *   the grant state is already determined.
     *
     * On API 26–32 this launcher is never invoked (RuntimePermission.isNotificationGranted
     * returns true unconditionally). On API 33+ the OS shows the permission dialog on the
     * first call and returns false on denial — we degrade gracefully with a Snackbar.
     * This split (manifest declaration + conditional runtime request) is the I6 desired
     * "manifest-only vs runtime permission" contrast.
     */
    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Snackbar.make(
                binding.root,
                R.string.notification_permission_denied,
                Snackbar.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupGreeting()
        setupFab()
        setupOptionsMenu()
        observeViewModel()
        requestNotificationPermissionIfNeeded()

        if (savedInstanceState == null) {
            binding.tvGreeting.slideUp()
            binding.calorieRing.slideUp(fromY = 60f)
        }
    }

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    private fun setupRecyclerView() {
        adapter = FoodLogAdapter(onDelete = ::confirmDelete)
        binding.rvFoodLog.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFoodLog.adapter = adapter
        binding.rvFoodLog.setHasFixedSize(false)
    }

    private fun setupGreeting() {
        val name = CalorieApp.prefs.userName.ifBlank { null }
        binding.tvGreeting.text = if (name != null) {
            getString(R.string.greeting, name)
        } else {
            getString(R.string.greeting_default)
        }
    }

    private fun setupFab() {
        binding.fabAddFood.setOnClickListener {
            // Explicit Intent with parameter passing (I3 minimal)
            val intent = Intent(requireContext(), AddFoodActivity::class.java).apply {
                putExtra(AddFoodActivity.EXTRA_LOG_DATE, DateUtil.today())
            }
            addFoodLauncher.launch(intent)
        }
    }

    /**
     * Options menu on the Dashboard toolbar (I3 minimal — menus).
     *
     * MenuProvider added with viewLifecycleOwner so it is automatically removed
     * when the view is destroyed, preventing duplicate menu items after navigation.
     */
    private fun setupOptionsMenu() {
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, inflater: MenuInflater) {
                inflater.inflate(R.menu.main_menu, menu)
            }

            override fun onMenuItemSelected(item: MenuItem): Boolean = when (item.itemId) {
                R.id.menu_share    -> { shareProgress(); true }
                R.id.menu_settings -> {
                    (requireActivity() as MainActivity).navigateTo(R.id.nav_settings)
                    true
                }
                R.id.menu_about    -> { showAbout(); true }
                else               -> false
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    // -------------------------------------------------------------------------
    // ViewModel observation
    // -------------------------------------------------------------------------

    private fun observeViewModel() {
        viewModel.todayTotals.observe(viewLifecycleOwner) { totals ->
            binding.calorieRing.setProgress(totals.kcal, viewModel.dailyTarget)
        }

        viewModel.todayLog.observe(viewLifecycleOwner) { entries ->
            adapter.submitList(entries)
            val isEmpty = entries.isEmpty()
            binding.tvEmpty.visibility   = if (isEmpty) View.VISIBLE else View.GONE
            binding.rvFoodLog.visibility = if (isEmpty) View.GONE   else View.VISIBLE
        }
    }

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    private fun confirmDelete(entry: FoodLogEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.dialog_delete_food_title)
            .setMessage(R.string.dialog_delete_food_message)
            .setPositiveButton(R.string.btn_delete) { _, _ -> viewModel.deleteEntry(entry.id) }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    /**
     * Implicit Intent — ACTION_SEND with text/plain (I3 minimal).
     * Guarded with try-catch so the app does not crash on devices without
     * a sharing target (required by I6 secure-coding principles).
     */
    private fun shareProgress() {
        val totals = viewModel.todayTotals.value ?: return
        val text = getString(R.string.share_progress_text, totals.kcal, viewModel.dailyTarget)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            startActivity(Intent.createChooser(intent, getString(R.string.menu_share)))
        } catch (_: ActivityNotFoundException) { /* no app to share — silently ignore */ }
    }

    private fun showAbout() {
        AboutDialogFragment().show(parentFragmentManager, AboutDialogFragment.TAG)
    }

    /**
     * Request POST_NOTIFICATIONS only on API 33+ and only when not already granted.
     * On API 26–32 the manifest declaration alone is sufficient (normal permission —
     * implicitly granted at install, never revocable by the user).
     */
    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !RuntimePermission.isNotificationGranted(requireContext())
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}