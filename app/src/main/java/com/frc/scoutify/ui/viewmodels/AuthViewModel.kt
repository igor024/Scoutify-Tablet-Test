package com.frc.scoutify.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.frc.scoutify.data.UserPreferences
import com.frc.scoutify.data.entities.User
import com.frc.scoutify.data.repository.ScoutifyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: ScoutifyRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        viewModelScope.launch {
            userPreferences.userIdFlow.collect { userId ->
                if (userId != null) {
                    val user = repository.getUserById(userId)
                    if (user != null) {
                        _currentUser.value = user
                        _authState.value = AuthState.Authenticated
                    } else {
                        _authState.value = AuthState.Unauthenticated
                    }
                } else {
                    _authState.value = AuthState.Unauthenticated
                }
            }
        }
    }

    fun login(username: String, teamNumber: String, rememberMe: Boolean = true) {
        if (username.isBlank() || teamNumber.isBlank()) {
            _authState.value = AuthState.Error("Username and team number are required")
            return
        }

        viewModelScope.launch {
            try {
                var user = repository.getUserByCredentials(username, teamNumber)

                if (user == null) {
                    // Create new user
                    val newUser = User(
                        username = username,
                        teamNumber = teamNumber
                    )
                    val userId = repository.insertUser(newUser)
                    user = repository.getUserById(userId)
                }

                user?.let {
                    if (rememberMe) {
                        userPreferences.saveUserSession(it.userId, it.username, it.teamNumber)
                    }
                    _currentUser.value = it
                    _authState.value = AuthState.Authenticated
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            userPreferences.clearUserSession()
            _currentUser.value = null
            _authState.value = AuthState.Unauthenticated
        }
    }

    fun resetError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Unauthenticated
        }
    }
}

sealed class AuthState {
    object Loading : AuthState()
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    data class Error(val message: String) : AuthState()
}
