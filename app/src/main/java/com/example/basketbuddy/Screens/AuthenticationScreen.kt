package com.example.basketbuddy.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

// Displays the Basket Buddy authentication interface
@Composable
fun AuthenticationScreen(
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onSignIn: (String, String) -> Unit,
    onCreateAccount: (String, String, String) -> Unit,
    onResetPassword: (String) -> Unit,
    onClearMessages: () -> Unit,
    onBack: () -> Unit
) {

    // Store the email address
    var email by rememberSaveable {
        mutableStateOf("")
    }

    // Store the password
    var password by remember {
        mutableStateOf("")
    }

    // Store the password confirmation
    var confirmPassword by remember {
        mutableStateOf("")
    }

    // Determine whether account creation is selected
    var isCreatingAccount by rememberSaveable {
        mutableStateOf(false)
    }

    // Determine whether password reset is selected
    var isResettingPassword by rememberSaveable {
        mutableStateOf(false)
    }

    // Control password visibility
    var passwordVisible by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        // Application title
        Text(
            text = "Basket Buddy",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Display the selected authentication operation
        Text(
            text = when {
                isResettingPassword -> "Reset Password"
                isCreatingAccount -> "Create Account"
                else -> "Sign In"
            },

            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Email address input
        OutlinedTextField(
            value = email,

            onValueChange = {
                email = it
                onClearMessages()
            },

            label = {
                Text("Email Address")
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),

            singleLine = true,

            enabled = !isLoading,

            modifier = Modifier.fillMaxWidth()
        )

        // Display password fields when required
        if (!isResettingPassword) {

            Spacer(modifier = Modifier.height(12.dp))

            // Password input
            OutlinedTextField(
                value = password,

                onValueChange = {
                    password = it
                    onClearMessages()
                },

                label = {
                    Text("Password")
                },

                visualTransformation =
                    if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),

                trailingIcon = {

                    TextButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {

                        Text(
                            if (passwordVisible) "Hide" else "Show"
                        )
                    }
                },

                singleLine = true,

                enabled = !isLoading,

                modifier = Modifier.fillMaxWidth()
            )

            // Display password confirmation during account creation
            if (isCreatingAccount) {

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = confirmPassword,

                    onValueChange = {
                        confirmPassword = it
                        onClearMessages()
                    },

                    label = {
                        Text("Confirm Password")
                    },

                    visualTransformation =
                        PasswordVisualTransformation(),

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),

                    singleLine = true,

                    enabled = !isLoading,

                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Display authentication error messages
        errorMessage?.let { message ->

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Display authentication success messages
        successMessage?.let { message ->

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Execute the selected authentication operation
        Button(
            onClick = {

                when {

                    isResettingPassword -> {
                        onResetPassword(email)
                    }

                    isCreatingAccount -> {
                        onCreateAccount(
                            email,
                            password,
                            confirmPassword
                        )
                    }

                    else -> {
                        onSignIn(email, password)
                    }
                }
            },

            enabled = !isLoading,

            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {

            if (isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    text = when {
                        isResettingPassword -> "Reset Password"
                        isCreatingAccount -> "Create Account"
                        else -> "Sign In"
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Switch between sign-in and account creation
        TextButton(
            onClick = {

                isCreatingAccount =
                    !isCreatingAccount && !isResettingPassword

                isResettingPassword = false

                password = ""
                confirmPassword = ""
                passwordVisible = false

                onClearMessages()
            },

            enabled = !isLoading
        ) {

            Text(
                text = if (
                    isCreatingAccount || isResettingPassword
                ) {
                    "Return to Sign In"
                } else {
                    "Don't have an account? Create Account"
                }
            )
        }

        // Provide access to password reset
        if (!isCreatingAccount && !isResettingPassword) {

            TextButton(
                onClick = {

                    isResettingPassword = true
                    password = ""
                    confirmPassword = ""
                    passwordVisible = false

                    onClearMessages()
                },

                enabled = !isLoading
            ) {

                Text("Forgot Password?")
            }
        }

        // Return to the existing application
        TextButton(
            onClick = {

                password = ""
                confirmPassword = ""
                passwordVisible = false

                onClearMessages()
                onBack()
            },

            enabled = !isLoading
        ) {

            Text("Continue Without Account")
        }
    }
}