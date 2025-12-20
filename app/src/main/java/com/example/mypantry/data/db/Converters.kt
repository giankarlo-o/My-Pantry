package com.example.mypantry.data.db

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

//
class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        // Defines the target type (List<String>) for Gson
        val listType = object : TypeToken<List<String>>() {}.type
        // Handles null/empty JSON string case
        return gson.fromJson<List<String>>(value, listType) ?: emptyList()
    }
}