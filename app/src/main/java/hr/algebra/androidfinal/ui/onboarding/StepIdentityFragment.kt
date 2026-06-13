package hr.algebra.androidfinal.ui.onboarding

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import hr.algebra.androidfinal.databinding.FragmentStepIdentityBinding
import hr.algebra.androidfinal.domain.model.Gender

class StepIdentityFragment : Fragment() {

    private var _binding: FragmentStepIdentityBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OnboardingViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStepIdentityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.etName.setText(viewModel.name.value)
        binding.etAge.setText(viewModel.age.value?.toString() ?: "")

        when (viewModel.gender.value) {
            Gender.MALE   -> binding.rbMale.isChecked = true
            Gender.FEMALE -> binding.rbFemale.isChecked = true
            else          -> {}
        }

        binding.etName.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.name.value = s?.toString() ?: ""
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.etAge.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.age.value = s?.toString()?.toIntOrNull()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.rgGender.setOnCheckedChangeListener { _, checkedId ->
            viewModel.gender.value = when (checkedId) {
                binding.rbMale.id   -> Gender.MALE
                binding.rbFemale.id -> Gender.FEMALE
                else                -> null
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
