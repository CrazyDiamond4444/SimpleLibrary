package com.example.mobilelibraryapplication.viewModel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// In your ViewModel
class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    init {
        // Check the current user when the ViewModel is created
        _currentUser.value = auth.currentUser
        println("Current User: ${_currentUser.value}")
    }

    fun refreshCurrentUser() {
        _currentUser.value = auth.currentUser
    }

    // You would also have functions for signing in, signing up, etc.
}