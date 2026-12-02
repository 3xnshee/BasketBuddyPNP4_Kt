package com.example.basketbuddy.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Represents an individual shopping list item
@Entity(tableName = "shopping_items")
data class ShoppingItem(

    // Automatically generated unique item identifier
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    // Name of the grocery item
    val name: String,

    // Number of items needed
    val quantity: Int = 1,

    // Indicates whether the item has been purchased
    val isPurchased: Boolean = false
)