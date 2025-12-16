package com.indpro.calendarapp.domain.repository

import com.indpro.calendarapp.domain.model.AuthToken
import com.indpro.calendarapp.domain.model.AuthResult

interface AuthRepository {
    // FastAPI backend authentication
    suspend fun login(username: String, password: String): AuthResult
    suspend fun register(username: String, email: String?, password: String): AuthResult
    
    // Microsoft auth (legacy - may be removed)
    suspend fun loginWithMicrosoft(authCode: String): Result<AuthToken>
    suspend fun refreshToken(refreshToken: String): Result<AuthToken>
    suspend fun logout()
    suspend fun getStoredToken(): AuthToken?
    suspend fun isAuthenticated(): Boolean
}
