package com.example.mypantry.model

data class RecipeIngredient(
    val ingredientID: Int, // links to generic Ingredient
    val quantity: Double // required for math logic
)
