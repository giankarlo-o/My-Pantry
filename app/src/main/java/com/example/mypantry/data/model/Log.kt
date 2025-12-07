package com.example.mypantry.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "log",
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"],
            childColumns = ["recipeID"],
            onDelete = ForeignKey.NO_ACTION
        )
    ]
)

data class Log(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // primary key
    val recipeID: String, // foreign key to Recipe entity
    val dateLogged: Long, // timestamp for history sorting
    val notes: String, // user review/notes on the meal
    val imagePath: String, // local path to user uploaded image
    val servingsMade: Int // for math logic
)