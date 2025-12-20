package com.example.mypantry

import android.app.Application
import android.content.Context
import com.example.mypantry.data.db.AppDatabase
import com.example.mypantry.data.MyPantryRepository

// AppContainer interface for dependency injection
interface AppContainer {
    val myPantryRepository: MyPantryRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    // lazy initialization ensures the database is only created once
    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    // lazy initialization ensures the repository is only created once
    override val myPantryRepository: MyPantryRepository by lazy {
        MyPantryRepository(
            ingredientDao = database.ingredientDao(),
            pantryDao = database.pantryDao(),
            recipeDao = database.recipeDao(),
            plannerMealDao = database.plannerMealDao(),
            logDao = database.logDao(),
            recipeIngredientDao = database.recipeIngredientDao()
        )
    }
}

class ApplicationContainer : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        // initialize the container
        container = DefaultAppContainer(this)
    }
}