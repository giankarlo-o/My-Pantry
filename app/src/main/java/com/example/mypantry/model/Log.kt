package com.example.mypantry.model

data class Log(
    val id: String, // primary key
    val recipeID: String, // references Recipe entity
    val dateLogged: Long, // for history sorting
    var notes: String, // user review/notes on the meal
    var imagePath: String, // for user uploaded picture
    var servingsMade: Int // for subtraction math logic
)
