package com.example.basketbuddy.data.repository

import androidx.room.withTransaction
import com.example.basketbuddy.data.local.BasketBuddyDatabase
import com.example.basketbuddy.data.model.ShoppingItem
import com.example.basketbuddy.data.model.PantryItem
import kotlinx.coroutines.flow.Flow

// Manages shopping and pantry database operations
class BasketBuddyRepository(
    private val database: BasketBuddyDatabase
) {

    // Retrieve database access objects
    private val shoppingDao = database.shoppingItemDao()
    private val pantryDao = database.pantryItemDao()

    // Observe shopping list items
    val shoppingItems: Flow<List<ShoppingItem>> =
        shoppingDao.getAllItems()

    // Observe pantry inventory items
    val pantryItems: Flow<List<PantryItem>> =
        pantryDao.getAllItems()

    // SHOPPING LIST OPERATIONS

    // Add a new shopping item
    suspend fun addShoppingItem(name: String) {

        if (name.isBlank()) return

        shoppingDao.insertItem(
            ShoppingItem(
                name = name.trim()
            )
        )
    }

    // Delete an existing shopping item
    suspend fun deleteShoppingItem(id: Long) {

        shoppingDao.deleteItemById(id)
    }

    // Update shopping item quantity
    suspend fun updateShoppingQuantity(
        id: Long,
        quantity: Int
    ) {

        // Prevent quantities below one
        if (quantity < 1) return

        database.withTransaction {

            val item = shoppingDao.getItemById(id)

            if (item != null) {

                shoppingDao.updateItem(
                    item.copy(
                        quantity = quantity
                    )
                )
            }
        }
    }

    // Update shopping item purchase status
    suspend fun updatePurchasedStatus(
        id: Long,
        purchased: Boolean
    ) {

        database.withTransaction {

            val item = shoppingDao.getItemById(id)

            if (item != null) {

                shoppingDao.updateItem(
                    item.copy(
                        isPurchased = purchased
                    )
                )
            }
        }
    }

    // Edit an existing shopping item
    suspend fun editShoppingItem(
        id: Long,
        name: String,
        quantity: Int
    ) {

        // Validate item information
        if (name.isBlank() || quantity < 1) return

        database.withTransaction {

            val item = shoppingDao.getItemById(id)

            if (item != null) {

                // Preserve item ID and purchase status
                shoppingDao.updateItem(
                    item.copy(
                        name = name.trim(),
                        quantity = quantity
                    )
                )
            }
        }
    }

    // PANTRY OPERATIONS

    // Add a new pantry item
    suspend fun addPantryItem(name: String) {

        if (name.isBlank()) return

        pantryDao.insertItem(
            PantryItem(
                name = name.trim()
            )
        )
    }

    // Permanently delete a pantry item
    suspend fun deletePantryItem(id: Long) {

        pantryDao.deleteItemById(id)
    }

    // Update pantry item quantity
    suspend fun updatePantryQuantity(
        id: Long,
        quantity: Int
    ) {

        // Prevent negative quantities
        if (quantity < 0) return

        database.withTransaction {

            val item = pantryDao.getItemById(id)

            if (item != null) {

                // Retain depleted pantry items
                pantryDao.updateItem(
                    item.copy(
                        quantity = quantity
                    )
                )
            }
        }
    }

    // Edit an existing pantry item
    suspend fun editPantryItem(
        id: Long,
        name: String,
        quantity: Int
    ) {

        // Validate item information
        if (name.isBlank() || quantity < 0) return

        database.withTransaction {

            val item = pantryDao.getItemById(id)

            if (item != null) {

                // Preserve the unique item identifier
                pantryDao.updateItem(
                    item.copy(
                        name = name.trim(),
                        quantity = quantity
                    )
                )
            }
        }
    }

    // SHOPPING-TO-PANTRY INTEGRATION

    // Transfer purchased shopping items into the pantry
    suspend fun transferPurchasedItems() {

        // Perform the transfer as a database transaction
        database.withTransaction {

            // Retrieve all purchased shopping items
            val purchasedItems =
                shoppingDao.getPurchasedItems()

            // Track successfully transferred items
            val transferredItemIds =
                mutableListOf<Long>()

            // Process each purchased shopping item
            purchasedItems.forEach { shoppingItem ->

                // Locate an existing pantry item
                val existingItem =
                    pantryDao.getItemByName(
                        shoppingItem.name
                    )

                if (existingItem != null) {

                    // Calculate the combined quantity
                    val updatedQuantity =
                        existingItem.quantity.toLong() +
                                shoppingItem.quantity.toLong()

                    // Prevent integer overflow
                    if (updatedQuantity <= Int.MAX_VALUE) {

                        // Update existing pantry inventory
                        pantryDao.updateItem(
                            existingItem.copy(
                                quantity =
                                    updatedQuantity.toInt()
                            )
                        )

                        // Mark item as successfully transferred
                        transferredItemIds.add(
                            shoppingItem.id
                        )
                    }

                } else {

                    // Create a new pantry item
                    pantryDao.insertItem(
                        PantryItem(
                            name = shoppingItem.name,
                            quantity = shoppingItem.quantity
                        )
                    )

                    // Mark item as successfully transferred
                    transferredItemIds.add(
                        shoppingItem.id
                    )
                }
            }

            // Remove only successfully transferred items
            if (transferredItemIds.isNotEmpty()) {

                shoppingDao.deleteTransferredItems(
                    transferredItemIds
                )
            }
        }
    }

    // CLOUD BACKUP AND RESTORATION

    // Store a complete inventory snapshot
    data class InventorySnapshot(
        val shoppingItems: List<ShoppingItem>,
        val pantryItems: List<PantryItem>
    )

    // Export shopping and pantry inventory for cloud backup
    suspend fun exportInventory(): InventorySnapshot {

        // Retrieve both inventories within a single transaction
        return database.withTransaction {

            InventorySnapshot(
                shoppingItems =
                    shoppingDao.getAllItemsSnapshot(),

                pantryItems =
                    pantryDao.getAllItemsSnapshot()
            )
        }
    }

    // Validate inventory before restoring cloud data
    private fun validateInventory(
        inventory: InventorySnapshot
    ) {

        // Validate shopping item identifiers, names, and quantities
        require(
            inventory.shoppingItems.all { item ->

                item.id > 0 &&
                        item.name.isNotBlank() &&
                        item.quantity >= 1
            }
        ) {
            "The backup contains invalid shopping items."
        }

        // Validate pantry item identifiers, names, and quantities
        require(
            inventory.pantryItems.all { item ->

                item.id > 0 &&
                        item.name.isNotBlank() &&
                        item.quantity >= 0
            }
        ) {
            "The backup contains invalid pantry items."
        }

        // Prevent duplicate shopping item identifiers
        require(
            inventory.shoppingItems
                .map { it.id }
                .distinct()
                .size == inventory.shoppingItems.size
        ) {
            "The backup contains duplicate shopping item IDs."
        }

        // Prevent duplicate pantry item identifiers
        require(
            inventory.pantryItems
                .map { it.id }
                .distinct()
                .size == inventory.pantryItems.size
        ) {
            "The backup contains duplicate pantry item IDs."
        }
    }

    // Restore inventory retrieved from cloud storage
    suspend fun restoreInventory(
        inventory: InventorySnapshot
    ) {

        // Validate the backup before modifying local inventory
        validateInventory(inventory)

        // Restore both inventories within a single transaction
        database.withTransaction {

            // Remove existing local inventory
            shoppingDao.deleteAllItems()
            pantryDao.deleteAllItems()

            // Restore shopping list items
            if (inventory.shoppingItems.isNotEmpty()) {

                shoppingDao.insertItems(
                    inventory.shoppingItems
                )
            }

            // Restore pantry inventory items
            if (inventory.pantryItems.isNotEmpty()) {

                pantryDao.insertItems(
                    inventory.pantryItems
                )
            }
        }
    }
}