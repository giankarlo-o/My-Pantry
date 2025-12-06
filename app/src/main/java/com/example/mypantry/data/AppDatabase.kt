package com.example.mypantry.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mypantry.data.dao.IngredientDao
import com.example.mypantry.data.dao.LogDao
import com.example.mypantry.data.dao.PantryDao
import com.example.mypantry.data.dao.PlannerMealDao
import com.example.mypantry.data.dao.RecipeDao
import com.example.mypantry.data.dao.RecipeIngredientDao
import com.example.mypantry.data.model.Ingredient
import com.example.mypantry.data.model.Log
import com.example.mypantry.data.model.PantryItem
import com.example.mypantry.data.model.PlannerMeal
import com.example.mypantry.data.model.Recipe
import com.example.mypantry.data.model.RecipeIngredient

@Database(
    entities = [
        Ingredient::class,
        PantryItem::class,
        Recipe::class,
        RecipeIngredient::class,
        PlannerMeal::class,
        Log::class
    ],
    version = 1,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase() {
    // abstract methods to access the DAOs for each entity
    abstract fun ingredientDao(): IngredientDao
    abstract fun pantryDao(): PantryDao
    abstract fun recipeDao(): RecipeDao
    abstract fun plannerMealDao(): PlannerMealDao
    abstract fun logDao(): LogDao
    abstract fun recipeIngredientDao(): RecipeIngredientDao

    companion object {
        // singleton instance of the database
        @Volatile
        private var Instance: AppDatabase? = null

        // method to get the database instance
        fun getDatabase(context: Context): AppDatabase {
            // if the instance is not null, return it, otherwise create a new instance
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "app_database"
                )
                    // fallback to destructive migration when the schema changes
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it } // assign the new instance to the singleton
            }
        }
    }
}