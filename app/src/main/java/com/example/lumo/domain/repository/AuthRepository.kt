package com.example.lumo.domain.repository

import com.example.lumo.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(email: String, password: String): Result<User>
    suspend fun validateLicense(photoUri: String): Result<Boolean>
    suspend fun validateFace(photoUri: String): Result<Boolean>
}
