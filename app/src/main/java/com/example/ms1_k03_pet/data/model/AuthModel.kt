package com.example.ms1_k03_pet.data.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class ApiResponse<T>(
    val data: T
)

data class LoginResponseData(
    val token: String,
    val expiresAt: String,
    val user: User
)