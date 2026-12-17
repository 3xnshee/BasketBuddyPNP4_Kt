package com.example.basketbuddy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.example.basketbuddy.data.suggestions.GrocerySuggestions

// Reusable grocery item input field with autocomplete suggestions
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemAutocompleteField(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {

    // Track whether the input field currently has focus
    var isFocused by remember {
        mutableStateOf(false)
    }

    // Control whether autocomplete suggestions are displayed
    var showSuggestions by remember {
        mutableStateOf(false)
    }

    // Store the width of the input field
    var textFieldWidth by remember {
        mutableStateOf(0)
    }

    // Retrieve the current screen density
    val density = LocalDensity.current

    // Retrieve matching grocery suggestions
    val suggestions = remember(value) {

        GrocerySuggestions.getSuggestions(
            query = value,
            limit = 5
        )
    }

    // Close suggestions when the input field is cleared
    LaunchedEffect(value) {

        if (value.isBlank()) {

            showSuggestions = false
        }
    }

    // Autocomplete input field container
    Box(
        modifier = modifier
    ) {

        // Grocery item name input field
        OutlinedTextField(
            value = value,

            onValueChange = { updatedValue ->

                // Determine whether the user is deleting characters
                val isDeleting =
                    updatedValue.length < value.length

                // Update the current input
                onValueChange(updatedValue)

                // Display suggestions while the user is typing
                showSuggestions =
                    updatedValue.isNotBlank() &&
                            !isDeleting &&
                            updatedValue.length > value.length
            },

            label = {
                Text("Item name")
            },

            singleLine = true,

            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { size ->

                    textFieldWidth = size.width
                }
                .onFocusChanged { focusState ->

                    isFocused = focusState.isFocused

                    // Hide suggestions when the input loses focus
                    if (!isFocused) {

                        showSuggestions = false
                    }
                },

            // Allow submission using the keyboard
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done
            ),

            keyboardActions = KeyboardActions(
                onDone = {

                    // Prevent blank items from being submitted
                    if (value.isNotBlank()) {

                        showSuggestions = false

                        onSubmit()
                    }
                }
            )
        )

        // Display matching grocery item suggestions
        DropdownMenu(
            expanded = showSuggestions &&
                    isFocused &&
                    suggestions.isNotEmpty() &&
                    value.isNotBlank(),

            onDismissRequest = {

                showSuggestions = false
            },

            // Prevent the dropdown from stealing keyboard focus
            properties = PopupProperties(
                focusable = false
            ),

            // Match the dropdown width to the input field
            modifier = Modifier
                .width(
                    with(density) {
                        textFieldWidth.toDp()
                    }
                )
                .heightIn(max = 280.dp)
        ) {

            // Display each matching grocery item
            suggestions.forEach { suggestion ->

                DropdownMenuItem(
                    text = {

                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },

                    leadingIcon = {

                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },

                    onClick = {

                        // Fill the input field with the selected suggestion
                        onValueChange(suggestion)

                        // Close the suggestion menu after selection
                        showSuggestions = false
                    }
                )
            }
        }
    }
}