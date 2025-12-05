package com.example.mypantry.model

data class PlannerMeal(
    val id: String, // primary key
    val recipeID: String, // references scheduled Recipe
    var date: Long, // for meal planning feature
    var mealType: String, // for UI grouping ("Breakfast", "Lunch", etc.)
    var plannedServings: Int, // for ingredient subtraction math logic
)
