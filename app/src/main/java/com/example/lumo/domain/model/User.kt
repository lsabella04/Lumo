package com.example.lumo.domain.model

data class User(
    val email: String,
    val isRememberMe: Boolean = false,
    val isLicenseValidated: Boolean = false,
    val isFaceValidated: Boolean = false,
    val profilePhotoUri: String? = null
)
