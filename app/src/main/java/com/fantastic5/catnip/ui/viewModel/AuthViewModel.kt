package com.fantastic5.catnip.ui.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.data.model.SessionState
import com.fantastic5.catnip.remote.firestore.FirebaseAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

//Title: UIState in Kotlin: Basic Information and Usage Tips for Android
//Author: Berk Özyurt
//Date: 11 February 2024
//Version: 1
//Available: https://medium.com/@BerkOzyurt/uistate-in-kotlin-basic-information-and-usage-tips-2b07683ddb3f


// Represents UI states for authentication
sealed class AuthUiState {
    data object Idle : AuthUiState()          // No action happening
    data object Loading : AuthUiState()       // Waiting for response
    data class Success(val isGuest: Boolean) : AuthUiState() // Success state
    data class Error(val message: String) : AuthUiState()    // Error state
}

// ViewModel responsible for handling authentication logic
class AuthViewModel(
    private val repository: FirebaseAuthRepository
) : ViewModel() {

    // Holds current UI state (loading, success, error)
    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    // Holds current logged-in session information
    private val _sessionState = MutableStateFlow(SessionState())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    // =========================
    // SIGN UP FUNCTION
    // =========================
    fun signUp(username: String, email: String, password: String, confirmPassword: String) {

        // Log start of signup process
        Log.d("AUTH", "Sign up started for username=$username")

        // Validate inputs
        if (username.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            Log.w("AUTH", "Sign up failed: empty fields")
            _authUiState.value = AuthUiState.Error("Please fill in all fields")
            return
        }

        if (password != confirmPassword) {
            Log.w("AUTH", "Sign up failed: passwords do not match")
            _authUiState.value = AuthUiState.Error("Passwords do not match")
            return
        }

        if (password.length < 6) {
            Log.w("AUTH", "Sign up failed: password too short")
            _authUiState.value = AuthUiState.Error("Password must be at least 6 characters")
            return
        }

        viewModelScope.launch {

            // Set loading state
            _authUiState.value = AuthUiState.Loading
            Log.d("AUTH", "Calling repository.signUp()")

            val result = repository.signUp(username, email, password)

            result.onSuccess { user ->

                Log.d("AUTH", "Sign up successful: uid=${user.uid}")

                _sessionState.value = SessionState(
                    isLoggedIn = true,
                    userId = user.uid,
                    username = user.displayName ?: "User",
                    email = user.email ?: "",
                    joinedDate = formatJoinedDate(user.metadata?.creationTimestamp)
                )

                _authUiState.value = AuthUiState.Success(isGuest = false)
            }.onFailure {

                // Log error
                Log.e("AUTH", "Sign up failed: ${it.message}")

                _authUiState.value = AuthUiState.Error(it.message ?: "Sign up failed")
            }
        }
    }

    // =========================
    // LOGIN FUNCTION
    // =========================
    fun login(username: String, password: String) {

        Log.d("AUTH", "Login attempt for username=$username")

        // Validate input
        if (username.isBlank() || password.isBlank()) {
            Log.w("AUTH", "Login failed: empty email or password")
            _authUiState.value = AuthUiState.Error("email and password are required")
            return
        }

        viewModelScope.launch {

            _authUiState.value = AuthUiState.Loading
            Log.d("AUTH", "Calling repository.login()")

            val result = repository.login(username, password)

            result.onSuccess { user ->

                Log.d("AUTH", "Login successful: uid=${user.uid}")

                _sessionState.value = SessionState(
                    isLoggedIn = true,
                    userId = user.uid,
                    username = user.displayName ?: "User",
                    email = user.email ?: "",
                    joinedDate = formatJoinedDate(user.metadata?.creationTimestamp)
                )

                _authUiState.value = AuthUiState.Success(isGuest = false)
            }.onFailure {

                Log.e("AUTH", "Login failed: ${it.message}")

                _authUiState.value = AuthUiState.Error(it.message ?: "Login failed")
            }
        }
    }


    // =========================
    // SIGN OUT
    // =========================
    fun signOut() {

        Log.d("AUTH", "Signing out userId=${_sessionState.value.userId}")

        _sessionState.value = SessionState()
        _authUiState.value = AuthUiState.Idle

        Log.d("AUTH", "Session cleared")
    }

    // Reset UI state
    fun resetState() {
        Log.d("AUTH", "Auth UI state reset")
        _authUiState.value = AuthUiState.Idle
    }

    private fun formatJoinedDate(timestamp: Long?): String {
        if (timestamp == null) return "Unknown"

        val formatter = java.text.SimpleDateFormat(
            "MMMM yyyy",
            java.util.Locale.getDefault()
        )

        return formatter.format(java.util.Date(timestamp))
    }
}