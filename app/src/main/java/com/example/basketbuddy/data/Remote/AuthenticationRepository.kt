package com.example.basketbuddy.data.remote

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

// Manages Firebase Authentication operations
class AuthenticationRepository {

    // Initialize Firebase Authentication
    private val authentication = FirebaseAuth.getInstance()

    // Retrieve the currently authenticated user
    fun getCurrentUser(): FirebaseUser? {

        return authentication.currentUser
    }

    // Determine whether a user is authenticated
    fun isUserSignedIn(): Boolean {

        return authentication.currentUser != null
    }

    // Retrieve the authenticated user's unique ID
    fun getUserId(): String? {

        return authentication.currentUser?.uid
    }

    // Retrieve the authenticated user's email address
    fun getUserEmail(): String? {

        return authentication.currentUser?.email
    }

    // Create a new user account
    fun createAccount(
        email: String,
        password: String
    ): Task<AuthResult> {

        return authentication.createUserWithEmailAndPassword(
            email.trim(),
            password
        )
    }

    // Sign into an existing user account
    fun signIn(
        email: String,
        password: String
    ): Task<AuthResult> {

        return authentication.signInWithEmailAndPassword(
            email.trim(),
            password
        )
    }

    // Sign out of the current user account
    fun signOut() {

        authentication.signOut()
    }

    // Send a password reset email
    fun resetPassword(email: String): Task<Void> {

        return authentication.sendPasswordResetEmail(
            email.trim()
        )
    }

    // Observe authentication state changes
    fun addAuthStateListener(
        listener: FirebaseAuth.AuthStateListener
    ) {

        authentication.addAuthStateListener(listener)
    }

    // Remove the authentication state listener
    fun removeAuthStateListener(
        listener: FirebaseAuth.AuthStateListener
    ) {

        authentication.removeAuthStateListener(listener)
    }
}