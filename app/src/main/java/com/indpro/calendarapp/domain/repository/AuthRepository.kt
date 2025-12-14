package com.indpro.calendarapp.domain.repository

import com.indpro.calendarapp.domain.model.AuthToken

interface AuthRepository {
    suspend fun loginWithMicrosoft(authCode: String): Result<AuthToken>
    suspend fun refreshToken(refreshToken: String): Result<AuthToken>
    suspend fun logout()
    suspend fun getStoredToken(): AuthToken?
    suspend fun isAuthenticated(): Boolean
}
