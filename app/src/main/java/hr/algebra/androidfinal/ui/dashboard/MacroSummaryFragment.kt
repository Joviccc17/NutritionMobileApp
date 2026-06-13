package hr.algebra.androidfinal.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.FragmentMacroSummaryBinding

/**
 * Static fragment — declared in fragment_dashboard.xml via android:name, not added
 * at runtime. Shares DashboardViewModel with DashboardFragment via activityViewModels()
 * so both stay in sync without any explicit wiring.
 *
 * Defense talking point (I3 static vs dynamic):
 *   Static: this fragment is inflated as part of the layout XML — the system adds it
 *   automatically when the layout is inflated; the host cannot remove it dynamically.
 *   Dynamic: the drawer destinations (History, Profile, Settings) are added/replaced
 *   by MainActivity's FragmentManager at runtime via replace() + addToBackStack().
 */
class MacroSummaryFragment : Fragment() {

    private var _binding: FragmentMacroSummaryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMacroSummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.todayTotals.observe(viewLifecycleOwner) { totals ->
            binding.tvProtein.text = getString(R.string.macro_grams, totals.proteinG)
            binding.tvCarbs.text   = getString(R.string.macro_grams, totals.carbsG)
            binding.tvFat.text     = getString(R.string.macro_grams, totals.fatG)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
