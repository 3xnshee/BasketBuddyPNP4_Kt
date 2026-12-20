package com.example.basketbuddy.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Main application settings screen
@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    isSignedIn: Boolean = false,
    userEmail: String? = null,
    isLoading: Boolean = false,
    onSignInClick: () -> Unit = {},
    onSignOutClick: () -> Unit = {},
    isCloudLoading: Boolean = false,
    cloudErrorMessage: String? = null,
    cloudSuccessMessage: String? = null,
    onBackupClick: () -> Unit = {},
    onRestoreClick: () -> Unit = {},
    onClearCloudMessages: () -> Unit = {}
) {

    // Control cloud backup confirmation dialog
    var showBackupConfirmation by remember(isSignedIn, userEmail) {
        mutableStateOf(false)
    }

    // Control cloud restoration confirmation dialog
    var showRestoreConfirmation by remember(isSignedIn, userEmail) {
        mutableStateOf(false)
    }

    // Scrollable settings content
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Screen heading
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        // Screen description
        Text(
            text = "Manage your application preferences.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Account settings heading
        Text(
            text = "Account",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Account settings card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Account information
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Account icon
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = if (isSignedIn) {
                                "Signed In"
                            } else {
                                "Not Signed In"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = if (isSignedIn) {
                                userEmail ?: "Email unavailable"
                            } else {
                                "Sign in or create a Basket Buddy account"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider()

                // Display available account controls
                if (isSignedIn) {

                    OutlinedButton(
                        onClick = onSignOutClick,
                        enabled = !isLoading && !isCloudLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Sign Out")
                    }

                } else {

                    Button(
                        onClick = onSignInClick,
                        enabled = !isLoading && !isCloudLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Sign In / Create Account")
                    }

                    Text(
                        text = "You can continue using Basket Buddy without an account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Display cloud storage options only for authenticated accounts
        if (isSignedIn) {

            // Cloud storage heading
            Text(
                text = "Cloud Storage",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            // Cloud storage card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // Cloud storage information
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // Cloud storage icon
                        Icon(
                            imageVector = Icons.Filled.Cloud,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Inventory Backup",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Back up and restore your shopping list and pantry inventory.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider()

                    // Back up local inventory to cloud storage
                    Button(
                        onClick = {

                            onClearCloudMessages()
                            showBackupConfirmation = true
                        },
                        enabled = isSignedIn &&
                                !isLoading &&
                                !isCloudLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Back Up Inventory")
                    }

                    // Restore local inventory from cloud storage
                    OutlinedButton(
                        onClick = {

                            onClearCloudMessages()
                            showRestoreConfirmation = true
                        },
                        enabled = isSignedIn &&
                                !isLoading &&
                                !isCloudLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Restore Inventory")
                    }

                    // Display cloud operation loading state
                    if (isCloudLoading) {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Processing cloud inventory...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Display cloud operation error messages
                    cloudErrorMessage?.let { message ->

                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    // Display cloud operation success messages
                    cloudSuccessMessage?.let { message ->

                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Display cloud storage connectivity requirements
                    Text(
                        text = "Cloud operations require an internet connection. Local inventory remains available offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Appearance settings heading
        Text(
            text = "Appearance",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Appearance settings card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Dark mode icon
                Icon(
                    imageVector = Icons.Filled.DarkMode,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.width(16.dp))

                // Dark mode information
                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Dark Mode",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Use a darker application theme",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Enable or disable dark mode
                Switch(
                    checked = darkTheme,
                    onCheckedChange = onDarkThemeChange
                )
            }
        }

        // Application information heading
        Text(
            text = "About",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Application information card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Application name and description
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Filled.ShoppingBasket,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {

                        Text(
                            text = "Basket Buddy",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Grocery and pantry management",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider()

                // Application version information
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "Application Version",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "1.0",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // Confirm cloud inventory backup
    if (showBackupConfirmation && isSignedIn) {

        AlertDialog(
            onDismissRequest = {
                showBackupConfirmation = false
            },

            title = {
                Text("Back Up Inventory")
            },

            text = {
                Text(
                    "Upload your current shopping list and pantry inventory to cloud storage? This will replace your previous cloud backup if no conflicting changes exist."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showBackupConfirmation = false
                        onBackupClick()
                    },
                    enabled = !isLoading && !isCloudLoading
                ) {

                    Text("Back Up")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showBackupConfirmation = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }

    // Confirm cloud inventory restoration
    if (showRestoreConfirmation && isSignedIn) {

        AlertDialog(
            onDismissRequest = {
                showRestoreConfirmation = false
            },

            title = {
                Text("Restore Inventory")
            },

            text = {
                Text(
                    "Restore your shopping list and pantry inventory from cloud storage? This will replace your current local inventory. Any changes made since your last backup may be lost."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showRestoreConfirmation = false
                        onRestoreClick()
                    },
                    enabled = !isLoading && !isCloudLoading
                ) {

                    Text(
                        text = "Restore",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showRestoreConfirmation = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}