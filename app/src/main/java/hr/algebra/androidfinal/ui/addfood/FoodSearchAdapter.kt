package hr.algebra.androidfinal.ui.addfood

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import hr.algebra.androidfinal.databinding.ItemFoodSearchBinding
import hr.algebra.androidfinal.domain.model.FoodItem
import java.util.Locale

class FoodSearchAdapter(
    private val onAdd:       (FoodItem) -> Unit,
    private val onViewOnOff: (FoodItem) -> Unit
) : ListAdapter<FoodItem, FoodSearchAdapter.FoodSearchViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodSearchViewHolder {
        val binding = ItemFoodSearchBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FoodSearchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodSearchViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FoodSearchViewHolder(
        private val binding: ItemFoodSearchBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FoodItem) {
            binding.tvProductName.text = item.name
            binding.tvKcalPer100g.text = String.format(Locale.getDefault(), "%.0f kcal", item.kcalPer100g)
            binding.tvMacros.text = String.format(
                Locale.getDefault(),
                "P: %.1fg  C: %.1fg  F: %.1fg",
                item.proteinPer100g, item.carbsPer100g, item.fatPer100g
            )

            binding.btnAdd.setOnClickListener       { onAdd(item)       }
            binding.btnViewOff.setOnClickListener   { onViewOnOff(item) }

            // hide "View on OFF" when there is no barcode to build a URL from
            binding.btnViewOff.isEnabled = item.offBarcode != null
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<FoodItem>() {
            override fun areItemsTheSame(a: FoodItem, b: FoodItem) =
                // prefer barcode equality; fall back to name+kcal for manual/no-barcode results
                if (a.offBarcode != null && b.offBarcode != null) a.offBarcode == b.offBarcode
                else a.name == b.name && a.kcalPer100g == b.kcalPer100g

            override fun areContentsTheSame(a: FoodItem, b: FoodItem) = a == b
        }
    }
}