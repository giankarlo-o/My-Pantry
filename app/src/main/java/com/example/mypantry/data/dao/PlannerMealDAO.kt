package com.example.mypantry.data.dao

import androidx.room.Dao
import androidx.room.*
import com.example.mypantry.data.model.PlannerMeal
import kotlinx.coroutines.flow.Flow

// Data Access Object (DAO) for the PlannerMeal entity
@Dao
interface PlannerMealDao {
    // insert a new meal. if the meal already exists, replace it
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meal: PlannerMeal)

    // update an existing meal
    @Update
    suspend fun update(meal: PlannerMeal)

    // delete a meal
    @Delete
    suspend fun delete(meal: PlannerMeal)

    // get all meal plans, ordered by date
    @Query("SELECT * from meal_plans ORDER BY date ASC")
    fun getAllMealPlans(): Flow<List<PlannerMeal>>

    // get meal plans for a specific date range (for planner view)
    @Query("SELECT * from meal_plans WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getMealPlansByDateRange(startDate: Long, endDate: Long): Flow<List<PlannerMeal>>
}