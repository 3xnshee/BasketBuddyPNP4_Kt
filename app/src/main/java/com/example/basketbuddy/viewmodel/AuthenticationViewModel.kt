package com.example.basketbuddy.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.example.basketbuddy.data.remote.AuthenticationRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Manages Basket Buddy authentication state
class AuthenticationViewModel : ViewModel() {

    // Initialize the authentication repository
    private val repository = AuthenticationRepository()

    // Store the currently authenticated user
    private val _currentUser =
        MutableStateFlow<FirebaseUser?>(
            repository.getCurrentUser()
        )

    val currentUser: StateFlow<FirebaseUser?> =
        _currentUser.asStateFlow()

    // Store the current loading state
    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    // Store authentication error messages
    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    // Store authentication success messages
    private val _successMessage =
        MutableStateFlow<String?>(null)

    val successMessage: StateFlow<String?> =
        _successMessage.asStateFlow()

    // Observe authentication state changes
    private val authStateListener =
        FirebaseAuth.AuthStateListener { authentication ->

            _currentUser.value = authentication.currentUser
        }

    init {

        repository.addAuthStateListener(authStateListener)
    }

    // Clear authentication messages
    fun clearMessages() {

        _errorMessage.value = null
        _successMessage.value = null
    }

    // Validate the provided email address
    private fun validateEmail(email: String): Boolean {

        if (email.isBlank()) {

            _errorMessage.value =
                "Email address is required."

            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {

            _errorMessage.value =
                "Enter a valid email address."

            return false
        }

        return true
    }

    // Validate the provided password
    private fun validatePassword(password: String): Boolean {

        if (password.isBlank()) {

            _errorMessage.value =
                "Password is required."

            return false
        }

        if (password.length < 6) {

            _errorMessage.value =
                "Password must contain at least 6 characters."

            return false
        }

        return true
    }

    // Create a new user account
    fun createAccount(
        email: String,
        password: String,
        confirmPassword: String
    ) {

        if (_isLoading.value) return

        clearMessages()

        if (!validateEmail(email)) return

        if (!validatePassword(password)) return

        if (password != confirmPassword) {

            _errorMessage.value =
                "Passwords do not match."

            return
        }

        _isLoading.value = true

        repository.createAccount(email, password)
            .addOnCompleteListener { task ->

                _isLoading.value = false

                if (task.isSuccessful) {

                    _currentUser.value =
                        repository.getCurrentUser()

                    _successMessage.value =
                        "Account created successfully."

                } else {

                    _errorMessage.value =
                        "Unable to create account. Please verify your information and try again."
                }
            }
    }

    // Sign into an existing user account
    fun signIn(
        email: String,
        password: String
    ) {

        if (_isLoading.value) return

        clearMessages()

        if (!validateEmail(email)) return

        if (password.isBlank()) {

            _errorMessage.value =
                "Password is required."

            return
        }

        _isLoading.value = true

        repository.signIn(email, password)
            .addOnCompleteListener { task ->

                _isLoading.value = false

                if (task.isSuccessful) {

                    _currentUser.value =
                        repository.getCurrentUser()

                    _successMessage.value =
                        "Signed in successfully."

                } else {

                    _errorMessage.value =
                        "Unable to sign in. Check your credentials and connection."
                }
            }
    }

    // Sign out of the current user account
    fun signOut() {

        if (_isLoading.value) return

        clearMessages()

        repository.signOut()

        _currentUser.value = null

        _successMessage.value =
            "Signed out successfully."
    }

    // Send a password reset email
    fun resetPassword(email: String) {

        if (_isLoading.value) return

        clearMessages()

        if (!validateEmail(email)) return

        _isLoading.value = true

        repository.resetPassword(email)
            .addOnCompleteListener { task ->

                _isLoading.value = false

                if (task.isSuccessful) {

                    _successMessage.value =
                        "If an account exists, password reset instructions will be sent."

                } else {

                    _errorMessage.value =
                        "Unable to request a password reset. Please try again."
                }
            }
    }

    // Remove authentication listeners when the ViewModel is cleared
    override fun onCleared() {

        repository.removeAuthStateListener(authStateListener)

        super.onCleared()
    }
}