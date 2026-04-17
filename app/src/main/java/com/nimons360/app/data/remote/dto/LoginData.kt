package com.nimons360.app.data.remote.dto

data class LoginData(
    val token: String,
    val expiresAt: String,
    val user: UserDto
)