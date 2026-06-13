package hr.algebra.androidfinal.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.FragmentStepGoalBinding
import hr.algebra.androidfinal.domain.model.Goal
import hr.algebra.androidfinal.util.animation.popIn

class StepGoalFragment : Fragment() {

    private var _binding: FragmentStepGoalBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OnboardingViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStepGoalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        when (viewModel.goal.value) {
            Goal.LOSE_WEIGHT -> binding.rbLoseWeight.isChecked = true
            Goal.MAINTAIN    -> binding.rbMaintain.isChecked = true
            Goal.GAIN_WEIGHT -> binding.rbGainWeight.isChecked = true
            else             -> {}
        }

        binding.rgGoal.setOnCheckedChangeListener { _, checkedId ->
            viewModel.goal.value = when (checkedId) {
                binding.rbLoseWeight.id -> Goal.LOSE_WEIGHT
                binding.rbMaintain.id   -> Goal.MAINTAIN
                binding.rbGainWeight.id -> Goal.GAIN_WEIGHT
                else                    -> null
            }
        }

        viewModel.dailyTargetPreview.observe(viewLifecycleOwner) { target ->
            if (target != null) {
                binding.tvTargetPreview.text = getString(R.string.format_kcal, target)
                if (binding.cardTargetPreview.visibility != View.VISIBLE) {
                    binding.cardTargetPreview.popIn()
                }
            } else {
                binding.cardTargetPreview.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}