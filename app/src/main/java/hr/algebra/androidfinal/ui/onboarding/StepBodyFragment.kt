package hr.algebra.androidfinal.ui.onboarding

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.FragmentStepBodyBinding
import hr.algebra.androidfinal.domain.model.ActivityLevel

class StepBodyFragment : Fragment() {

    private var _binding: FragmentStepBodyBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OnboardingViewModel by activityViewModels()

    private val activityLevels = ActivityLevel.entries.toTypedArray()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStepBodyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val labels = activityLevels.map { getString(activityLevelLabel(it)) }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, labels)
        binding.actvActivityLevel.setAdapter(adapter)

        binding.etHeight.setText(viewModel.heightCm.value?.toString() ?: "")
        binding.etWeight.setText(viewModel.weightKg.value?.toString() ?: "")
        viewModel.activityLevel.value?.let { level ->
            binding.actvActivityLevel.setText(getString(activityLevelLabel(level)), false)
        }

        binding.etHeight.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.heightCm.value = s?.toString()?.toDoubleOrNull()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.etWeight.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.weightKg.value = s?.toString()?.toDoubleOrNull()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.actvActivityLevel.setOnItemClickListener { _, _, position, _ ->
            viewModel.activityLevel.value = activityLevels[position]
        }
    }

    private fun activityLevelLabel(level: ActivityLevel): Int = when (level) {
        ActivityLevel.SEDENTARY         -> R.string.activity_sedentary
        ActivityLevel.LIGHTLY_ACTIVE    -> R.string.activity_lightly_active
        ActivityLevel.MODERATELY_ACTIVE -> R.string.activity_moderately_active
        ActivityLevel.VERY_ACTIVE       -> R.string.activity_very_active
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
