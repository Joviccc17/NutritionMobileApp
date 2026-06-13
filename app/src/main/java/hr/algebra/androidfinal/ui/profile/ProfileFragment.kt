package hr.algebra.androidfinal.ui.profile

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.snackbar.Snackbar
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.FragmentProfileBinding
import hr.algebra.androidfinal.domain.CalorieCalculator
import hr.algebra.androidfinal.domain.model.ActivityLevel
import hr.algebra.androidfinal.domain.model.Gender
import hr.algebra.androidfinal.domain.model.Goal
import hr.algebra.androidfinal.domain.model.User

/**
 * View / edit the user profile (I3 minimal — one of the drawer destinations).
 * Reuses CalorieCalculator to show a live target preview as fields change — same
 * calculator used in onboarding and the DB, so values are always consistent.
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    /** The user as loaded from DB; id is carried through on save. */
    private var loadedUser: User? = null

    /** Guard: fill the form only on the first emission, not on every LiveData update. */
    private var filledFromUser = false

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDropdowns()
        setupLiveTargetPreview()
        setupSaveButton()

        viewModel.user.observe(viewLifecycleOwner) { user ->
            loadedUser = user
            if (user != null && !filledFromUser) {
                fillForm(user)
                filledFromUser = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // ── Setup ─────────────────────────────────────────────────────────────────

    private fun setupDropdowns() {
        val activityLabels = resources.getStringArray(R.array.activity_level_entries)
        binding.actvActivity.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, activityLabels)
        )

        val goalLabels = resources.getStringArray(R.array.goal_entries)
        binding.actvGoal.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, goalLabels)
        )
    }

    /**
     * Attaches TextWatchers / selection listeners to every field so the
     * daily target preview updates as the user types — same UX as onboarding Step 3.
     */
    private fun setupLiveTargetPreview() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) = Unit
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) { updateTargetPreview() }
        }
        binding.etName.addTextChangedListener(watcher)
        binding.etAge.addTextChangedListener(watcher)
        binding.etHeight.addTextChangedListener(watcher)
        binding.etWeight.addTextChangedListener(watcher)
        binding.actvActivity.addTextChangedListener(watcher)
        binding.actvGoal.addTextChangedListener(watcher)
        binding.rgGender.setOnCheckedChangeListener { _, _ -> updateTargetPreview() }
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            val user = buildUserFromForm()
            if (user == null) {
                Snackbar.make(binding.root, R.string.error_fill_all_fields, Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.save(user)
            Snackbar.make(binding.root, R.string.profile_saved, Snackbar.LENGTH_SHORT).show()
        }
    }

    // ── Live preview ──────────────────────────────────────────────────────────

    private fun updateTargetPreview() {
        val user = buildUserFromForm() ?: return
        val target = CalorieCalculator.dailyTarget(user)
        binding.tvTargetPreview.text = getString(R.string.daily_target_preview, target)
    }

    // ── Form ↔ model helpers ──────────────────────────────────────────────────

    private fun fillForm(user: User) {
        binding.etName.setText(user.name)
        binding.etAge.setText(user.age.toString())
        binding.etHeight.setText(user.heightCm.toString())
        binding.etWeight.setText(user.weightKg.toString())

        when (user.gender) {
            Gender.MALE   -> binding.rbMale.isChecked   = true
            Gender.FEMALE -> binding.rbFemale.isChecked = true
        }

        // Use false so the dropdown does not filter to just the selected item
        val activityLabels = resources.getStringArray(R.array.activity_level_entries)
        binding.actvActivity.setText(activityLabels[user.activityLevel.ordinal], false)

        val goalLabels = resources.getStringArray(R.array.goal_entries)
        binding.actvGoal.setText(goalLabels[user.goal.ordinal], false)

        binding.tvTargetPreview.text = getString(R.string.daily_target_preview, user.dailyTargetKcal)
    }

    /**
     * Reads all form fields and returns a [User] if all required fields are valid,
     * or null if any field is missing / unparseable.
     */
    private fun buildUserFromForm(): User? {
        val name   = binding.etName.text?.toString()?.trim().orEmpty()
        val age    = binding.etAge.text?.toString()?.toIntOrNull()
        val height = binding.etHeight.text?.toString()?.toDoubleOrNull()
        val weight = binding.etWeight.text?.toString()?.toDoubleOrNull()

        val gender = when (binding.rgGender.checkedRadioButtonId) {
            R.id.rbMale   -> Gender.MALE
            R.id.rbFemale -> Gender.FEMALE
            else          -> null
        }

        val activityLabels = resources.getStringArray(R.array.activity_level_entries)
        val activityIdx    = activityLabels.indexOf(binding.actvActivity.text.toString())
        val activity       = ActivityLevel.entries.getOrNull(activityIdx)

        val goalLabels = resources.getStringArray(R.array.goal_entries)
        val goalIdx    = goalLabels.indexOf(binding.actvGoal.text.toString())
        val goal       = Goal.entries.getOrNull(goalIdx)

        if (name.isBlank() || age == null || height == null || weight == null
            || gender == null || activity == null || goal == null) return null

        return User(
            id            = loadedUser?.id ?: 0L,
            name          = name,
            age           = age,
            gender        = gender,
            heightCm      = height,
            weightKg      = weight,
            activityLevel = activity,
            goal          = goal
        )
    }
}