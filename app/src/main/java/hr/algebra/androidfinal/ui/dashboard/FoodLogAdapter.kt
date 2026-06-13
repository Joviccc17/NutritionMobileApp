package hr.algebra.androidfinal.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.ItemFoodLogBinding
import hr.algebra.androidfinal.domain.model.FoodLogEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ListAdapter with DiffUtil — no manual notifyDataSetChanged() calls needed.
 * The ViewHolder pattern amortises the cost of View.findViewById across recycled rows.
 */
class FoodLogAdapter(
    private val onDelete: (FoodLogEntry) -> Unit
) : ListAdapter<FoodLogEntry, FoodLogAdapter.FoodLogViewHolder>(DIFF_CALLBACK) {

    private val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())

    inner class FoodLogViewHolder(
        private val binding: ItemFoodLogBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: FoodLogEntry) {
            val ctx = binding.root.context
            binding.tvFoodName.text = entry.nameSnapshot
            binding.tvKcal.text     = ctx.getString(R.string.food_kcal, entry.kcal)
            binding.tvTime.text     = ctx.getString(R.string.food_logged_at, timeFmt.format(Date(entry.loggedAtEpoch)))

            val hasMacros = entry.proteinG > 0 || entry.carbsG > 0 || entry.fatG > 0
            binding.tvMacros.text = if (hasMacros) {
                ctx.getString(R.string.food_macros, entry.proteinG, entry.carbsG, entry.fatG)
            } else ""

            binding.btnDelete.setOnClickListener { onDelete(entry) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodLogViewHolder {
        val binding = ItemFoodLogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FoodLogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodLogViewHolder, position: Int) =
        holder.bind(getItem(position))

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<FoodLogEntry>() {
            override fun areItemsTheSame(old: FoodLogEntry, new: FoodLogEntry) = old.id == new.id
            override fun areContentsTheSame(old: FoodLogEntry, new: FoodLogEntry) = old == new
        }
    }
}