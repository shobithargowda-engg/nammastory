package com.example.nammakathey1.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: FirebaseUser) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    val currentUser: FirebaseUser? get() = auth.currentUser

    fun signIn(email: String, password: String) {
        if (!validate(email, password)) return
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                _authState.value = AuthState.Success(result.user!!)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(friendlyError(e.message))
            }
        }
    }

    fun register(email: String, password: String) {
        if (!validate(email, password)) return
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                _authState.value = AuthState.Success(result.user!!)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(friendlyError(e.message))
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _authState.value = AuthState.Idle
    }

    fun clearError() {
        _authState.value = AuthState.Idle
    }

    private fun validate(email: String, password: String): Boolean {
        return when {
            email.isBlank() -> { _authState.value = AuthState.Error("Email cannot be empty"); false }
            password.length < 6 -> { _authState.value = AuthState.Error("Password must be at least 6 characters"); false }
            else -> true
        }
    }

    private fun friendlyError(msg: String?): String = when {
        msg == null -> "Something went wrong. Please try again."
        "no user record" in msg.lowercase() -> "No account found with this email."
        "password is invalid" in msg.lowercase() -> "Incorrect password."
        "email address is already in use" in msg.lowercase() -> "This email is already registered."
        "badly formatted" in msg.lowercase() -> "Please enter a valid email address."
        "network" in msg.lowercase() -> "No internet connection."
        else -> "Error: $msg"
    }
}
