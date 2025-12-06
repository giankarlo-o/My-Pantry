package com.example.mypantry.data.model

// data class joining the RecipeIngredient and Ingredient entities for display in the UI
data class RecipeIngredientWithDetails(
    // fields from the RecipeIngredient entity
    val recipeID: Int,
    val ingredientID: Int,
    val quantity: Double,
    val unit: String,

    // fields from the Ingredient entity
    val ingredientName: String
)
