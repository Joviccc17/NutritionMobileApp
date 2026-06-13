package hr.algebra.androidfinal.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import hr.algebra.androidfinal.R
import hr.algebra.androidfinal.databinding.ItemHistoryDayBinding
import hr.algebra.androidfinal.databinding.ItemHistoryEntryBinding
import hr.algebra.androidfinal.domain.model.FoodLogEntry

/**
 * Flat-list adapter for the History screen.
 *
 * The data model is a sealed class with two variants:
 *   - DayHeader  — one per calendar date, carries the daily kcal total.
 *   - Entry      — one per FoodLogEntry under that date.
 *
 * Two RecyclerView view types are registered (HEADER / ENTRY) so the framework
 * can recycle each row type independently — the explicit ViewHolder pattern in
 * action (I2 minimal defense point: "different view types, different pools").
 *
 * DiffUtil compares items by structural identity (date string or entry id) so
 * the list animates correctly when new entries are logged.
 */
class HistoryAdapter : ListAdapter<HistoryItem, RecyclerView.ViewHolder>(DIFF) {

    // ── View type routing ─────────────────────────────────────────────────────

    override fun getItemViewType(position: Int) = when (getItem(position)) {
        is HistoryItem.DayHeader -> VIEW_TYPE_HEADER
        is HistoryItem.Entry     -> VIEW_TYPE_ENTRY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_HEADER -> DayHeaderViewHolder(
                ItemHistoryDayBinding.inflate(inflater, parent, false)
            )
            else -> EntryViewHolder(
                ItemHistoryEntryBinding.inflate(inflater, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is HistoryItem.DayHeader -> (holder as DayHeaderViewHolder).bind(item)
            is HistoryItem.Entry     -> (holder as EntryViewHolder).bind(item.entry)
        }
    }

    // ── ViewHolders ──────────────────────────────────────────────────────────

    class DayHeaderViewHolder(
        private val binding: ItemHistoryDayBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HistoryItem.DayHeader) {
            binding.tvDate.text     = item.date
            binding.tvDayTotal.text = binding.root.context
                .getString(R.string.history_day_total, item.totalKcal)
        }
    }

    class EntryViewHolder(
        private val binding: ItemHistoryEntryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: FoodLogEntry) {
            val ctx = binding.root.context
            binding.tvFoodName.text = entry.nameSnapshot
            binding.tvKcal.text     = ctx.getString(R.string.food_kcal, entry.kcal)
            binding.tvMacros.text   = ctx.getString(
                R.string.food_macros, entry.proteinG, entry.carbsG, entry.fatG
            )
        }
    }

    // ── DiffUtil ─────────────────────────────────────────────────────────────

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        private const val VIEW_TYPE_ENTRY  = 1

        private val DIFF = object : DiffUtil.ItemCallback<HistoryItem>() {
            override fun areItemsTheSame(a: HistoryItem, b: HistoryItem) = when {
                a is HistoryItem.DayHeader && b is HistoryItem.DayHeader -> a.date == b.date
                a is HistoryItem.Entry     && b is HistoryItem.Entry     -> a.entry.id == b.entry.id
                else -> false
            }
            override fun areContentsTheSame(a: HistoryItem, b: HistoryItem) = a == b
        }
    }
}

// ── Item model ────────────────────────────────────────────────────────────────

sealed class HistoryItem {
    data class DayHeader(val date: String, val totalKcal: Int) : HistoryItem()
    data class Entry(val entry: FoodLogEntry) : HistoryItem()
}