package com.example.mypantry.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_plans")


data class PlannerMeal(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // primary key
    val recipeID: Int, // references scheduled Recipe
    val date: Long, // for meal planning feature
    val mealType: String, // for UI grouping ("Breakfast", "Lunch", etc.)
    val plannedServings: Int, // for ingredient math logic
)
