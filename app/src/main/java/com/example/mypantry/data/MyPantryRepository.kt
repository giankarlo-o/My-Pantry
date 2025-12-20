package com.example.mypantry.data

import com.example.mypantry.data.dao.IngredientDao
import com.example.mypantry.data.dao.LogDao
import com.example.mypantry.data.dao.PantryDao
import com.example.mypantry.data.dao.PlannerMealDao
import com.example.mypantry.data.dao.RecipeDao
import com.example.mypantry.data.dao.RecipeIngredientDao
import com.example.mypantry.data.model.Ingredient
import com.example.mypantry.data.model.Log
import com.example.mypantry.data.model.PantryItem
import com.example.mypantry.data.model.PantryItemWithIngredient
import com.example.mypantry.data.model.PlannerMeal
import com.example.mypantry.data.model.Recipe
import com.example.mypantry.data.model.RecipeIngredient
import com.example.mypantry.data.model.RecipeIngredientWithDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

// repository class for the app's data
class MyPantryRepository(
    private val ingredientDao: IngredientDao,
    private val pantryDao: PantryDao,
    private val recipeDao: RecipeDao,
    private val plannerMealDao: PlannerMealDao,
    private val logDao: LogDao,
    private val recipeIngredientDao: RecipeIngredientDao
) {
    // --- Pantry Item methods
    fun getAllPantryItems(): Flow<List<PantryItem>> = pantryDao.getAllItems()
    fun getAllPantryItemsWithIngredient(): Flow<List<PantryItemWithIngredient>> = pantryDao.getAllItemsWithIngredient()
    fun getAllIngredientIds(): Flow<List<Int>> = pantryDao.getAllIngredientIds()
    fun getPantryItemWithIngredient(id: Int): Flow<PantryItemWithIngredient> = pantryDao.getItemWithIngredient(id)
    fun getPantryItem(id: Int): Flow<PantryItem> = pantryDao.getItem(id)
    suspend fun insertPantryItem(item: PantryItem) = pantryDao.insert(item)
    suspend fun updatePantryItem(item: PantryItem) = pantryDao.update(item)
    suspend fun deletePantryItem(item: PantryItem) = pantryDao.delete(item)

    // subtract from pantry
    suspend fun subtractFromPantry(ingredientID: Int, quantity: Double) {
        // get the current pantry item
        val currentPantryItem = pantryDao.getAllItems().first().find { it.ingredientID == ingredientID }

        // if the pantry item exists, subtract the quantity
        currentPantryItem?.let { item ->
            val newQuantity = item.currentQuantity - quantity

            if (newQuantity <= 0) {
                // if the quantity is less than or equal to 0, delete the item
                pantryDao.delete(item)

            } else {
                // otherwise, update the quantity
                val updatedItem = item.copy(currentQuantity = newQuantity)
                pantryDao.update(updatedItem)
            }
        }
        // if the pantry item does not exist, do nothing
    }

    // --- Ingredient methods
    fun getAllIngredients(): Flow<List<Ingredient>> = ingredientDao.getAllIngredients()
    fun getIngredientById(id: Int): Flow<Ingredient> = ingredientDao.getIngredientById(id)
    fun getIngredientByName(name: String): Ingredient? = ingredientDao.getIngredientByName(name)
    suspend fun insertIngredient(ingredient: Ingredient) = ingredientDao.insert(ingredient)
    suspend fun updateIngredient(ingredient: Ingredient) = ingredientDao.update(ingredient)
    suspend fun deleteIngredient(ingredient: Ingredient) = ingredientDao.delete(ingredient)

    // --- Recipe methods
    fun getAllRecipes(): Flow<List<Recipe>> = recipeDao.getAllRecipes()
    fun getRecipe(id: Int): Flow<Recipe> = recipeDao.getRecipe(id)
    suspend fun insertRecipe(recipe: Recipe) = recipeDao.insert(recipe)
    suspend fun insertRecipeWithIngredients(recipe: Recipe, ingredients: List<Ingredient>) = recipeDao.insertRecipeWithIngredients(recipe, ingredients)
    suspend fun updateRecipe(recipe: Recipe) = recipeDao.update(recipe)
    suspend fun deleteRecipe(recipe: Recipe) = recipeDao.delete(recipe)

    // --- PlannerMeal methods
    fun getAllMealPlans(): Flow<List<PlannerMeal>> = plannerMealDao.getAllMealPlans()
    fun getMealPlansByDateRange(startDate: Long, endDate: Long): Flow<List<PlannerMeal>> = plannerMealDao.getMealPlansByDateRange(startDate, endDate)
    suspend fun insertMealPlan(meal: PlannerMeal) = plannerMealDao.insert(meal)
    suspend fun updateMealPlan(meal: PlannerMeal) = plannerMealDao.update(meal)
    suspend fun deleteMealPlan(meal: PlannerMeal) = plannerMealDao.delete(meal)

    // --- Log methods
    fun getAllLogs(): Flow<List<Log>> = logDao.getAllLogEntries()
    fun getLog(id: Int): Flow<Log> = logDao.getLogEntry(id)
    suspend fun insertLog(log: Log) = logDao.insert(log)
    suspend fun updateLog(log: Log) = logDao.update(log)
    suspend fun deleteLog(log: Log) = logDao.delete(log)

    // --- RecipeIngredient methods
    fun getAllRecipeIngredients(): Flow<List<RecipeIngredientWithDetails>> = recipeIngredientDao.getAllRecipeIngredientsWithDetails()
    fun getIngredientsForRecipe(recipeID: Int): Flow<List<RecipeIngredientWithDetails>> = recipeIngredientDao.getIngredientsForRecipe(recipeID)
    suspend fun insertRecipeIngredient(recipe: Recipe, ingredients: List<Ingredient>, quantity: Double, unit: String) {
        val recipeID = recipeDao.insert(recipe).toInt() // insert the recipe and get its ID

        for(i in ingredients) {
            // check if the ingredient already exists
            val existingIngredient = ingredientDao.getIngredientByName(i.name)

            val ingredientID = if(existingIngredient == null) {
                // if the ingredient does not exist, insert it and get its ID
                ingredientDao.insert(
                    Ingredient(
                        name = i.name, unit = i.unit
                    )
                ).toInt()
            } else {
                existingIngredient.id
            }

            // insert the recipe ingredient
            recipeIngredientDao.insert(
                RecipeIngredient(
                    recipeID = recipeID,
                    ingredientID = ingredientID,
                    quantity = quantity,
                    unit = unit // unit specific to the recipe
                )
            )
        }
    }
    suspend fun updateRecipeIngredient(recipeIngredient: RecipeIngredient) = recipeIngredientDao.update(recipeIngredient)
    suspend fun deleteRecipeIngredient(recipeIngredient: RecipeIngredient) = recipeIngredientDao.delete(recipeIngredient)
}
