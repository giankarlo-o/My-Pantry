package com.example.mypantry.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mypantry.ApplicationContainer
import com.example.mypantry.data.MyPantryRepository
import com.example.mypantry.data.model.Log
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

// data class representing the state of the log screen
data class LogUiState(
    val mealHistory: List<Log> = emptyList(),
    val isLoading: Boolean = true
)

// view model for the log screen
class LogViewModel(private val repository: MyPantryRepository) : ViewModel() {
    // state flow representing the current state of the log screen
    val uiState: StateFlow<LogUiState> = repository.getAllLogs().map { logs ->
        LogUiState(
            mealHistory = logs,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = LogUiState(isLoading = true)
    )

    // logs a completed meal and updates the pantry with the ingredients used
    fun logMeal(log: Log, ingredientsToSubtract: List<Pair<Int, Double>>) {
        viewModelScope.launch {
            // log the meal
            repository.insertLog(log)

            // subtract the ingredients from the pantry
            ingredientsToSubtract.forEach { (ingredientID, quantity) ->
                repository.subtractFromPantry(ingredientID, quantity)
            }
        }
    }

    // update a meal log
    fun updateMealLog(log: Log) {
        viewModelScope.launch {
            repository.updateLog(log)
        }
    }

    // delete a meal log
    fun deleteMealLog(log: Log) {
        viewModelScope.launch {
            repository.deleteLog(log)
        }
    }

    // --- factory

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as ApplicationContainer)
                val myPantryRepository = application.container.myPantryRepository
                LogViewModel(repository = myPantryRepository)
            }
        }
    }
}