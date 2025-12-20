package com.example.mypantry.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mypantry.data.db.SampleData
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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
@TypeConverters(Converters::class)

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

        // callback to seed the database with sample data
        private class AppDatabaseCallback(
            private val scope: CoroutineScope
        ) : Callback() {
            // on creation of the database, seed it with sample data
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)

                // get the database instance
                Instance?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        // seed the database with sample data
                        SampleData.seedDatabase(
                            ingredientDao = database.ingredientDao(),
                            pantryDao = database.pantryDao(),
                            recipeDao = database.recipeDao(),
                            recipeIngredientDao = database.recipeIngredientDao(),
                            logDao = database.logDao(),
                            plannerMealDao = database.plannerMealDao()
                        )
                    }
                }
            }
        }

        // method to get the database instance
        fun getDatabase(context: Context): AppDatabase {
            // create a new coroutine scope
            val applicationScope = CoroutineScope(Dispatchers.Default)

            // if the instance is not null, return it, otherwise create a new instance
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "app_database"
                )
                    // add a callback to seed the database with sample data
                    .addCallback(AppDatabaseCallback(applicationScope))
                    // fallback to destructive migration when the schema changes
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it } // assign the new instance to the singleton
            }
        }
    }
}