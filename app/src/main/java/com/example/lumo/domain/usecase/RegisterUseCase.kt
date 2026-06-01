package com.example.lumo.domain.usecase

import com.example.lumo.domain.model.User
import com.example.lumo.domain.repository.AuthRepository

class RegisterUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        if (email.isBlank() || !email.contains("@")) {
            return Result.failure(IllegalArgumentException("El correo electrónico no es válido."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres."))
        }
        return authRepository.register(email, password)
    }

    suspend fun validateLicense(photoUri: String): Result<Boolean> {
        if (photoUri.isBlank()) {
            return Result.failure(IllegalArgumentException("La foto de la licencia es requerida."))
        }
        return authRepository.validateLicense(photoUri)
    }

    suspend fun validateFace(photoUri: String): Result<Boolean> {
        if (photoUri.isBlank()) {
            return Result.failure(IllegalArgumentException("La foto del rostro es requerida."))
        }
        return authRepository.validateFace(photoUri)
    }
}
