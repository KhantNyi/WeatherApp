package com.antifragile.weather

import android.util.Log
import com.google.firebase.auth.FirebaseAuth

object AuthManager {
    private const val TAG = "AuthManager"
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    fun getCurrentUser() = auth.currentUser

    fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        Log.d(TAG, "Attempting sign-in for: $email")
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Sign-in successful for: $email")
                    onSuccess()
                } else {
                    Log.w(TAG, "Sign-in failed for: $email", task.exception)
                    onFailure(task.exception ?: Exception("Sign-in failed"))
                }
            }
    }

    fun signUp(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        Log.d(TAG, "Attempting sign-up for: $email")
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Sign-up successful for: $email")
                    onSuccess()
                } else {
                    Log.w(TAG, "Sign-up failed for: $email", task.exception)
                    onFailure(task.exception ?: Exception("Sign-up failed"))
                }
            }
    }

    fun signOut() {
        Log.d(TAG, "Signing out user: ${auth.currentUser?.email}")
        auth.signOut()
    }
}

