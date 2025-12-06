package com.example.mypantry.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "pantry_items",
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
