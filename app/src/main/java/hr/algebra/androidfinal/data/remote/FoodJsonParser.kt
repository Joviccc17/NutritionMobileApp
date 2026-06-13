package hr.algebra.androidfinal.data.remote

import hr.algebra.androidfinal.domain.model.FoodItem
import hr.algebra.androidfinal.domain.model.FoodSource
import org.json.JSONObject

/**
 * Parses the Open Food Facts search JSON response into a list of FoodItem.
 *
 * Defensive rules (many OFF products have incomplete data):
 *  - Skip products with a blank product_name.
 *  - Skip products missing energy-kcal_100g (kcal < 0 sentinel from optDouble).
 *  - Coerce all other macros to 0 if absent so the domain model is always valid.
 *  - Use org.json — no Gson/Moshi to keep the dependency list clean and the
 *    threading story (Handler/Looper) as the sole async mechanism.
 */
object FoodJsonParser {

    fun parse(json: String): List<FoodItem> {
        val root     = JSONObject(json)
        val products = root.optJSONArray("products") ?: return emptyList()

        return buildList {
            for (i in 0 until products.length()) {
                val product = products.optJSONObject(i) ?: continue

                val name = product.optString("product_name").trim()
                if (name.isBlank()) continue

                val nutriments = product.optJSONObject("nutriments") ?: continue
                val kcal = nutriments.optDouble("energy-kcal_100g", -1.0)
                if (kcal < 0) continue   // product has no calorie data — useless for this app

                val protein = nutriments.optDouble("proteins_100g",       0.0).coerceAtLeast(0.0)
                val carbs   = nutriments.optDouble("carbohydrates_100g",  0.0).coerceAtLeast(0.0)
                val fat     = nutriments.optDouble("fat_100g",             0.0).coerceAtLeast(0.0)
                val barcode = product.optString("code").trim().takeIf { it.isNotBlank() }

                add(
                    FoodItem(
                        name           = name,
                        kcalPer100g    = kcal,
                        proteinPer100g = protein,
                        carbsPer100g   = carbs,
                        fatPer100g     = fat,
                        source         = FoodSource.OPEN_FOOD_FACTS,
                        offBarcode     = barcode
                    )
                )
            }
        }
    }
}