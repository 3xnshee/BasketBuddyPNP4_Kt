package com.example.basketbuddy.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.basketbuddy.data.local.BasketBuddyDatabase
import com.example.basketbuddy.data.model.ShoppingItem
import com.example.basketbuddy.data.model.PantryItem
import com.example.basketbuddy.data.repository.BasketBuddyRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Manages Basket Buddy application state
class BasketBuddyViewModel(
    application: Application
) : AndroidViewModel(application) {

    // Retrieve the local database instance
    private val database =
        BasketBuddyDatabase.getDatabase(application)

    // Initialize the application repository
    private val repository =
        BasketBuddyRepository(database)

    // Observe shopping list data
    val shoppingItems: StateFlow<List<ShoppingItem>> =
        repository.shoppingItems.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Observe pantry inventory data
    val pantryItems: StateFlow<List<PantryItem>> =
        repository.pantryItems.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Store database error messages
    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    // Clear the current error message
    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    // Execute database operations safely
    private fun executeOperation(
        operation: suspend () -> Unit
    ) {

        viewModelScope.launch {

            try {

                // Execute the requested database operation
                operation()

            } catch (exception: CancellationException) {

                // Preserve coroutine cancellation behavior
                throw exception

            } catch (exception: Exception) {

                // Record the error for debugging
                Log.e(
                    "BasketBuddy",
                    "Database operation failed",
                    exception
                )

                // Provide a user-friendly error message
                _errorMessage.value =
                    "Unable to complete the operation. " +
                            "Please try again."
            }
        }
    }

    // SHOPPING LIST OPERATIONS

    // Add a new shopping item
    fun addShoppingItem(name: String) {

        executeOperation {
            repository.addShoppingItem(name)
        }
    }

    // Delete an existing shopping item
    fun deleteShoppingItem(id: Long) {

        executeOperation {
            repository.deleteShoppingItem(id)
        }
    }

    // Update a shopping item's quantity
    fun updateShoppingQuantity(
        id: Long,
        quantity: Int
    ) {

        executeOperation {
            repository.updateShoppingQuantity(
                id,
                quantity
            )
        }
    }

    // Update a shopping item's purchase status
    fun updatePurchasedStatus(
        id: Long,
        purchased: Boolean
    ) {

        executeOperation {
            repository.updatePurchasedStatus(
                id,
                purchased
            )
        }
    }

    // Edit an existing shopping item
    fun editShoppingItem(
        id: Long,
        name: String,
        quantity: Int
    ) {

        executeOperation {
            repository.editShoppingItem(
                id,
                name,
                quantity
            )
        }
    }

    // PANTRY OPERATIONS

    // Add a new pantry item
    fun addPantryItem(name: String) {

        executeOperation {
            repository.addPantryItem(name)
        }
    }

    // Delete an existing pantry item
    fun deletePantryItem(id: Long) {

        executeOperation {
            repository.deletePantryItem(id)
        }
    }

    // Update a pantry item's quantity
    fun updatePantryQuantity(
        id: Long,
        quantity: Int
    ) {

        executeOperation {
            repository.updatePantryQuantity(
                id,
                quantity
            )
        }
    }

    // Edit an existing pantry item
    fun editPantryItem(
        id: Long,
        name: String,
        quantity: Int
    ) {

        executeOperation {
            repository.editPantryItem(
                id,
                name,
                quantity
            )
        }
    }

    // SHOPPING-TO-PANTRY INTEGRATION

    // Transfer purchased shopping items into the pantry
    fun transferPurchasedItems() {

        executeOperation {
            repository.transferPurchasedItems()
        }
    }
}