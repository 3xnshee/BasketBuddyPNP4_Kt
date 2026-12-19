package com.example.basketbuddy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.basketbuddy.data.preferences.BasketBuddyPreferences
import com.example.basketbuddy.navigation.BottomNavigationBar
import com.example.basketbuddy.navigation.NavigationItem
import com.example.basketbuddy.ui.components.BackupReminderDialog
import com.example.basketbuddy.ui.screens.HomeScreen
import com.example.basketbuddy.ui.screens.ShoppingListScreen
import com.example.basketbuddy.ui.screens.PantryScreen
import com.example.basketbuddy.ui.screens.SettingsScreen
import com.example.basketbuddy.ui.screens.AuthenticationScreen
import com.example.basketbuddy.ui.theme.BasketBuddyTheme
import com.example.basketbuddy.viewmodel.BasketBuddyViewModel
import com.example.basketbuddy.viewmodel.AuthenticationViewModel

// Main entry point for Basket Buddy
class MainActivity : ComponentActivity() {

    // Retrieve the application ViewModel
    private val basketBuddyViewModel by lazy {

        ViewModelProvider(this)[BasketBuddyViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display
        enableEdgeToEdge()

        // Load the application interface
        setContent {
            BasketBuddyApp(
                basketBuddyViewModel = basketBuddyViewModel
            )
        }
    }

    // Resume backup reminder tracking when the application becomes active
    override fun onResume() {

        super.onResume()

        basketBuddyViewModel.setBackupReminderTracking(true)
    }

    // Pause backup reminder tracking when the application becomes inactive
    override fun onPause() {

        basketBuddyViewModel.setBackupReminderTracking(false)

        super.onPause()
    }
}

// Base application layout
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasketBuddyApp(
    basketBuddyViewModel: BasketBuddyViewModel = viewModel(),
    authenticationViewModel: AuthenticationViewModel = viewModel()
) {

    // Retrieve the current application context
    val context = LocalContext.current

    // Initialize persistent application preferences
    val preferences = remember(context) {
        BasketBuddyPreferences(context)
    }

    // Store the current application theme preference
    var darkTheme by rememberSaveable {
        mutableStateOf(preferences.getDarkTheme())
    }

    // Store the currently selected navigation destination
    var selectedItem by rememberSaveable {
        mutableStateOf(NavigationItem.HOME)
    }

    // Control authentication screen visibility
    var showAuthentication by rememberSaveable {
        mutableStateOf(false)
    }

    // Observe persistent shopping list data
    val shoppingItems by basketBuddyViewModel
        .shoppingItems.collectAsStateWithLifecycle()

    // Observe persistent pantry inventory data
    val pantryItems by basketBuddyViewModel
        .pantryItems.collectAsStateWithLifecycle()

    // Observe database error messages
    val errorMessage by basketBuddyViewModel
        .errorMessage.collectAsStateWithLifecycle()

    // Observe the currently authenticated user
    val currentUser by authenticationViewModel
        .currentUser.collectAsStateWithLifecycle()

    // Observe authentication loading state
    val authenticationLoading by authenticationViewModel
        .isLoading.collectAsStateWithLifecycle()

    // Observe authentication error messages
    val authenticationError by authenticationViewModel
        .errorMessage.collectAsStateWithLifecycle()

    // Observe authentication success messages
    val authenticationSuccess by authenticationViewModel
        .successMessage.collectAsStateWithLifecycle()

    // Observe account inventory loading state
    val isAccountLoading by basketBuddyViewModel
        .isAccountLoading.collectAsStateWithLifecycle()

    // Observe cloud operation loading state
    val isCloudLoading by basketBuddyViewModel
        .isCloudLoading.collectAsStateWithLifecycle()

    // Observe cloud operation error messages
    val cloudErrorMessage by basketBuddyViewModel
        .cloudErrorMessage.collectAsStateWithLifecycle()

    // Observe cloud operation success messages
    val cloudSuccessMessage by basketBuddyViewModel
        .cloudSuccessMessage.collectAsStateWithLifecycle()

    // Observe backup reminder visibility
    val showBackupReminder by basketBuddyViewModel
        .showBackupReminder.collectAsStateWithLifecycle()

    // Observe inventory changes awaiting backup
    val unbackedChanges by basketBuddyViewModel
        .unbackedChanges.collectAsStateWithLifecycle()

    // Track the account connected to the local database
    var activeUserId by remember {
        mutableStateOf<String?>(null)
    }

    var accountInitialized by remember {
        mutableStateOf(false)
    }

    // Determine whether the active account is ready
    val accountReady =
        accountInitialized &&
                activeUserId == currentUser?.uid &&
                !isAccountLoading

    // Switch local databases when authentication changes
    LaunchedEffect(currentUser?.uid) {

        accountInitialized = false

        val userId = currentUser?.uid

        basketBuddyViewModel.switchAccount(userId)

        activeUserId = userId

        accountInitialized = true
    }

    // Manage application notification messages
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // Display database errors to the user
    LaunchedEffect(errorMessage) {

        errorMessage?.let { message ->

            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Long
            )

            basketBuddyViewModel.clearErrorMessage()
        }
    }

    // Display cloud operation messages outside the Settings screen
    LaunchedEffect(
        cloudErrorMessage,
        cloudSuccessMessage,
        selectedItem,
        showAuthentication,
        currentUser?.uid
    ) {

        if (
            selectedItem != NavigationItem.SETTINGS &&
            !showAuthentication &&
            currentUser != null
        ) {

            val message =
                cloudErrorMessage ?: cloudSuccessMessage

            message?.let {

                snackbarHostState.showSnackbar(
                    message = it,
                    duration = if (cloudErrorMessage != null) {
                        SnackbarDuration.Long
                    } else {
                        SnackbarDuration.Short
                    }
                )

                basketBuddyViewModel.clearCloudMessages()
            }
        }
    }

    // Return to Settings after successful authentication
    LaunchedEffect(currentUser, authenticationLoading) {

        if (currentUser != null &&
            showAuthentication &&
            !authenticationLoading
        ) {

            showAuthentication = false
            selectedItem = NavigationItem.SETTINGS
        }
    }

    // Display authentication success messages outside the authentication screen
    LaunchedEffect(authenticationSuccess, showAuthentication) {

        if (!showAuthentication) {

            authenticationSuccess?.let { message ->

                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short
                )

                authenticationViewModel.clearMessages()
            }
        }
    }

    // Handle device back navigation from the authentication screen
    BackHandler(enabled = showAuthentication) {

        if (!authenticationLoading) {

            showAuthentication = false
            selectedItem = NavigationItem.SETTINGS
            authenticationViewModel.clearMessages()
        }
    }

    // Apply the selected application theme
    BasketBuddyTheme(
        darkTheme = darkTheme
    ) {

        // Display the backup reminder for authenticated accounts
        if (
            showBackupReminder &&
            currentUser != null &&
            accountReady &&
            !showAuthentication &&
            !authenticationLoading &&
            !isCloudLoading
        ) {

            BackupReminderDialog(
                unbackedChanges = unbackedChanges,

                // Back up the current account's inventory
                onBackupClick = {

                    basketBuddyViewModel.backupFromReminder()
                },

                // Postpone the backup reminder
                onRemindLaterClick = {

                    basketBuddyViewModel.postponeBackupReminder()
                }
            )
        }

        // Display backup progress outside the Settings screen
        if (
            isCloudLoading &&
            currentUser != null &&
            accountReady &&
            !showAuthentication &&
            selectedItem != NavigationItem.SETTINGS
        ) {

            AlertDialog(
                onDismissRequest = {},

                title = {

                    Text("Backing Up Inventory")
                },

                text = {

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        CircularProgressIndicator()

                        Text(
                            text = "Please wait while your inventory is backed up.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                },

                confirmButton = {},

                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                )
            )
        }

        Scaffold(

            // Application header
            topBar = {

                TopAppBar(
                    title = {
                        Text(
                            text = "Basket Buddy",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },

                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor =
                            MaterialTheme.colorScheme.primary,

                        titleContentColor =
                            MaterialTheme.colorScheme.onPrimary
                    )
                )
            },

            // Bottom navigation bar
            bottomBar = {

                if (!showAuthentication && accountReady && !isCloudLoading) {

                    BottomNavigationBar(
                        selectedItem = selectedItem,

                        onItemSelected = { item ->
                            if (!basketBuddyViewModel.isCloudLoading.value) {
                                selectedItem = item
                            }
                        }
                    )
                }
            },

            // Display application error messages
            snackbarHost = {

                SnackbarHost(
                    hostState = snackbarHostState
                )
            },

            // Application background
            containerColor = MaterialTheme.colorScheme.background

        ) { innerPadding ->

            // Main content area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),

                contentAlignment = Alignment.Center
            ) {

                // Display the authentication screen when requested
                if (showAuthentication) {

                    AuthenticationScreen(
                        isLoading = authenticationLoading,
                        errorMessage = authenticationError,
                        successMessage = authenticationSuccess,

                        onSignIn = { email, password ->

                            authenticationViewModel.signIn(
                                email,
                                password
                            )
                        },

                        onCreateAccount = {
                                email, password, confirmPassword ->

                            authenticationViewModel.createAccount(
                                email,
                                password,
                                confirmPassword
                            )
                        },

                        onResetPassword = { email ->

                            authenticationViewModel.resetPassword(
                                email
                            )
                        },

                        onClearMessages = {

                            authenticationViewModel.clearMessages()
                        },

                        onBack = {

                            showAuthentication = false
                            selectedItem = NavigationItem.SETTINGS
                        }
                    )

                } else if (!accountReady) {

                    // Display a loading indicator while switching accounts
                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {

                        CircularProgressIndicator()

                        Text(
                            text = "Loading inventory...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                } else {

                    // Display content based on selected destination
                    when (selectedItem) {

                        // Home dashboard
                        NavigationItem.HOME -> {

                            HomeScreen(

                                // Count shopping items not yet purchased
                                shoppingItemCount = shoppingItems.count {
                                    !it.isPurchased
                                },

                                // Count pantry items currently in stock
                                pantryItemCount = pantryItems.count {
                                    !it.isOutOfStock
                                },

                                // Navigate to the shopping list
                                onShoppingClick = {
                                    selectedItem = NavigationItem.SHOPPING
                                },

                                // Navigate to the pantry
                                onPantryClick = {
                                    selectedItem = NavigationItem.PANTRY
                                }
                            )
                        }

                        // Shopping List screen
                        NavigationItem.SHOPPING -> {

                            ShoppingListScreen(
                                shoppingItems = shoppingItems,

                                // Add a new shopping item
                                onAddItem = { name ->

                                    basketBuddyViewModel
                                        .addShoppingItem(name)
                                },

                                // Delete an existing shopping item
                                onDeleteItem = { id ->

                                    basketBuddyViewModel
                                        .deleteShoppingItem(id)
                                },

                                // Update an item's quantity
                                onQuantityChange = { id, quantity ->

                                    basketBuddyViewModel
                                        .updateShoppingQuantity(
                                            id,
                                            quantity
                                        )
                                },

                                // Update an item's purchase status
                                onPurchasedChange = { id, purchased ->

                                    basketBuddyViewModel
                                        .updatePurchasedStatus(
                                            id,
                                            purchased
                                        )
                                },

                                // Transfer purchased items into the pantry
                                onTransferToPantry = {

                                    basketBuddyViewModel
                                        .transferPurchasedItems()
                                },

                                // Update an existing shopping item
                                onEditItem = { id, name, quantity ->

                                    basketBuddyViewModel
                                        .editShoppingItem(
                                            id,
                                            name,
                                            quantity
                                        )
                                }
                            )
                        }

                        // Pantry screen
                        NavigationItem.PANTRY -> {

                            PantryScreen(
                                pantryItems = pantryItems,

                                // Add a new pantry item
                                onAddItem = { name ->

                                    basketBuddyViewModel
                                        .addPantryItem(name)
                                },

                                // Permanently delete a pantry item
                                onDeleteItem = { id ->

                                    basketBuddyViewModel
                                        .deletePantryItem(id)
                                },

                                // Update the current pantry quantity
                                onQuantityChange = { id, quantity ->

                                    basketBuddyViewModel
                                        .updatePantryQuantity(
                                            id,
                                            quantity
                                        )
                                },

                                // Update an existing pantry item
                                onEditItem = { id, name, quantity ->

                                    basketBuddyViewModel
                                        .editPantryItem(
                                            id,
                                            name,
                                            quantity
                                        )
                                },

                                // Retrieve existing shopping list item names
                                shoppingItemNames = shoppingItems.map {
                                    it.name
                                }.toSet(),

                                // Add an out-of-stock pantry item to the shopping list
                                onRestockItem = { id ->

                                    basketBuddyViewModel
                                        .restockPantryItem(id)
                                }
                            )
                        }

                        // Settings screen
                        NavigationItem.SETTINGS -> {

                            SettingsScreen(
                                darkTheme = darkTheme,

                                // Update the application theme
                                onDarkThemeChange = { enabled ->

                                    darkTheme = enabled

                                    // Save the selected application theme
                                    preferences.setDarkTheme(enabled)
                                },

                                // Display the current authentication status
                                isSignedIn = currentUser != null,

                                // Display the authenticated user's email
                                userEmail = currentUser?.email,

                                // Display authentication loading state
                                isLoading = authenticationLoading,

                                // Open the authentication screen
                                onSignInClick = {

                                    authenticationViewModel.clearMessages()
                                    showAuthentication = true
                                },

                                // Sign out of the current account
                                onSignOutClick = {

                                    if (!basketBuddyViewModel.isCloudLoading.value) {
                                        authenticationViewModel.signOut()
                                    }
                                },

                                // Display cloud operation loading state
                                isCloudLoading = isCloudLoading,

                                // Display cloud operation messages
                                cloudErrorMessage = cloudErrorMessage,
                                cloudSuccessMessage = cloudSuccessMessage,

                                // Back up the active account's inventory
                                onBackupClick = {
                                    basketBuddyViewModel.backupInventory()
                                },

                                // Restore the active account's inventory
                                onRestoreClick = {
                                    basketBuddyViewModel.restoreInventoryFromCloud()
                                },

                                // Clear previous cloud operation messages
                                onClearCloudMessages = {
                                    basketBuddyViewModel.clearCloudMessages()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}