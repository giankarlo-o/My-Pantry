package com.example.mypantry.data.model

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "recipe_ingredients",
    primaryKeys = ["recipeID", "ingredientID"], // composite primary key
    foreignKeys = [
        ForeignKey(entity = Recipe::class, parentColumns = ["id"], childColumns = ["recipeID"]),
        ForeignKey(entity = Ingredient::class, parentColumns = ["id"], childColumns = ["ingredientID"])
    ]
)

data class RecipeIngredient(
    val recipeID: Int, // links to specific Recipe
    val ingredientID: Int, // links to specific Ingredient
    val quantity: Double, // required for math logic
    val unit: String // measurement unit of ingredient
)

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
