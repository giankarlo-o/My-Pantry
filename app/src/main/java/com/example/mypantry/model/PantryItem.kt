package com.example.mypantry.model

data class PantryItem(
    val ingredientID: String, // references Ingredient entity
    var currentQuantity: Double, // math logic to subtract from pantry
    var lowStockThreshold: Double, // used by user to get alert of low stock
    var needsBuying: Boolean // used for shopping list and alert
)
