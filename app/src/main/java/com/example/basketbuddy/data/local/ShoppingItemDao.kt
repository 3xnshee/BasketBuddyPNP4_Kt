package com.example.basketbuddy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import com.example.basketbuddy.data.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

// Handles shopping list database operations
@Dao
interface ShoppingItemDao {

    // Retrieve all shopping items
    @Query("SELECT * FROM shopping_items ORDER BY id ASC")
    fun getAllItems(): Flow<List<ShoppingItem>>

    // Retrieve a shopping item by its unique identifier
    @Query("SELECT * FROM shopping_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Long): ShoppingItem?

    // Retrieve all purchased shopping items
    @Query("SELECT * FROM shopping_items WHERE isPurchased = 1")
    suspend fun getPurchasedItems(): List<ShoppingItem>

    // Insert a new shopping item
    @Insert
    suspend fun insertItem(item: ShoppingItem): Long

    // Update an existing shopping item
    @Update
    suspend fun updateItem(item: ShoppingItem)

    // Delete an existing shopping item
    @Delete
    suspend fun deleteItem(item: ShoppingItem)

    // Delete a shopping item using its identifier
    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun deleteItemById(id: Long)

    // Delete successfully transferred shopping items
    @Query("DELETE FROM shopping_items WHERE id IN (:ids)")
    suspend fun deleteTransferredItems(ids: List<Long>)

    // Retrieve a snapshot of all shopping items for cloud backup
    @Query("SELECT * FROM shopping_items ORDER BY id ASC")
    suspend fun getAllItemsSnapshot(): List<ShoppingItem>

    // Insert multiple shopping items during cloud restoration
    @Insert
    suspend fun insertItems(items: List<ShoppingItem>)

    // Delete all shopping items during cloud restoration
    @Query("DELETE FROM shopping_items")
    suspend fun deleteAllItems()
}