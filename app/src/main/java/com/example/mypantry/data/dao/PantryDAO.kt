package com.example.mypantry.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.mypantry.data.model.PantryItem
import com.example.mypantry.data.model.PantryItemWithIngredient
import kotlinx.coroutines.flow.Flow

// Data Access Object (DAO) for the PantryItem entity
@Dao
interface PantryDao {
    // insert a new pantry item. if the item already exists, replace it
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PantryItem)

    // update an existing pantry item
    @Update
    suspend fun update(item: PantryItem)

    // delete a pantry item
    @Delete
    suspend fun delete(item: PantryItem)

    // get a single pantry item by its ID
    @Query("SELECT * FROM pantry_items WHERE id = :id")
    fun getItem(id: Int): Flow<PantryItem>

    // get a single pantry item with its associated ingredient name
    @Transaction
    @Query("""
        SELECT 
            P.id, P.ingredientID, P.currentQuantity, P.unit, P.lowStockThreshold, P.needsBuying,
            I.name AS ingredientName
        FROM pantry_items AS P
        INNER JOIN ingredients AS I ON P.ingredientID = I.id
        WHERE P.id = :id
    """)
    fun getItemWithIngredient(id: Int): Flow<PantryItemWithIngredient>

    // get all pantry items joined with their ingredient name, sorted by ingredient name
    @Transaction
    @Query("""
        SELECT 
            P.id, P.ingredientID, P.currentQuantity, P.unit, P.lowStockThreshold, P.needsBuying,
            I.name AS ingredientName
        FROM pantry_items AS P
        INNER JOIN ingredients AS I ON P.ingredientID = I.id
        ORDER BY I.name ASC
    """)
    fun getAllItemsWithIngredient(): Flow<List<PantryItemWithIngredient>>

    //
    @Transaction
    @Query("SELECT * FROM pantry_items")
    fun getAllItems(): Flow<List<PantryItem>>

    // get all ingredient IDs in the pantry
    @Query("SELECT DISTINCT ingredientID FROM pantry_items")
    fun getAllIngredientIds(): Flow<List<Int>>
}