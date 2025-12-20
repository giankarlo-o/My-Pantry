package com.example.mypantry.data.dao

import androidx.room.*
import com.example.mypantry.data.model.Ingredient
import com.example.mypantry.data.model.Recipe
import kotlinx.coroutines.flow.Flow

// Data Access Object (DAO) for the PantryItem entity
@Dao
interface RecipeDao {
    // insert a new recipe with ingredients. if the recipe already exists, replace it
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeWithIngredients(recipe: Recipe, ingredients: List<Ingredient>): Long

    // insert a new recipe. if the recipe already exists, replace it
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: Recipe): Long

    // update an existing recipe
    @Update
    suspend fun update(recipe: Recipe)

    // delete a recipe
    @Delete
    suspend fun delete(recipe: Recipe)

    // get all recipes, sorted by name
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    fun getAllRecipes(): Flow<List<Recipe>>

    // get a single recipe by its ID
    @Query("SELECT * FROM recipes WHERE id = :id")
    fun getRecipe(id: Int): Flow<Recipe>
}