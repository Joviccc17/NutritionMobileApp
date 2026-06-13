package hr.algebra.androidfinal.ui.addfood

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.FragmentManualEntryBinding
import hr.algebra.androidfinal.domain.model.FoodLogEntry
import hr.algebra.androidfinal.util.DateUtil

class ManualEntryFragment : Fragment() {

    private var _binding: FragmentManualEntryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddFoodViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentManualEntryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogFood.setOnClickListener { attemptLog() }
    }

    private fun attemptLog() {
        val name = binding.etFoodName.text?.toString()?.trim() ?: ""
        val kcalStr = binding.etKcal.text?.toString()?.trim() ?: ""

        if (name.isBlank()) {
            binding.tilFoodName.error = getString(R.string.error_required)
            return
        } else {
            binding.tilFoodName.error = null
        }

        val kcal = kcalStr.toIntOrNull()
        if (kcal == null || kcal < 0) {
            binding.tilKcal.error = getString(R.string.error_invalid_number)
            return
        } else {
            binding.tilKcal.error = null
        }

        val logDate = requireActivity().intent
            .getStringExtra(AddFoodActivity.EXTRA_LOG_DATE)
            ?: DateUtil.today()

        val entry = FoodLogEntry(
            nameSnapshot  = name,
            kcal          = kcal,
            proteinG      = binding.etProtein.text?.toString()?.toDoubleOrNull()?.toInt() ?: 0,
            carbsG        = binding.etCarbs.text?.toString()?.toDoubleOrNull()?.toInt() ?: 0,
            fatG          = binding.etFat.text?.toString()?.toDoubleOrNull()?.toInt() ?: 0,
            loggedAtEpoch = System.currentTimeMillis(),
            logDate       = logDate
        )

        viewModel.insert(entry) { _ ->
            Toast.makeText(requireContext(), R.string.food_logged_success, Toast.LENGTH_SHORT).show()
            requireActivity().setResult(Activity.RESULT_OK)
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}