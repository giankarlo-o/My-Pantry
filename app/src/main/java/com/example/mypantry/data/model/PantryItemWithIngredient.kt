package com.example.mypantry.data.model

// data class joining the PantryItem and Ingredient entities for display in the UI
data class PantryItemWithIngredient(
    // fields from the PantryItem entity
    val id: Int,
    val ingredientID: Int,
    val currentQuantity: Double,
    val unit: String,
    val lowStockThreshold: Double,
    val needsBuying: Boolean,

    // fields from the Ingredient entity
    val ingredientName: String
)
