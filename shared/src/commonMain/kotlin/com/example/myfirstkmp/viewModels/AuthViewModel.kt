package com.example.myfirstkmp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.repositories.interfaces.AuthError
import com.example.myfirstkmp.data.repositories.interfaces.AuthRepository
import com.example.myfirstkmp.data.repositories.interfaces.AuthResult
import dev.gitlive.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AuthAction {
    data class UpdateEmail(val email: String) : AuthAction
    data class UpdatePassword(val password: String) : AuthAction
    data class UpdateConfirmPassword(val password: String) : AuthAction
    data object ToggleAuthMode : AuthAction
    data object Submit : AuthAction
    data object SignOut : AuthAction
    data object ClearError : AuthAction
}

sealed interface AuthEffect {
    data object NavigateToHome : AuthEffect
}

data class AuthState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isSignUp: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<FirebaseUser?> = authRepository.authState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = authRepository.currentUser
        )

    val getCurrentUser: StateFlow<FirebaseUser?> = currentUser

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AuthEffect>()
    val effect: SharedFlow<AuthEffect> = _effect.asSharedFlow()

    fun onAction(action: AuthAction) {
        when (action) {
            is AuthAction.UpdateEmail -> _state.update { it.copy(email = action.email, errorMessage = null) }
            is AuthAction.UpdatePassword -> _state.update { it.copy(password = action.password, errorMessage = null) }
            is AuthAction.UpdateConfirmPassword -> _state.update { it.copy(confirmPassword = action.password, errorMessage = null) }
            AuthAction.ToggleAuthMode -> _state.update { it.copy(isSignUp = !it.isSignUp, errorMessage = null) }
            AuthAction.ClearError -> _state.update { it.copy(errorMessage = null) }
            AuthAction.SignOut -> signOut()
            AuthAction.Submit -> if (_state.value.isSignUp) signUp() else signIn()
        }
    }

    private fun signIn() {
        val emailValue = _state.value.email.trim()
        val passwordValue = _state.value.password.trim()

        if (emailValue.isEmpty() || passwordValue.isEmpty()) {
            _state.update { it.copy(errorMessage = "Please fill in all fields") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.signIn(emailValue, passwordValue)
            _state.update { it.copy(isLoading = false) }
            
            when (result) {
                is AuthResult.Success -> _effect.emit(AuthEffect.NavigateToHome)
                is AuthResult.Failure -> {
                    val message = when (result.error) {
                        AuthError.InvalidCredentials -> "Invalid email or password."
                        AuthError.NetworkIssue -> "Network error. Please check your connection."
                        is AuthError.Unknown -> result.error.exception.message ?: "Sign in failed"
                    }
                    _state.update { it.copy(errorMessage = message) }
                }
            }
        }
    }

    private fun signUp() {
        val emailValue = _state.value.email.trim()
        val passwordValue = _state.value.password.trim()
        val confirmPasswordValue = _state.value.confirmPassword.trim()

        if (emailValue.isEmpty() || passwordValue.isEmpty()) {
            _state.update { it.copy(errorMessage = "Please fill in all fields") }
            return
        }

        if (passwordValue != confirmPasswordValue) {
            _state.update { it.copy(errorMessage = "Passwords do not match") }
            return
        }

        if (passwordValue.length < 6) {
            _state.update { it.copy(errorMessage = "Password must be at least 6 characters") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.signUp(emailValue, passwordValue)
            _state.update { it.copy(isLoading = false) }
            
            when (result) {
                is AuthResult.Success -> _effect.emit(AuthEffect.NavigateToHome)
                is AuthResult.Failure -> {
                    val message = when (result.error) {
                        AuthError.InvalidCredentials -> "Invalid email format or already exists."
                        AuthError.NetworkIssue -> "Network error. Please check your connection."
                        is AuthError.Unknown -> result.error.exception.message ?: "Sign up failed"
                    }
                    _state.update { it.copy(errorMessage = message) }
                }
            }
        }
    }

    private fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}
