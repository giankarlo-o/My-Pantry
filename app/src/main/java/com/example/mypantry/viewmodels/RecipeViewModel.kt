package com.example.mypantry.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mypantry.ApplicationContainer
import com.example.mypantry.data.MyPantryRepository
import com.example.mypantry.data.model.Ingredient
import com.example.mypantry.data.model.Recipe
import com.example.mypantry.data.model.RecipeIngredient
import com.example.mypantry.data.model.RecipeIngredientWithDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// data class representing the state of the recipe list screen
data class RecipeUiState(
    // list of all recipes in the database to display in the recipe list screen
    val allRecipes: List<Recipe> = emptyList(),
    // details of the selected recipe to display in the recipe details screen
    val selectedRecipeDetails: RecipeDetails = RecipeDetails(),
    val isLoading: Boolean = true
)

// data class representing the details of a recipe to display in the recipe details screen
data class RecipeDetails(
    val recipe: Recipe? = null,
    val baseIngredients: List<RecipeIngredientWithDetails> = emptyList(),
    // list of ingredients to scale up or down
    val scaledIngredients: List<RecipeIngredientWithDetails> = emptyList(),
    val scalingFactor: Double = 1.0
)

// view model for the recipe list screen
class RecipeViewModel(private val myPantryRepository: MyPantryRepository) : ViewModel() {

    // internal state flow representing the details of the selected recipe
    private val _selectedRecipeDetails = MutableStateFlow(RecipeDetails())

    // state flow representing the current state of the recipe list screen
    val uiState: StateFlow<RecipeUiState> = combine(
        myPantryRepository.getAllRecipes(),
        _selectedRecipeDetails // combine with the internal details flow
    ) { recipes, details ->
        RecipeUiState(
            allRecipes = recipes,
            selectedRecipeDetails = details,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = RecipeUiState(isLoading = true)
    )

    // select a recipe by its ID
    fun selectRecipe(recipeId: Int) {
        viewModelScope.launch {
            // get the recipe and ingredients for the selected recipe
            val recipeFlow = myPantryRepository.getRecipe(recipeId)
            val ingredientsFlow = myPantryRepository.getIngredientsForRecipe(recipeId)

            // combine the two flows into a single flow
            combine(
                recipeFlow.filterNotNull(),
                ingredientsFlow.distinctUntilChanged()
            ) { recipe, ingredients ->
                // update the internal details flow with the new recipe and ingredients
                _selectedRecipeDetails.update { currentDetails ->
                    //
                    val factor = currentDetails.scalingFactor.takeIf { currentDetails.recipe?.id == recipeId } ?: 1.0

                    currentDetails.copy(
                        recipe = recipe,
                        baseIngredients = ingredients,
                        scaledIngredients = applyScalingFactor(ingredients, factor),
                        scalingFactor = factor
                    )
                }
            }.collect() // collect the combined flow
        }
    }

    // update the scaling factor
    fun updateScalingFactor(factor: Double) {
        // update the internal details flow with the new scaling factor
        _selectedRecipeDetails.update { currentDetails ->
            currentDetails.baseIngredients.let { baseIngredients ->
                val newScaledIngredients = applyScalingFactor(baseIngredients, factor)

                currentDetails.copy(
                    scaledIngredients = newScaledIngredients,
                    scalingFactor = factor
                )
            }
        }
    }

    // --- Recipe CRUD methods

    // insert a new recipe
    fun insertRecipe(recipe: Recipe, ingredients: List<Ingredient>) {
        viewModelScope.launch {
            myPantryRepository.insertRecipe(recipe)
        }
    }

    // insert a new recipe with ingredients
    fun insertRecipeWithIngredients(recipe: Recipe, ingredients: List<Ingredient>) {
        viewModelScope.launch {
            myPantryRepository.insertRecipeWithIngredients(recipe, ingredients)
        }
    }

    // update a recipe
    fun updateRecipe(recipe: Recipe) {
        viewModelScope.launch {
            myPantryRepository.updateRecipe(recipe)
        }
    }

    // delete a recipe
    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            myPantryRepository.deleteRecipe(recipe)
        }
    }

    // --- RecipeIngredient CRUD methods

    // insert a new recipe ingredient
    fun insertRecipeIngredient(recipe: Recipe, ingredients: List<Ingredient>, quantity: Double, unit: String) {
        viewModelScope.launch {
            myPantryRepository.insertRecipeIngredient(recipe, ingredients, quantity, unit)
        }
    }

    // update a recipe ingredient
    fun updateRecipeIngredient(recipeIngredient: RecipeIngredient) {
        viewModelScope.launch {
            myPantryRepository.updateRecipeIngredient(recipeIngredient)
        }
    }

    // delete a recipe ingredient
    fun deleteRecipeIngredient(recipeIngredient: RecipeIngredient) {
        viewModelScope.launch {
            myPantryRepository.deleteRecipeIngredient(recipeIngredient)
        }
    }

    // apply the scaling factor to the ingredients
    private fun applyScalingFactor(
        baseIngredients: List<RecipeIngredientWithDetails>,
        factor: Double
    ): List<RecipeIngredientWithDetails> {
        // apply the scaling factor to each ingredient
        return baseIngredients.map { ingredient ->
            ingredient.copy(
                // multiply the quantity by the scaling factor
                quantity = ingredient.quantity * factor
            )
        }
    }

    companion object {
        val Factory : ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as ApplicationContainer)
                val myPantryRepository = application.container.myPantryRepository
                RecipeViewModel(myPantryRepository = myPantryRepository)
            }
        }
    }
}