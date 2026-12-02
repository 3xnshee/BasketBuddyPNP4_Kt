package com.example.basketbuddy.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.basketbuddy.data.model.ShoppingItem
import com.example.basketbuddy.data.model.PantryItem

// Main local database for Basket Buddy
@Database(
    entities = [
        ShoppingItem::class,
        PantryItem::class
    ],
    version = 1,
    exportSchema = true
)
abstract class BasketBuddyDatabase : RoomDatabase() {

    // Provide access to shopping list database operations
    abstract fun shoppingItemDao(): ShoppingItemDao

    // Provide access to pantry database operations
    abstract fun pantryItemDao(): PantryItemDao

    companion object {

        // Name of the local SQLite database file
        private const val DATABASE_NAME = "basket_buddy.db"

        // Store a single database instance
        @Volatile
        private var INSTANCE: BasketBuddyDatabase? = null

        // Retrieve or create the database instance
        fun getDatabase(context: Context): BasketBuddyDatabase {

            return INSTANCE ?: synchronized(this) {

                // Check whether another thread created the database
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BasketBuddyDatabase::class.java,
                    DATABASE_NAME
                ).build().also { database ->

                    // Store the database instance
                    INSTANCE = database
                }
            }
        }
    }
}