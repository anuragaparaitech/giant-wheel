package com.giantwheel.app.data.remote.dto

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String? = null
)

data class AuthResponse(
    val message: String,
    val userId: Long,
    val fullName: String,
    val email: String,
    val role: String,
    val token: String,
    val tokenType: String
)
