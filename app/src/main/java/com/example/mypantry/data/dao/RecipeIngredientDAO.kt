package com.example.mypantry.data.dao

import androidx.room.*
import com.example.mypantry.data.model.RecipeIngredient
import com.example.mypantry.data.model.RecipeIngredientWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeIngredientDao {
    // insert a new recipe ingredient. if the ingredient already exists, replace it
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipeIngredient: RecipeIngredient)

    // update an existing recipe ingredient
    @Update
    suspend fun update(recipeIngredient: RecipeIngredient)

    // delete a recipe ingredient
    @Delete
    suspend fun delete(recipeIngredient: RecipeIngredient)

    // get all ingredients for a specific recipe, sorted by ingredient name
    @Transaction
    @Query("""
        SELECT 
            R.recipeID, R.ingredientID, R.quantity, R.unit, 
            I.name AS ingredientName
        FROM recipe_ingredients AS R
        INNER JOIN ingredients AS I ON R.ingredientID = I.id
        WHERE R.recipeID = :recipeID
        ORDER BY I.name ASC
    """)
    fun getIngredientsForRecipe(recipeID: Int): Flow<List<RecipeIngredientWithDetails>>

    // get all recipe ingredients in the database, sorted by ingredient name
    @Transaction
    @Query("""
        SELECT 
            R.recipeID, R.ingredientID, R.quantity, R.unit, 
            I.name AS ingredientName
        FROM recipe_ingredients AS R
        INNER JOIN ingredients AS I ON R.ingredientID = I.id
        ORDER BY I.name ASC
        """)
    fun getAllRecipeIngredientsWithDetails(): Flow<List<RecipeIngredientWithDetails>>
}