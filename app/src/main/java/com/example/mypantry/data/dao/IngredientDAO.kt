package com.example.mypantry.data.dao

import androidx.room.*
import com.example.mypantry.data.model.Ingredient
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredientDao {
    // insert a new ingredient. if the ingredient already exists, replace it
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ingredient: Ingredient): Long // returns the ID of the inserted ingredient

    // update an existing ingredient
    @Update
    suspend fun update(ingredient: Ingredient)

    // delete an ingredient
    @Delete
    suspend fun delete(ingredient: Ingredient)

    // get a single ingredient by its ID
    @Query("SELECT * from ingredients WHERE id = :id")
    fun getIngredientById(id: Int): Flow<Ingredient>

    // get all ingredients, sorted by name
    @Query("SELECT * from ingredients ORDER BY name ASC")
    fun getAllIngredients(): Flow<List<Ingredient>>

    //
    @Query("SELECT * FROM ingredients WHERE name = :name LIMIT 1")
    fun getIngredientByName(name: String): Ingredient?
}