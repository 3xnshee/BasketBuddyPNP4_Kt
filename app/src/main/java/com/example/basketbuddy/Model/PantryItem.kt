package com.example.basketbuddy.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Ignore

// Represents an individual pantry inventory item
@Entity(tableName = "pantry_items")
data class PantryItem(

    // Automatically generated unique item identifier
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    // Name of the grocery item
    val name: String,

    // Current quantity available
    val quantity: Int = 1

) {

    // Determine whether the item is out of stock
    // This calculated property does not require database storage
    @get:Ignore
    val isOutOfStock: Boolean
        get() = quantity == 0
}