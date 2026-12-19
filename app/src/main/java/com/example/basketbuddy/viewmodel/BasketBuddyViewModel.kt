package com.example.basketbuddy.viewmodel

import android.app.Application
import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.basketbuddy.data.local.BasketBuddyDatabase
import com.example.basketbuddy.data.local.BackupReminderPreferences
import com.example.basketbuddy.data.model.ShoppingItem
import com.example.basketbuddy.data.model.PantryItem
import com.example.basketbuddy.data.Repository.BasketBuddyRepository
import com.example.basketbuddy.data.remote.CloudStorageRepository
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Manages Basket Buddy application state
class BasketBuddyViewModel(
    application: Application
) : AndroidViewModel(application) {

    // Store the currently active user ID
    private var currentUserId: String? = null

    // Retrieve the local database instance
    private var database =
        BasketBuddyDatabase.getDatabase(application)

    // Initialize the application repository
    private var repository =
        BasketBuddyRepository(database)

    // Initialize the cloud storage repository
    private val cloudRepository =
        CloudStorageRepository()

    // Store account-specific cloud backup revisions
    private val cloudPreferences =
        application.getSharedPreferences(
            "basket_buddy_cloud_preferences",
            Context.MODE_PRIVATE
        )

    // Initialize account-specific backup reminder preferences
    private val backupReminderPreferences =
        BackupReminderPreferences(application)

    // Prevent simultaneous inventory and cloud operations
    private val inventoryMutex = Mutex()

    // Manage account-specific inventory observation
    private var shoppingItemsJob: Job? = null
    private var pantryItemsJob: Job? = null

    // Manage backup reminder observation
    private var backupReminderJob: Job? = null

    // Track whether the application is currently active
    private var isReminderTrackingActive = false

    // Track the previous application usage timestamp
    private var lastBackupReminderTick = 0L

    // Observe shopping list data
    private val _shoppingItems =
        MutableStateFlow<List<ShoppingItem>>(emptyList())

    val shoppingItems: StateFlow<List<ShoppingItem>> =
        _shoppingItems.asStateFlow()

    // Observe pantry inventory data
    private val _pantryItems =
        MutableStateFlow<List<PantryItem>>(emptyList())

    val pantryItems: StateFlow<List<PantryItem>> =
        _pantryItems.asStateFlow()

    // Store database error messages
    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    // Store whether the account inventory is loading
    private val _isAccountLoading =
        MutableStateFlow(true)

    val isAccountLoading: StateFlow<Boolean> =
        _isAccountLoading.asStateFlow()

    // Store whether a cloud operation is active
    private val _isCloudLoading =
        MutableStateFlow(false)

    val isCloudLoading: StateFlow<Boolean> =
        _isCloudLoading.asStateFlow()

    // Store cloud operation error messages
    private val _cloudErrorMessage =
        MutableStateFlow<String?>(null)

    val cloudErrorMessage: StateFlow<String?> =
        _cloudErrorMessage.asStateFlow()

    // Store cloud operation success messages
    private val _cloudSuccessMessage =
        MutableStateFlow<String?>(null)

    val cloudSuccessMessage: StateFlow<String?> =
        _cloudSuccessMessage.asStateFlow()

    // Store whether a backup reminder should be displayed
    private val _showBackupReminder =
        MutableStateFlow(false)

    val showBackupReminder: StateFlow<Boolean> =
        _showBackupReminder.asStateFlow()

    // Store the number of inventory changes awaiting backup
    private val _unbackedChanges =
        MutableStateFlow(0L)

    val unbackedChanges: StateFlow<Long> =
        _unbackedChanges.asStateFlow()

    // Track the initial loading state of each inventory
    private var shoppingLoaded = false
    private var pantryLoaded = false

    // Initialize local inventory observation
    init {

        observeInventory()
    }

    // Update the account loading state
    private fun updateAccountLoadingState() {

        _isAccountLoading.value =
            !shoppingLoaded || !pantryLoaded

        refreshBackupReminder()
    }

    // Observe inventory from the active repository
    private fun observeInventory() {

        shoppingItemsJob?.cancel()
        pantryItemsJob?.cancel()

        val activeRepository = repository

        shoppingLoaded = false
        pantryLoaded = false

        _isAccountLoading.value = true

        shoppingItemsJob = viewModelScope.launch {

            activeRepository.shoppingItems.collect { items ->

                if (repository === activeRepository) {

                    _shoppingItems.value = items

                    shoppingLoaded = true

                    updateAccountLoadingState()
                }
            }
        }

        pantryItemsJob = viewModelScope.launch {

            activeRepository.pantryItems.collect { items ->

                if (repository === activeRepository) {

                    _pantryItems.value = items

                    pantryLoaded = true

                    updateAccountLoadingState()
                }
            }
        }
    }

    // Switch between guest and account-specific databases
    fun switchAccount(userId: String?) {

        val selectedUserId =
            userId?.takeIf { it.isNotBlank() }

        if (currentUserId == selectedUserId) return

        // Stop observing the previous account's inventory
        shoppingItemsJob?.cancel()
        pantryItemsJob?.cancel()

        // Prevent inventory operations during account switching
        _isAccountLoading.value = true

        // Clear inventory displayed from the previous account
        _shoppingItems.value = emptyList()
        _pantryItems.value = emptyList()

        // Clear backup reminder information from the previous account
        _showBackupReminder.value = false
        _unbackedChanges.value = 0L

        lastBackupReminderTick =
            SystemClock.elapsedRealtime()

        clearErrorMessage()
        clearCloudMessages()

        // Retrieve the selected account's database
        database = BasketBuddyDatabase.getDatabase(
            getApplication<Application>(),
            selectedUserId
        )

        // Initialize the selected account's repository
        repository = BasketBuddyRepository(database)

        // Store the selected account
        currentUserId = selectedUserId

        // Observe the selected account's inventory
        observeInventory()

        // Refresh the selected account's backup reminder
        refreshBackupReminder()
    }

    // Clear the current error message
    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    // Execute database operations safely
    private fun executeOperation(
        operation: suspend (BasketBuddyRepository) -> Unit
    ) {

        // Prevent inventory changes while switching accounts
        if (_isAccountLoading.value) return

        // Prevent inventory changes during cloud operations
        if (_isCloudLoading.value) return

        // Capture the repository associated with the requested operation
        val activeRepository = repository

        val activeUserId = currentUserId

        viewModelScope.launch {

            try {

                inventoryMutex.withLock {

                    // Prevent queued operations from using a different account
                    if (
                        repository !== activeRepository ||
                        currentUserId != activeUserId ||
                        cloudRepository.getCurrentUserId() != activeUserId
                    ) {
                        return@withLock
                    }

                    // Capture inventory before performing an account operation
                    val previousInventory =
                        if (activeUserId != null) {
                            activeRepository.exportInventory()
                        } else {
                            null
                        }

                    // Execute the requested database operation
                    operation(activeRepository)

                    // Record successful changes for authenticated accounts
                    if (
                        activeUserId != null &&
                        previousInventory != null
                    ) {

                        val updatedInventory =
                            activeRepository.exportInventory()

                        val inventoryChanged =
                            previousInventory.shoppingItems !=
                                    updatedInventory.shoppingItems ||
                                    previousInventory.pantryItems !=
                                    updatedInventory.pantryItems

                        if (inventoryChanged) {

                            // Reset usage timing when the first change is recorded
                            if (
                                currentUserId == activeUserId &&
                                !backupReminderPreferences
                                    .hasUnbackedChanges(activeUserId)
                            ) {

                                lastBackupReminderTick =
                                    SystemClock.elapsedRealtime()
                            }

                            backupReminderPreferences.recordChange(
                                activeUserId
                            )

                            refreshBackupReminder()
                        }
                    }
                }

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
                if (repository === activeRepository) {

                    _errorMessage.value =
                        "Unable to complete the operation. " +
                                "Please try again."
                }
            }
        }
    }

    // BACKUP REMINDER OPERATIONS

    // Refresh the current account's backup reminder state
    private fun refreshBackupReminder() {

        val userId = currentUserId

        // Prevent reminders for guest users
        if (
            userId == null ||
            cloudRepository.getCurrentUserId() != userId
        ) {

            _showBackupReminder.value = false
            _unbackedChanges.value = 0L

            return
        }

        // Retrieve the number of changes awaiting backup
        _unbackedChanges.value =
            backupReminderPreferences.getUnbackedChanges(
                userId
            )

        // Determine whether the reminder should be displayed
        _showBackupReminder.value =
            isReminderTrackingActive &&
                    !_isAccountLoading.value &&
                    !_isCloudLoading.value &&
                    backupReminderPreferences.shouldShowReminder(
                        userId
                    )
    }

    // Record elapsed application usage time
    private fun recordBackupReminderTime() {

        val currentTime =
            SystemClock.elapsedRealtime()

        val elapsedTime =
            currentTime - lastBackupReminderTick

        lastBackupReminderTick = currentTime

        val userId = currentUserId ?: return

        // Prevent usage tracking for inactive accounts
        if (
            !isReminderTrackingActive ||
            _isAccountLoading.value ||
            _isCloudLoading.value ||
            cloudRepository.getCurrentUserId() != userId
        ) {

            return
        }

        // Record usage time while inventory changes remain unbacked
        backupReminderPreferences.recordActiveTime(
            userId,
            elapsedTime
        )
    }

    // Start or stop backup reminder tracking
    fun setBackupReminderTracking(active: Boolean) {

        if (isReminderTrackingActive == active) return

        if (active) {

            // Begin tracking active application usage
            isReminderTrackingActive = true

            lastBackupReminderTick =
                SystemClock.elapsedRealtime()

            backupReminderJob?.cancel()

            backupReminderJob = viewModelScope.launch {

                while (true) {

                    delay(1000L)

                    recordBackupReminderTime()

                    refreshBackupReminder()
                }
            }

        } else {

            // Record remaining usage time before suspending tracking
            recordBackupReminderTime()

            isReminderTrackingActive = false

            backupReminderJob?.cancel()
            backupReminderJob = null
        }

        refreshBackupReminder()
    }

    // Postpone the current account's backup reminder
    fun postponeBackupReminder() {

        val userId = currentUserId ?: return

        if (cloudRepository.getCurrentUserId() != userId) return

        backupReminderPreferences.postponeReminder(userId)

        refreshBackupReminder()
    }

    // Back up inventory using the reminder dialog
    fun backupFromReminder() {

        if (!_showBackupReminder.value) return

        // Prevent immediate reminders if the backup fails
        postponeBackupReminder()

        backupInventory()
    }

    // SHOPPING LIST OPERATIONS

    // Add a new shopping item
    fun addShoppingItem(name: String) {

        executeOperation { repository ->
            repository.addShoppingItem(name)
        }
    }

    // Delete an existing shopping item
    fun deleteShoppingItem(id: Long) {

        executeOperation { repository ->
            repository.deleteShoppingItem(id)
        }
    }

    // Update a shopping item's quantity
    fun updateShoppingQuantity(
        id: Long,
        quantity: Int
    ) {

        executeOperation { repository ->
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

        executeOperation { repository ->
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

        executeOperation { repository ->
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

        executeOperation { repository ->
            repository.addPantryItem(name)
        }
    }

    // Delete an existing pantry item
    fun deletePantryItem(id: Long) {

        executeOperation { repository ->
            repository.deletePantryItem(id)
        }
    }

    // Update a pantry item's quantity
    fun updatePantryQuantity(
        id: Long,
        quantity: Int
    ) {

        executeOperation { repository ->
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

        executeOperation { repository ->
            repository.editPantryItem(
                id,
                name,
                quantity
            )
        }
    }

    // Add an out-of-stock pantry item to the shopping list
    fun restockPantryItem(id: Long) {

        executeOperation { repository ->

            // Retrieve the current local inventory
            val inventory = repository.exportInventory()

            // Find the selected pantry item
            val pantryItem = inventory.pantryItems.find {
                it.id == id
            } ?: return@executeOperation

            // Only allow depleted pantry items to be restocked
            if (pantryItem.quantity != 0) {

                return@executeOperation
            }

            // Retrieve the pantry item name
            val itemName = pantryItem.name.trim()

            // Prevent blank items from being added
            if (itemName.isBlank()) {

                return@executeOperation
            }

            // Check whether the item already exists on the shopping list
            val alreadyExists = inventory.shoppingItems.any {

                it.name.trim().equals(
                    itemName,
                    ignoreCase = true
                )
            }

            // Prevent duplicate shopping list entries
            if (alreadyExists) {

                return@executeOperation
            }

            // Verify that the selected account has not changed
            if (
                this.repository !== repository ||
                cloudRepository.getCurrentUserId() != currentUserId
            ) {

                return@executeOperation
            }

            // Add the depleted item to the shopping list
            repository.addShoppingItem(itemName)
        }
    }

    // SHOPPING-TO-PANTRY INTEGRATION

    // Transfer purchased shopping items into the pantry
    fun transferPurchasedItems() {

        executeOperation { repository ->
            repository.transferPurchasedItems()
        }
    }

    // CLOUD BACKUP AND RESTORATION

    // Clear cloud operation messages
    fun clearCloudMessages() {

        _cloudErrorMessage.value = null
        _cloudSuccessMessage.value = null
    }

    // Retrieve the last known cloud revision for an account
    private fun getCloudRevision(userId: String): Long {

        return cloudPreferences.getLong(
            "inventory_revision_$userId",
            0L
        )
    }

    // Save the last known cloud revision for an account
    private fun saveCloudRevision(
        userId: String,
        revision: Long
    ) {

        cloudPreferences.edit()
            .putLong(
                "inventory_revision_$userId",
                revision
            )
            .apply()
    }

    // Verify that the selected account has not changed
    private fun verifyActiveAccount(
        userId: String,
        activeRepository: BasketBuddyRepository
    ) {

        check(
            currentUserId == userId &&
                    repository === activeRepository &&
                    cloudRepository.getCurrentUserId() == userId
        ) {
            "The active account has changed."
        }
    }

    // Wait for a Firebase operation without blocking the interface
    private suspend fun <T> awaitFirebaseTask(
        task: Task<T>
    ): T = suspendCancellableCoroutine { continuation ->

        task.addOnCompleteListener { result ->

            if (!continuation.isActive) {
                return@addOnCompleteListener
            }

            when {

                result.isCanceled -> {

                    continuation.cancel()
                }

                result.isSuccessful -> {

                    continuation.resume(result.result)
                }

                else -> {

                    continuation.resumeWithException(
                        result.exception
                            ?: IllegalStateException(
                                "Firebase operation failed."
                            )
                    )
                }
            }
        }
    }

    // Convert Firestore shopping data into local shopping items
    private fun convertShoppingItems(
        snapshot: DocumentSnapshot
    ): List<ShoppingItem> {

        val items = snapshot.get("shoppingItems") as? List<*>
            ?: throw IllegalArgumentException(
                "Invalid shopping list backup."
            )

        return items.map { entry ->

            val item = entry as? Map<*, *>
                ?: throw IllegalArgumentException(
                    "Invalid shopping item."
                )

            val id = item["id"] as? Long
                ?: throw IllegalArgumentException(
                    "Invalid shopping item ID."
                )

            val name = item["name"] as? String
                ?: throw IllegalArgumentException(
                    "Invalid shopping item name."
                )

            val quantity = item["quantity"] as? Long
                ?: throw IllegalArgumentException(
                    "Invalid shopping item quantity."
                )

            val isPurchased = item["isPurchased"] as? Boolean
                ?: throw IllegalArgumentException(
                    "Invalid shopping item purchase status."
                )

            require(
                id > 0 &&
                        name.isNotBlank() &&
                        quantity in 1L..Int.MAX_VALUE.toLong()
            ) {
                "The backup contains invalid shopping items."
            }

            ShoppingItem(
                id = id,
                name = name,
                quantity = quantity.toInt(),
                isPurchased = isPurchased
            )
        }
    }

    // Convert Firestore pantry data into local pantry items
    private fun convertPantryItems(
        snapshot: DocumentSnapshot
    ): List<PantryItem> {

        val items = snapshot.get("pantryItems") as? List<*>
            ?: throw IllegalArgumentException(
                "Invalid pantry inventory backup."
            )

        return items.map { entry ->

            val item = entry as? Map<*, *>
                ?: throw IllegalArgumentException(
                    "Invalid pantry item."
                )

            val id = item["id"] as? Long
                ?: throw IllegalArgumentException(
                    "Invalid pantry item ID."
                )

            val name = item["name"] as? String
                ?: throw IllegalArgumentException(
                    "Invalid pantry item name."
                )

            val quantity = item["quantity"] as? Long
                ?: throw IllegalArgumentException(
                    "Invalid pantry item quantity."
                )

            require(
                id > 0 &&
                        name.isNotBlank() &&
                        quantity in 0L..Int.MAX_VALUE.toLong()
            ) {
                "The backup contains invalid pantry items."
            }

            PantryItem(
                id = id,
                name = name,
                quantity = quantity.toInt()
            )
        }
    }

    // Execute cloud storage operations safely
    private fun executeCloudOperation(
        operation: suspend (
            String,
            BasketBuddyRepository
        ) -> Unit
    ) {

        if (
            _isCloudLoading.value ||
            _isAccountLoading.value
        ) return

        clearCloudMessages()

        // Require an authenticated account
        val userId = currentUserId

        if (
            userId == null ||
            cloudRepository.getCurrentUserId() != userId
        ) {

            _cloudErrorMessage.value =
                "Sign in to access cloud storage."

            return
        }

        // Capture the repository associated with the authenticated account
        val activeRepository = repository

        _isCloudLoading.value = true

        // Hide backup reminders during cloud operations
        refreshBackupReminder()

        viewModelScope.launch {

            try {

                inventoryMutex.withLock {

                    verifyActiveAccount(
                        userId,
                        activeRepository
                    )

                    operation(
                        userId,
                        activeRepository
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                Log.e(
                    "BasketBuddy",
                    "Cloud storage operation failed",
                    exception
                )

                if (
                    currentUserId == userId &&
                    repository === activeRepository &&
                    cloudRepository.getCurrentUserId() == userId
                ) {

                    _cloudErrorMessage.value =
                        when (exception) {

                            is IllegalArgumentException -> {

                                exception.message
                                    ?: "Invalid cloud inventory."
                            }

                            is IllegalStateException -> {

                                exception.message
                                    ?: "Unable to complete cloud operation."
                            }

                            else -> {

                                "Cloud operation failed. Check your " +
                                        "internet connection or whether " +
                                        "the cloud backup has changed."
                            }
                        }
                }

            } finally {

                _isCloudLoading.value = false

                // Reset usage timing after completing a cloud operation
                lastBackupReminderTick =
                    SystemClock.elapsedRealtime()

                // Refresh the backup reminder after completing the operation
                refreshBackupReminder()
            }
        }
    }

    // Back up the active account's inventory to Cloud Firestore
    fun backupInventory() {

        executeCloudOperation { userId, activeRepository ->

            // Capture the inventory revision included in the backup
            val backupRevision =
                backupReminderPreferences.getCurrentRevision(
                    userId
                )

            // Export the current local inventory
            val inventory =
                activeRepository.exportInventory()

            verifyActiveAccount(
                userId,
                activeRepository
            )

            // Retrieve the last known cloud backup revision
            val expectedRevision =
                getCloudRevision(userId)

            // Upload the inventory to the authenticated account
            val newRevision = awaitFirebaseTask(
                cloudRepository.uploadInventory(
                    userId = userId,
                    shoppingItems = inventory.shoppingItems,
                    pantryItems = inventory.pantryItems,
                    expectedRevision = expectedRevision
                )
            )

            // Save the updated cloud backup revision
            saveCloudRevision(
                userId,
                newRevision
            )

            // Reset backup reminder tracking after a successful upload
            backupReminderPreferences.markBackupSuccessful(
                userId,
                backupRevision
            )

            verifyActiveAccount(
                userId,
                activeRepository
            )

            _cloudSuccessMessage.value =
                "Inventory backed up successfully."
        }
    }

    // Restore the active account's inventory from Cloud Firestore
    fun restoreInventoryFromCloud() {

        executeCloudOperation { userId, activeRepository ->

            // Download the latest inventory backup
            val snapshot = awaitFirebaseTask(
                cloudRepository.downloadInventory(userId)
            )

            verifyActiveAccount(
                userId,
                activeRepository
            )

            // Prevent restoration when no cloud backup exists
            require(snapshot.exists()) {
                "No cloud backup was found for this account."
            }

            // Retrieve the downloaded backup revision
            val revision = snapshot.getLong("inventoryRevision")
                ?: throw IllegalArgumentException(
                    "The cloud backup revision is missing."
                )

            require(revision > 0) {
                "No valid cloud inventory backup was found."
            }

            // Convert the cloud backup into local inventory
            val inventory =
                BasketBuddyRepository.InventorySnapshot(
                    shoppingItems =
                        convertShoppingItems(snapshot),

                    pantryItems =
                        convertPantryItems(snapshot)
                )

            // Verify the account before modifying local inventory
            verifyActiveAccount(
                userId,
                activeRepository
            )

            // Restore both inventories using a database transaction
            activeRepository.restoreInventory(inventory)

            // Save the restored cloud backup revision
            saveCloudRevision(
                userId,
                revision
            )

            // Clear unbacked changes after a successful restoration
            backupReminderPreferences.markInventoryRestored(
                userId
            )

            verifyActiveAccount(
                userId,
                activeRepository
            )

            _cloudSuccessMessage.value =
                "Inventory restored successfully."
        }
    }
}