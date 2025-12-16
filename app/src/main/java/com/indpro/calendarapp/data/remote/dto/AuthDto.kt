package com.indpro.calendarapp.data.remote.dto

data class RegisterRequest(
    val username: String,
    val email: String?,
    val password: String
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class MessageResponse(
    val message: String
)

data class TokenResponse(
    val access_token: String,
    val token_type: String
)
