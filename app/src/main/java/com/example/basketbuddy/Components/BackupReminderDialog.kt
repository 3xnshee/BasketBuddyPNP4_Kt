package com.example.basketbuddy.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

// Displays an account backup reminder
@Composable
fun BackupReminderDialog(
    unbackedChanges: Long,
    onBackupClick: () -> Unit,
    onRemindLaterClick: () -> Unit
) {

    AlertDialog(

        // Postpone the reminder when the dialog is dismissed
        onDismissRequest = onRemindLaterClick,

        // Display the cloud backup icon
        icon = {

            Icon(
                imageVector = Icons.Filled.CloudUpload,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },

        // Display the reminder heading
        title = {

            Text(
                text = "Back Up Your Account"
            )
        },

        // Display the backup reminder information
        text = {

            val changeDescription =
                if (unbackedChanges == 1L) {
                    "1 inventory change"
                } else {
                    "$unbackedChanges inventory changes"
                }

            Text(
                text = "You have $changeDescription since " +
                        "your last backup. Back up your shopping " +
                        "list and pantry to keep your inventory safe."
            )
        },

        // Allow the user to back up their inventory
        confirmButton = {

            Button(
                onClick = onBackupClick
            ) {

                Text("Back Up Now")
            }
        },

        // Allow the user to postpone the backup reminder
        dismissButton = {

            TextButton(
                onClick = onRemindLaterClick
            ) {

                Text("Remind Me Later")
            }
        }
    )
}