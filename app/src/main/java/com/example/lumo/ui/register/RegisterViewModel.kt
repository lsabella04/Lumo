package com.example.lumo.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumo.domain.model.User
import com.example.lumo.domain.usecase.RegisterUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RegisterStep {
    object Form : RegisterStep
    object LicenseCapture : RegisterStep
    object LicenseLoading : RegisterStep
    object LicenseValid : RegisterStep
    object FaceCapture : RegisterStep
    object FaceLoading : RegisterStep
    object FaceValid : RegisterStep
    object PaymentCapture : RegisterStep
    object Summary : RegisterStep
    object Success : RegisterStep
}

class RegisterViewModel(private val registerUseCase: RegisterUseCase) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    private val _rememberMe = MutableStateFlow(false)
    val rememberMe: StateFlow<Boolean> = _rememberMe.asStateFlow()

    private val _currentStep = MutableStateFlow<RegisterStep>(RegisterStep.Form)
    val currentStep: StateFlow<RegisterStep> = _currentStep.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun onEmailChanged(value: String) {
        _email.value = value
    }

    fun onPasswordChanged(value: String) {
        _password.value = value
    }

    fun onConfirmPasswordChanged(value: String) {
        _confirmPassword.value = value
    }

    fun onRememberMeChanged(value: Boolean) {
        _rememberMe.value = value
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun setErrorMessage(message: String) {
        _errorMessage.value = message
    }

    fun submitForm() {
        val currentEmail = _email.value
        val currentPwd = _password.value
        val confirmPwd = _confirmPassword.value

        if (currentEmail.isBlank() || !currentEmail.contains("@")) {
            _errorMessage.value = "Por favor, ingrese un correo válido."
            return
        }
        if (currentPwd.length < 6) {
            _errorMessage.value = "La contraseña debe tener al menos 6 caracteres."
            return
        }
        if (currentPwd != confirmPwd) {
            _errorMessage.value = "Las contraseñas no coinciden."
            return
        }
        
        _currentStep.value = RegisterStep.LicenseCapture
    }

    private val _licenseBitmap = MutableStateFlow<android.graphics.Bitmap?>(null)
    val licenseBitmap: StateFlow<android.graphics.Bitmap?> = _licenseBitmap.asStateFlow()

    private val _faceBitmap = MutableStateFlow<android.graphics.Bitmap?>(null)
    val faceBitmap: StateFlow<android.graphics.Bitmap?> = _faceBitmap.asStateFlow()

    fun captureLicense(bitmap: android.graphics.Bitmap?) {
        _licenseBitmap.value = bitmap
        _currentStep.value = RegisterStep.LicenseLoading
        viewModelScope.launch {
            registerUseCase.validateLicense("mock_license_photo_uri")
                .onSuccess {
                    _currentStep.value = RegisterStep.LicenseValid
                }
                .onFailure { exc ->
                    _errorMessage.value = exc.message
                    _currentStep.value = RegisterStep.Form
                }
        }
    }

    fun proceedToFaceCapture() {
        _currentStep.value = RegisterStep.FaceCapture
    }

    fun captureFace(bitmap: android.graphics.Bitmap?) {
        _faceBitmap.value = bitmap
        _currentStep.value = RegisterStep.FaceLoading
        viewModelScope.launch {
            registerUseCase.validateFace("mock_face_photo_uri")
                .onSuccess {
                    _currentStep.value = RegisterStep.FaceValid
                }
                .onFailure { exc ->
                    _errorMessage.value = exc.message
                    _currentStep.value = RegisterStep.Form
                }
        }
    }

    fun proceedToPaymentCapture() {
        _currentStep.value = RegisterStep.PaymentCapture
    }

    fun proceedToSummaryFromPayment() {
        _currentStep.value = RegisterStep.Summary
    }

    fun submitRegistration(onSuccess: () -> Unit) {
        val currentEmail = _email.value
        val currentPwd = _password.value

        _currentStep.value = RegisterStep.Success
        viewModelScope.launch {
            registerUseCase(currentEmail, currentPwd)
                .onSuccess {
                    onSuccess()
                }
                .onFailure { exc ->
                    _errorMessage.value = exc.message
                    _currentStep.value = RegisterStep.Form
                }
        }
    }

    fun cancelRegistration() {
        // Al presionar Cancelar, se regresa a la interfaz de Registro donde se llenan los campos
        _currentStep.value = RegisterStep.Form
    }
}
