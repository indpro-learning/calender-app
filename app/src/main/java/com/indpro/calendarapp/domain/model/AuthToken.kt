package com.indpro.calendarapp.domain.model

data class AuthToken(
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresIn: Long = 0,
    val tokenType: String = "Bearer"
)
