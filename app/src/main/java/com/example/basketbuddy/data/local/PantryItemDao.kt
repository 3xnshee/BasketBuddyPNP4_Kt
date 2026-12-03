package com.example.basketbuddy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import com.example.basketbuddy.data.model.PantryItem
import kotlinx.coroutines.flow.Flow

// Handles pantry inventory database operations
@Dao
interface PantryItemDao {

    // Retrieve all pantry items
    @Query("SELECT * FROM pantry_items ORDER BY id ASC")
    fun getAllItems(): Flow<List<PantryItem>>

    // Retrieve a pantry item by its unique identifier
    @Query("SELECT * FROM pantry_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Long): PantryItem?

    // Retrieve a pantry item by name regardless of capitalization
    @Query("""
        SELECT * FROM pantry_items
        WHERE name = :name COLLATE NOCASE
        ORDER BY id ASC
        LIMIT 1
    """)
    suspend fun getItemByName(name: String): PantryItem?

    // Retrieve all pantry items currently in stock
    @Query("SELECT * FROM pantry_items WHERE quantity > 0")
    fun getInStockItems(): Flow<List<PantryItem>>

    // Retrieve depleted pantry items
    @Query("SELECT * FROM pantry_items WHERE quantity = 0")
    fun getOutOfStockItems(): Flow<List<PantryItem>>

    // Insert a new pantry item
    @Insert
    suspend fun insertItem(item: PantryItem): Long

    // Update an existing pantry item
    @Update
    suspend fun updateItem(item: PantryItem)

    // Permanently delete a pantry item
    @Delete
    suspend fun deleteItem(item: PantryItem)

    // Delete a pantry item using its identifier
    @Query("DELETE FROM pantry_items WHERE id = :id")
    suspend fun deleteItemById(id: Long)

    // Retrieve a snapshot of all pantry items for cloud backup
    @Query("SELECT * FROM pantry_items ORDER BY id ASC")
    suspend fun getAllItemsSnapshot(): List<PantryItem>

    // Insert multiple pantry items during cloud restoration
    @Insert
    suspend fun insertItems(items: List<PantryItem>)

    // Delete all pantry items during cloud restoration
    @Query("DELETE FROM pantry_items")
    suspend fun deleteAllItems()
}