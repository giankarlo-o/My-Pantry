package com.example.mypantry.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mypantry.ApplicationContainer
import com.example.mypantry.data.MyPantryRepository
import com.example.mypantry.data.model.Ingredient
import com.example.mypantry.data.model.PantryItem
import com.example.mypantry.data.model.PantryItemWithIngredient
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// data class representing the state of the pantry screen
data class PantryUiState(
    // list of all pantry items in the database to display in the pantry screen
    val allPantryItems: List<PantryItemWithIngredient> = emptyList(),
    // list of all ingredients in the database to display in the pantry screen
    val allIngredients: List<Ingredient> = emptyList(),
    val isLoading: Boolean = true,
    // count of low stock items in the pantry
    val lowStockAlerts: Int = 0
)

// view model for the pantry screen
class PantryViewModel(private val repository: MyPantryRepository) : ViewModel() {

    // state flow representing the current state of the pantry screen
    val uiState: StateFlow<PantryUiState> = combine(
        repository.getAllPantryItemsWithIngredient(),
        repository.getAllIngredients()
    ) { items, ingredients ->
        // calculate the count of low stock items
        val lowStockCount = items.count { item ->
            item.currentQuantity <= item.lowStockThreshold
        }

        PantryUiState(
            allPantryItems = items,
            allIngredients = ingredients,
            lowStockAlerts = lowStockCount,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PantryUiState(isLoading = true)
    )

    // --- PantryItem CRUD methods

    // insert a new pantry item into the database
    fun insertPantryItem(
        ingredientID: Int,
        currentQuantity: Double,
        unit: String,
        lowStockThreshold: Double,
        needsBuying: Boolean
    ) {
        viewModelScope.launch {
            val newItem = PantryItem(
                ingredientID = ingredientID,
                currentQuantity = currentQuantity,
                unit = unit,
                lowStockThreshold = lowStockThreshold,
                needsBuying = needsBuying
            )
            repository.insertPantryItem(newItem)
        }
    }

    // update an existing pantry item in the database
    fun updatePantryItem(
        id: Int,
        ingredientID: Int,
        currentQuantity: Double,
        unit: String,
        lowStockThreshold: Double,
        needsBuying: Boolean
    ) {
        viewModelScope.launch {
            val updatedItem = PantryItem(
                id = id,
                ingredientID = ingredientID,
                currentQuantity = currentQuantity,
                unit = unit,
                lowStockThreshold = lowStockThreshold,
                needsBuying = needsBuying
            )
            repository.updatePantryItem(updatedItem)
        }
    }

    // delete a pantry item from the database
    fun deletePantryItem(item: PantryItem) {
        viewModelScope.launch {
            repository.deletePantryItem(item)
        }
    }

    // --- Ingredient CRUD methods

    // insert a new ingredient into the database
    fun insertIngredient(ingredient: Ingredient) {
        viewModelScope.launch {
            repository.insertIngredient(ingredient)
        }
    }

    // update an existing ingredient in the database
    fun updateIngredient(ingredient: Ingredient) {
        viewModelScope.launch {
            repository.updateIngredient(ingredient)
        }
    }

    // delete an ingredient from the database
    fun deleteIngredient(ingredient: Ingredient) {
        viewModelScope.launch {
            repository.deleteIngredient(ingredient)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as ApplicationContainer)
                val myPantryRepository = application.container.myPantryRepository
                PantryViewModel(repository = myPantryRepository)
            }
        }
    }
}