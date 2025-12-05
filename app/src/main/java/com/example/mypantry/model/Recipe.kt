package com.example.mypantry.model

data class Recipe(
    val id: String, // primary key
    val name: String,
    val baseServings: Int, // required for math logic, scaling servings
    val timeMinutes: Int, // for display and filtering/sorting
    val ingredients: List<RecipeIngredient>, // for ordered list display
    val steps: List<String>,
    val notes: String
)
