package com.example.mypantry.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")

data class Recipe(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // primary key
    val name: String,
    val baseServings: Int, // required for math logic, scaling servings
    val timeMinutes: Int, // for display and filtering/sorting
    val ingredients: List<RecipeIngredient>, // for ordered list display
    val steps: List<String>,
    val notes: String,
    val imagePath: String // local path to user uploaded image
)
