package com.example.basketbuddy.data.remote

import com.example.basketbuddy.data.model.ShoppingItem
import com.example.basketbuddy.data.model.PantryItem
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source

// Manages Basket Buddy cloud storage operations
class CloudStorageRepository {

    // Initialize Firebase Authentication
    private val authentication = FirebaseAuth.getInstance()

    // Initialize Cloud Firestore
    private val firestore = FirebaseFirestore.getInstance()

    // Retrieve the authenticated user's unique ID
    fun getCurrentUserId(): String? {

        return authentication.currentUser?.uid
    }

    // Determine whether cloud storage is available
    fun isCloudStorageAvailable(): Boolean {

        return getCurrentUserId() != null
    }

    // Retrieve the authenticated user's shopping collection
    fun getShoppingCollection(): CollectionReference? {

        val userId = getCurrentUserId() ?: return null

        return firestore.collection("users")
            .document(userId)
            .collection("shopping_items")
    }

    // Retrieve the authenticated user's pantry collection
    fun getPantryCollection(): CollectionReference? {

        val userId = getCurrentUserId() ?: return null

        return firestore.collection("users")
            .document(userId)
            .collection("pantry_items")
    }

    // Verify that the requested account is authenticated
    private fun verifyAccount(userId: String) {

        check(
            userId.isNotBlank() &&
                    getCurrentUserId() == userId
        ) {
            "The authenticated account has changed."
        }
    }

    // Convert shopping items into Firestore-compatible data
    private fun prepareShoppingItems(
        shoppingItems: List<ShoppingItem>
    ): List<Map<String, Any>> {

        return shoppingItems.map { item ->

            mapOf(
                "id" to item.id,
                "name" to item.name,
                "quantity" to item.quantity,
                "isPurchased" to item.isPurchased
            )
        }
    }

    // Convert pantry items into Firestore-compatible data
    private fun preparePantryItems(
        pantryItems: List<PantryItem>
    ): List<Map<String, Any>> {

        return pantryItems.map { item ->

            mapOf(
                "id" to item.id,
                "name" to item.name,
                "quantity" to item.quantity
            )
        }
    }

    // Upload the authenticated user's inventory backup
    fun uploadInventory(
        userId: String,
        shoppingItems: List<ShoppingItem>,
        pantryItems: List<PantryItem>,
        expectedRevision: Long
    ): Task<Long> {

        verifyAccount(userId)

        val userDocument = firestore.collection("users")
            .document(userId)

        val shoppingData =
            prepareShoppingItems(shoppingItems)

        val pantryData =
            preparePantryItems(pantryItems)

        // Save both inventories in a single transaction
        return firestore.runTransaction { transaction ->

            verifyAccount(userId)

            val snapshot = transaction.get(userDocument)

            val currentRevision =
                snapshot.getLong("inventoryRevision") ?: 0L

            // Prevent overwriting a newer cloud backup
            check(currentRevision == expectedRevision) {

                "The cloud inventory has changed. " +
                        "Retrieve the latest backup before uploading."
            }

            val nextRevision = currentRevision + 1L

            val backupData = mapOf(
                "shoppingItems" to shoppingData,
                "pantryItems" to pantryData,
                "inventoryRevision" to nextRevision,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            transaction.set(
                userDocument,
                backupData,
                SetOptions.merge()
            )

            nextRevision
        }
    }

    // Download the authenticated user's inventory backup
    fun downloadInventory(
        userId: String
    ): Task<DocumentSnapshot> {

        verifyAccount(userId)

        return firestore.collection("users")
            .document(userId)
            .get(Source.SERVER)
    }
}