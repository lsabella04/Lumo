package com.example.lumo.data.repository

import com.example.lumo.domain.model.User
import com.example.lumo.domain.repository.AuthRepository
import kotlinx.coroutines.delay

class AuthRepositoryImpl : AuthRepository {

    override suspend fun login(email: String, password: String): Result<User> {
        delay(1500) // Simular retardo de red
        return if (email == "admin@lumo.com" && password == "lumo123") {
            Result.success(User(email = email, isRememberMe = true))
        } else if (email.startsWith("error")) {
            Result.failure(Exception("Error de red. Inténtelo de nuevo."))
        } else {
            Result.failure(Exception("Credenciales incorrectas."))
        }
    }

    override suspend fun register(email: String, password: String): Result<User> {
        delay(1500)
        return if (email.startsWith("error")) {
            Result.failure(Exception("Este correo ya está registrado o el servidor no respondió."))
        } else {
            Result.success(User(email = email, isLicenseValidated = true, isFaceValidated = true))
        }
    }

    override suspend fun validateLicense(photoUri: String): Result<Boolean> {
        delay(2000) // Simular procesamiento de imagen OCR
        return if (photoUri.contains("invalid")) {
            Result.failure(Exception("La licencia de conducir no es legible o está expirada."))
        } else {
            Result.success(true)
        }
    }

    override suspend fun validateFace(photoUri: String): Result<Boolean> {
        delay(2000) // Simular biometría facial
        return if (photoUri.contains("invalid")) {
            Result.failure(Exception("No se pudo validar el rostro. Verifique la iluminación."))
        } else {
            Result.success(true)
        }
    }
}
