package com.example.mypantry.data.db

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.concurrent.TimeUnit

// sample data for initial seeding
object SampleData {

    // --- Ingredients
    private val ingredientFlour =
        Ingredient(name = "All-Purpose Flour", unit = "g", category = "Baking")
    private val ingredientSugar =
        Ingredient(name = "Granulated Sugar", unit = "g", category = "Baking")
    private val ingredientEggs = Ingredient(name = "Eggs", unit = "unit", category = "Dairy")
    private val ingredientChicken =
        Ingredient(name = "Chicken Breast", unit = "g", category = "Meat")
    private val ingredientBeans =
        Ingredient(name = "Black Beans", unit = "can", category = "Canned Goods")
    private val ingredientTomatoes =
        Ingredient(name = "Diced Tomatoes", unit = "can", category = "Canned Goods")
    private val allIngredients = listOf(ingredientFlour, ingredientSugar, ingredientEggs, ingredientChicken, ingredientBeans, ingredientTomatoes)

    // --- Recipes
    private val recipePancakes = Recipe(
        name = "Fluffy Pancakes",
        baseServings = 4,
        timeMinutes = 10,
        steps = listOf(
            "Combine all dry ingredients.",
            "Mix in wet ingredients until just combined.",
            "Pour 1/4 cup batter onto a hot griddle.",
            "Cook until bubbles stop forming, then flip and cook until golden."
        ),
        notes = "Great for a weekend breakfast! Remember to use a non-stick pan.",
        recipeDescription = "",
        imagePath = "",
    )
    private val recipeChili = Recipe(
        name = "Simple Chicken Chili",
        baseServings = 6,
        timeMinutes = 15,
        steps = listOf(
            "Dice and cook chicken breast in a pot.",
            "Drain and rinse beans, add to pot with diced tomatoes.",
            "Bring to a simmer, season, and cook for 20 minutes."
        ),
        notes = "This recipe freezes well. Perfect for meal prep.",
        recipeDescription = "",
        imagePath = "",
    )
    private val allRecipes = listOf(recipePancakes, recipeChili)

    suspend fun seedDatabase(
        ingredientDao: IngredientDao,
        pantryDao: PantryDao,
        recipeDao: RecipeDao,
        recipeIngredientDao: RecipeIngredientDao,
        logDao: LogDao,
        plannerMealDao: PlannerMealDao
    ) = withContext(Dispatchers.IO) {
        // --- seed Ingredients
        val insertedIngredientIds = allIngredients.map { ingredientDao.insert(it).toInt() }
        val mappedIngredients =
            allIngredients.zip(insertedIngredientIds) { ingredient, id -> ingredient.copy(id = id) }
                .associateBy { it.name }

        // --- seed Recipes
        val recipePancakesId = recipeDao.insert(recipePancakes).toInt()
        val recipeChiliId = recipeDao.insert(recipeChili).toInt()

        // --- seed PantryItems
        val pantryItems = listOf(
            PantryItem(
                ingredientID = mappedIngredients["All-Purpose Flour"]!!.id,
                currentQuantity = 1000.0,
                unit = "g",
                lowStockThreshold = 500.0,
                needsBuying = false
            ),
            PantryItem(
                ingredientID = mappedIngredients["Eggs"]!!.id,
                currentQuantity = 8.0,
                unit = "unit",
                lowStockThreshold = 4.0,
                needsBuying = false
            ),
            PantryItem(
                ingredientID = mappedIngredients["Diced Tomatoes"]!!.id,
                currentQuantity = 0.5,
                unit = "can",
                lowStockThreshold = 1.0,
                needsBuying = true
            )
        )
        pantryItems.forEach { pantryDao.insert(it) }


        // --- seed RecipeIngredients
        val recipeIngredients = listOf(
            // pancakes
            RecipeIngredient(
                recipeID = recipePancakesId,
                ingredientID = mappedIngredients["All-Purpose Flour"]!!.id,
                quantity = 250.0,
                unit = "g"
            ),
            RecipeIngredient(
                recipeID = recipePancakesId,
                ingredientID = mappedIngredients["Granulated Sugar"]!!.id,
                quantity = 30.0,
                unit = "g"
            ),
            RecipeIngredient(
                recipeID = recipePancakesId,
                ingredientID = mappedIngredients["Eggs"]!!.id,
                quantity = 2.0,
                unit = "unit"
            ),

            // chili
            RecipeIngredient(
                recipeID = recipeChiliId,
                ingredientID = mappedIngredients["Chicken Breast"]!!.id,
                quantity = 500.0,
                unit = "g"
            ),
            RecipeIngredient(
                recipeID = recipeChiliId,
                ingredientID = mappedIngredients["Black Beans"]!!.id,
                quantity = 2.0,
                unit = "can"
            ),
            RecipeIngredient(
                recipeID = recipeChiliId,
                ingredientID = mappedIngredients["Diced Tomatoes"]!!.id,
                quantity = 1.0,
                unit = "can"
            )
        )
        recipeIngredients.forEach { recipeIngredientDao.insert(it) }

        // --- seed Logs
        val now = Instant.now().toEpochMilli()
        val logs = listOf(
            Log(
                recipeID = recipePancakesId,
                dateLogged = now - TimeUnit.DAYS.toMillis(1),
                notes = "Perfect weekend breakfast! Might try berries next time.",
                imagePath = "",
                servingsMade = 4 // Log the actual servings made
            ),

            Log(
                recipeID = recipeChiliId,
                dateLogged = now - TimeUnit.DAYS.toMillis(7),
                notes = "Made a huge batch for leftovers. Very satisfying and easy.",
                imagePath = "",
                servingsMade = 8
            )
        )
        logs.forEach { logDao.insert(it) }

        // --- seed PlannerMeals
        val tomorrow = now + TimeUnit.DAYS.toMillis(1)
        val dayAfter = now + TimeUnit.DAYS.toMillis(2)

        val plannedMeals = listOf(
            PlannerMeal(
                recipeID = recipePancakesId,
                date = tomorrow,
                mealType = "Breakfast",
                plannedServings = 4
            ),
            PlannerMeal(
                recipeID = recipeChiliId,
                date = dayAfter,
                mealType = "Dinner",
                plannedServings = 6
            )
        )
        plannedMeals.forEach { plannerMealDao.insert(it) }
    }
}