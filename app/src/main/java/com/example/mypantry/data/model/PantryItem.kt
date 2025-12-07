package com.example.mypantry.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pantry_items",
    indices = [Index(value = ["ingredientID"])],
    foreignKeys = [
        ForeignKey(
            entity = Ingredient::class,
            parentColumns = ["id"],
            childColumns = ["ingredientID"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)

data class PantryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val ingredientID: Int, // foreign key to Ingredient entity
    val currentQuantity: Double, // math logic to subtract from pantry
    val unit: String, // measurement unit of ingredient
    val lowStockThreshold: Double, // used by user to get alert of low stock
    val needsBuying: Boolean, // used for shopping list and alert
)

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