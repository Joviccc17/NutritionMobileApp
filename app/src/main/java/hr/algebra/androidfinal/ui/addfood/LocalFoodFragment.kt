package hr.algebra.androidfinal.ui.addfood

import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.FragmentLocalFoodBinding
import hr.algebra.androidfinal.domain.model.FoodItem
import hr.algebra.androidfinal.domain.model.FoodLogEntry
import hr.algebra.androidfinal.util.DateUtil
import kotlin.math.roundToInt

class LocalFoodFragment : Fragment() {

    private var _binding: FragmentLocalFoodBinding? = null
    private val binding get() = _binding!!

    private val localVm: LocalFoodViewModel by viewModels()
    private val addVm:   AddFoodViewModel   by activityViewModels()

    private lateinit var adapter: LocalFoodAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLocalFoodBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = LocalFoodAdapter(onAdd = ::showServingDialog)
        binding.rvLocalFood.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter        = this@LocalFoodFragment.adapter
            setHasFixedSize(false)
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) = Unit
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                localVm.setQuery(s?.toString().orEmpty())
            }
        })

        localVm.filtered.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            binding.rvLocalFood.isVisible = items.isNotEmpty()
            binding.tvEmpty.isVisible     = items.isEmpty()
        }
    }

    private fun showServingDialog(item: FoodItem) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_serving_input, null, false)
        val etGrams = dialogView.findViewById<EditText>(R.id.etServingGrams)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_serving_title)
            .setMessage(item.name)
            .setView(dialogView)
            .setPositiveButton(R.string.btn_add) { _, _ ->
                val grams = etGrams.text?.toString()?.toDoubleOrNull() ?: 100.0
                if (grams > 0) logFood(item, grams)
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun logFood(item: FoodItem, servingGrams: Double) {
        val scaled  = item.forServingG(servingGrams)
        val logDate = activity?.intent?.getStringExtra(AddFoodActivity.EXTRA_LOG_DATE)
            ?: DateUtil.today()

        val entry = FoodLogEntry(
            nameSnapshot  = item.name,
            kcal          = scaled.kcalPer100g.roundToInt(),
            proteinG      = scaled.proteinPer100g.roundToInt(),
            carbsG        = scaled.carbsPer100g.roundToInt(),
            fatG          = scaled.fatPer100g.roundToInt(),
            loggedAtEpoch = System.currentTimeMillis(),
            logDate       = logDate
        )

        addVm.insert(entry) {
            requireActivity().setResult(Activity.RESULT_OK)
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
