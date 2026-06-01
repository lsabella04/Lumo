package com.example.lumo.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumo.domain.model.User
import com.example.lumo.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState
    data class Success(val user: User) : LoginUiState
    data class Error(val message: String) : LoginUiState
}

class LoginViewModel(private val loginUseCase: LoginUseCase) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _rememberMe = MutableStateFlow(false)
    val rememberMe: StateFlow<Boolean> = _rememberMe.asStateFlow()

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _email.value = value
    }

    fun onPasswordChanged(value: String) {
        _password.value = value
    }

    fun onRememberMeChanged(value: Boolean) {
        _rememberMe.value = value
    }

    fun login(onSuccess: () -> Unit) {
        val currentEmail = _email.value
        val currentPassword = _password.value

        if (currentEmail.isBlank() || !currentEmail.contains("@")) {
            _uiState.value = LoginUiState.Error("Por favor, ingrese un correo válido.")
            return
        }
        if (currentPassword.length < 6) {
            _uiState.value = LoginUiState.Error("La contraseña debe tener al menos 6 caracteres.")
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            loginUseCase(currentEmail, currentPassword)
                .onSuccess { user ->
                    _uiState.value = LoginUiState.Success(user)
                    onSuccess()
                }
                .onFailure { exception ->
                    _uiState.value = LoginUiState.Error(exception.message ?: "Ocurrió un error inesperado.")
                }
        }
    }
    
    fun clearError() {
        _uiState.value = LoginUiState.Idle
    }
}
