package hr.algebra.androidfinal.ui.addfood

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import hr.algebra.androidfinal.databinding.ItemLocalFoodBinding
import hr.algebra.androidfinal.domain.model.FoodItem
import hr.algebra.androidfinal.domain.model.FoodSource
import java.util.Locale

class LocalFoodAdapter(
    private val onAdd: (FoodItem) -> Unit
) : ListAdapter<FoodItem, LocalFoodAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLocalFoodBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    inner class ViewHolder(
        private val binding: ItemLocalFoodBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FoodItem) {
            binding.tvFoodName.text = item.name
            binding.tvKcal.text     = String.format(Locale.getDefault(), "%.0f kcal", item.kcalPer100g)
            binding.tvMacros.text   = String.format(
                Locale.getDefault(),
                "P: %.1fg  C: %.1fg  F: %.1fg  · per 100g",
                item.proteinPer100g, item.carbsPer100g, item.fatPer100g
            )
            binding.tvSource.text = if (item.source == FoodSource.OPEN_FOOD_FACTS) "Open Food Facts" else "local"
            binding.btnAdd.setOnClickListener { onAdd(item) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<FoodItem>() {
            override fun areItemsTheSame(a: FoodItem, b: FoodItem) = a.id == b.id
            override fun areContentsTheSame(a: FoodItem, b: FoodItem) = a == b
        }
    }
}
