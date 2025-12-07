package com.example.mypantry.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ingredients")

data class Ingredient(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // primary key
    val name: String,
    val unit: String,
    val category: String? = null // optional category for filtering
)
