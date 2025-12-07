package com.example.mypantry.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mypantry.ApplicationContainer
import com.example.mypantry.data.MyPantryRepository
import com.example.mypantry.data.model.PantryItemWithIngredient
import com.example.mypantry.data.model.PlannerMeal
import com.example.mypantry.data.model.ShoppingListItem
import com.example.mypantry.data.model.RecipeIngredientWithDetails
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

// data class representing the state of the planner screen
data class PlannerUiState(
    // list of all recipes in the database to display in the planner screen
    val weeklyPlan: List<PlannerMeal> = emptyList(),
    // list of all ingredients in the database to display in the planner screen
    val shoppingList: List<ShoppingListItem> = emptyList(),
    val currentWeekStart: LocalDate = LocalDate.now(),
    val isLoading: Boolean = true
)

// view model for the planner screen
class PlannerViewModel(private val repository: MyPantryRepository) : ViewModel() {
    // get the current week's start date
    private val currentWeekStart: LocalDate = getStartOfWeek(LocalDate.now())
    // get the current week's end date
    private val currentWeekEnd: LocalDate = currentWeekStart.plusDays(6)

    // state flow representing the current state of the planner screen
    val uiState: StateFlow<PlannerUiState> = combine(
        repository.getMealPlansByDateRange(
            currentWeekStart.toEpochDay(),
            currentWeekEnd.toEpochDay()
        ), // current week's plan
        repository.getAllPantryItemsWithIngredient(), // current stock
        repository.getAllRecipeIngredients() // required ingredients
    ) { weeklyPlan, pantryItems, allRecipeIngredients ->
        // generate the shopping list
        val shoppingList = generateShoppingList(weeklyPlan, pantryItems, allRecipeIngredients)

        PlannerUiState(
            weeklyPlan = weeklyPlan,
            shoppingList = shoppingList,
            currentWeekStart = currentWeekStart,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PlannerUiState(isLoading = true)
    )

    // --- CRUD methods

    // insert a new meal plan into the database
    fun insertMealToPlan(
        recipeID: Int,
        date: LocalDate,
        mealType: String,
        plannedServings: Int
    ) {
        viewModelScope.launch {
            val newMeal = PlannerMeal(
                recipeID = recipeID,
                date = date.toEpochDay(),
                mealType = mealType,
                plannedServings = plannedServings
            )
            repository.insertMealPlan(newMeal)
        }
    }

    // update an existing meal plan in the database
    fun updatePlannedMeal(meal: PlannerMeal) {
        viewModelScope.launch {
            repository.updateMealPlan(meal)
        }
    }

    // delete a meal plan from the database
    fun deletePlannedMeal(meal: PlannerMeal) {
        viewModelScope.launch {
            repository.deleteMealPlan(meal)
        }
    }

    // --- business logic methods

    // generate the shopping list based on the current week's plan and pantry items
    private fun generateShoppingList(
        weeklyPlan: List<PlannerMeal>,
        pantryItems: List<PantryItemWithIngredient>,
        allRecipeIngredients: List<RecipeIngredientWithDetails>
    ): List<ShoppingListItem> {
        val requiredIngredients = mutableMapOf<Int, Double>()

        // group the recipe ingredients by recipe ID
        val recipeIngredientLookup = allRecipeIngredients.groupBy { it.recipeID }

        // calculate the required ingredients for the current week
        for (planEntry in weeklyPlan) {
            // get the ingredients for the current recipe
            val recipeIngredients = recipeIngredientLookup[planEntry.recipeID] ?: emptyList()

            for (recipeIngredient in recipeIngredients) {
                // calculate the scaled quantity for the current recipe
                val scaledQuantity = recipeIngredient.quantity * planEntry.plannedServings

                // add the ingredient to the required ingredients map
                requiredIngredients.merge(recipeIngredient.ingredientID, scaledQuantity, Double::plus)
            }
        }

        val shoppingList = mutableListOf<ShoppingListItem>()

        //
        val pantryLookup = pantryItems.associate { it.ingredientID to it }

        // calculate the needed ingredients for the current week
        for ((ingredientID, requiredQuantity) in requiredIngredients) {
            val pantryItem = pantryLookup[ingredientID]

            val currentStock = pantryItem?.currentQuantity ?: 0.0
            val unit = pantryItem?.unit ?: allRecipeIngredients.firstOrNull { it.ingredientID == ingredientID }?.unit ?: "units"

            val needed = requiredQuantity - currentStock

            if (needed > 0) {
                // add the ingredient to the shopping list
                val ingredientName = allRecipeIngredients.firstOrNull { it.ingredientID == ingredientID }?.ingredientName ?: "Unknown Ingredient"

                shoppingList.add(
                    ShoppingListItem(
                        ingredientName = ingredientName,
                        quantityNeeded = needed,
                        unit = unit
                    )
                )
            }
        }
        return shoppingList.toList()
    }

    // --- helper methods

    // get the start date of the current week
    private fun getStartOfWeek(date: LocalDate): LocalDate {
        // move back to the Monday of the week
        var current = date
        while (current.dayOfWeek != DayOfWeek.MONDAY) {
            current = current.minusDays(1)
        }
        return current
    }

    // --- factory

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as ApplicationContainer)
                val myPantryRepository = application.container.myPantryRepository
                PlannerViewModel(repository = myPantryRepository)
            }
        }
    }
}