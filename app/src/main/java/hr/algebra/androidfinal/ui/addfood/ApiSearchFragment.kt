package hr.algebra.androidfinal.ui.addfood

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.FragmentApiSearchBinding
import hr.algebra.androidfinal.domain.model.FoodLogEntry
import hr.algebra.androidfinal.domain.model.FoodItem
import hr.algebra.androidfinal.ui.common.UiState
import hr.algebra.androidfinal.util.DateUtil
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Phase 10 — Open Food Facts search.
 *
 * Threading summary for the defense:
 *   - The TextWatcher + Handler.postDelayed debounce runs on the main thread.
 *   - FoodSearchViewModel.search() posts the query to the HandlerThread ("off-net")
 *     via OpenFoodFactsClient.bgHandler.
 *   - HttpURLConnection blocks on that background thread; no UI-thread blocking.
 *   - Results are posted back via Handler(Looper.getMainLooper()) inside the client,
 *     so the LiveData observer here always runs on the main thread.
 *
 * I5 desired: async server comms, REST download + JSON parse → entities, Handler/Looper.
 * I6 minimal: ConnectivityManager (checked inside FoodSearchRepository).
 * I3 minimal: implicit Intent ACTION_VIEW to open a product URL in the browser.
 */
class ApiSearchFragment : Fragment() {

    private var _binding: FragmentApiSearchBinding? = null
    private val binding get() = _binding!!

    private val searchVm: FoodSearchViewModel by viewModels()
    private val addVm:    AddFoodViewModel    by activityViewModels()

    // Debounce: wait 400 ms after the user stops typing before firing a request.
    private val debounceHandler = Handler(Looper.getMainLooper())
    private var debounceRunnable: Runnable? = null

    private lateinit var adapter: FoodSearchAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentApiSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearchBox()
        observeResults()

        // Show the prompt text until the user types something.
        showStatus(getString(R.string.search_prompt))
    }

    // ── RecyclerView ─────────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        adapter = FoodSearchAdapter(
            onAdd       = { item -> showServingDialog(item) },
            onViewOnOff = { item -> openOnBrowser(item)    }
        )
        binding.rvResults.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ApiSearchFragment.adapter
            setHasFixedSize(false)
        }
    }

    // ── Search box ───────────────────────────────────────────────────────────

    private fun setupSearchBox() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                debounceRunnable?.let { debounceHandler.removeCallbacks(it) }
                val query = s?.toString().orEmpty()
                if (query.isBlank()) {
                    searchVm.cancelPending()
                    showStatus(getString(R.string.search_prompt))
                    return
                }
                debounceRunnable = Runnable { searchVm.search(query) }
                    .also { debounceHandler.postDelayed(it, DEBOUNCE_MS) }
            }
        })

        // Keyboard "Search" action key fires immediately without waiting for debounce.
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                debounceRunnable?.let { debounceHandler.removeCallbacks(it) }
                val q = binding.etSearch.text?.toString().orEmpty()
                if (q.isNotBlank()) searchVm.search(q)
                true
            } else {
                false
            }
        }
    }

    // ── UiState observer ─────────────────────────────────────────────────────

    private fun observeResults() {
        searchVm.results.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.rvResults.isVisible   = false
                    showStatus(getString(R.string.search_loading))
                }
                is UiState.Success -> {
                    binding.progressBar.isVisible = false
                    binding.tvStatus.isVisible    = false
                    binding.rvResults.isVisible   = true
                    adapter.submitList(state.data)
                }
                is UiState.Empty -> {
                    binding.progressBar.isVisible = false
                    binding.rvResults.isVisible   = false
                    val msg = if (binding.etSearch.text.isNullOrBlank())
                        getString(R.string.search_prompt)
                    else
                        getString(R.string.search_results_empty)
                    showStatus(msg)
                }
                is UiState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.rvResults.isVisible   = false
                    val msg = if (state.message == hr.algebra.androidfinal.data.repository.FoodSearchRepository.ERROR_OFFLINE)
                        getString(R.string.search_offline)
                    else
                        getString(R.string.search_error)
                    showStatus(msg)
                }
            }
        }
    }

    // ── Serving size dialog ───────────────────────────────────────────────────

    private fun showServingDialog(item: FoodItem) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_serving_input, null, false)
        val etGrams = dialogView.findViewById<EditText>(R.id.etServingGrams)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_serving_title)
            .setMessage(item.name)
            .setView(dialogView)
            .setPositiveButton(R.string.btn_add) { _, _ ->
                val grams = etGrams.text?.toString()?.toDoubleOrNull() ?: DEFAULT_SERVING_G
                if (grams > 0) logFood(item, grams)
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun logFood(item: FoodItem, servingGrams: Double) {
        val scaled = item.forServingG(servingGrams)
        val logDate = activity?.intent?.getStringExtra(AddFoodActivity.EXTRA_LOG_DATE)
            ?: DateUtil.today()

        val entry = FoodLogEntry(
            nameSnapshot  = scaled.name,
            kcal          = scaled.kcalPer100g.roundToInt(),
            proteinG      = scaled.proteinPer100g.roundToInt(),
            carbsG        = scaled.carbsPer100g.roundToInt(),
            fatG          = scaled.fatPer100g.roundToInt(),
            loggedAtEpoch = System.currentTimeMillis(),
            logDate       = logDate
        )

        addVm.insert(entry) {
            binding.root.post {
                Snackbar.make(
                    binding.root,
                    getString(R.string.search_food_added, item.name),
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
    }

    // ── "View on Open Food Facts" implicit Intent ─────────────────────────────

    private fun openOnBrowser(item: FoodItem) {
        val barcode = item.offBarcode ?: return
        val url = "https://world.openfoodfacts.org/product/$barcode"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Snackbar.make(binding.root, getString(R.string.error_network), Snackbar.LENGTH_SHORT).show()
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun showStatus(message: String) {
        binding.tvStatus.text      = message
        binding.tvStatus.isVisible = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        debounceRunnable?.let { debounceHandler.removeCallbacks(it) }
        searchVm.cancelPending()
        _binding = null
    }

    companion object {
        private const val DEBOUNCE_MS      = 400L
        private const val DEFAULT_SERVING_G = 100.0
    }
}