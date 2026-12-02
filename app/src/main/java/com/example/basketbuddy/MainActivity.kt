package com.example.basketbuddy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.basketbuddy.data.preferences.BasketBuddyPreferences
import com.example.basketbuddy.navigation.BottomNavigationBar
import com.example.basketbuddy.navigation.NavigationItem
import com.example.basketbuddy.ui.screens.HomeScreen
import com.example.basketbuddy.ui.screens.ShoppingListScreen
import com.example.basketbuddy.ui.screens.PantryScreen
import com.example.basketbuddy.ui.screens.SettingsScreen
import com.example.basketbuddy.ui.theme.BasketBuddyTheme
import com.example.basketbuddy.viewmodel.BasketBuddyViewModel

// Main entry point for Basket Buddy
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display
        enableEdgeToEdge()

        // Load the application interface
        setContent {
            BasketBuddyApp()
        }
    }
}

// Base application layout
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasketBuddyApp(
    basketBuddyViewModel: BasketBuddyViewModel = viewModel()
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

    // Observe persistent shopping list data
    val shoppingItems by basketBuddyViewModel
        .shoppingItems.collectAsStateWithLifecycle()

    // Observe persistent pantry inventory data
    val pantryItems by basketBuddyViewModel
        .pantryItems.collectAsStateWithLifecycle()

    // Observe database error messages
    val errorMessage by basketBuddyViewModel
        .errorMessage.collectAsStateWithLifecycle()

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

    // Apply the selected application theme
    BasketBuddyTheme(
        darkTheme = darkTheme
    ) {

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

                BottomNavigationBar(
                    selectedItem = selectedItem,

                    onItemSelected = { item ->
                        selectedItem = item
                    }
                )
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
                            }
                        )
                    }
                }
            }
        }
    }
}