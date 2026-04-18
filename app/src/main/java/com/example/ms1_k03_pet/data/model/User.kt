package com.example.ms1_k03_pet.data.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val data: LoginData
)

data class LoginData(
    val token: String,
    val expiresAt: String,
    val user: User
)

data class User(
    val id: Int,
    val nim: String,
    val email: String,
    val fullName: String
)