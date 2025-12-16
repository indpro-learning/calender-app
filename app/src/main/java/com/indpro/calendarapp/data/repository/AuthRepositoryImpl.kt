package com.indpro.calendarapp.data.repository

import com.indpro.calendarapp.data.datastore.TokenManager
import com.indpro.calendarapp.data.remote.AuthApi
import com.indpro.calendarapp.data.remote.dto.LoginRequest
import com.indpro.calendarapp.data.remote.dto.RegisterRequest
import com.indpro.calendarapp.domain.model.AuthToken
import com.indpro.calendarapp.domain.model.AuthResult
import com.indpro.calendarapp.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) : AuthRepository {
    
    override suspend fun login(username: String, password: String): AuthResult {
        return try {
            val response = authApi.login(LoginRequest(username, password))
            
            when {
                response.isSuccessful -> {
                    val token = response.body()?.access_token
                    if (token != null) {
                        tokenManager.saveToken(token)
                        AuthResult.Success
                    } else {
                        AuthResult.Error("Invalid response from server")
                    }
                }
                response.code() == 401 -> {
                    AuthResult.Error("Invalid username or password")
                }
                response.code() == 400 -> {
                    AuthResult.Error("Invalid request")
                }
                else -> {
                    AuthResult.Error("Login failed: ${response.message()}")
                }
            }
        } catch (e: java.net.UnknownHostException) {
            AuthResult.Error("Check your internet connection")
        } catch (e: java.net.SocketTimeoutException) {
            AuthResult.Error("Connection timeout")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Unknown error occurred")
        }
    }

    override suspend fun register(username: String, email: String?, password: String): AuthResult {
        return try {
            val response = authApi.register(RegisterRequest(username, email, password))
            
            when {
                response.isSuccessful -> {
                    AuthResult.Success
                }
                response.code() == 400 -> {
                    AuthResult.Error("Username or email already exists")
                }
                else -> {
                    AuthResult.Error("Registration failed: ${response.message()}")
                }
            }
        } catch (e: java.net.UnknownHostException) {
            AuthResult.Error("Check your internet connection")
        } catch (e: java.net.SocketTimeoutException) {
            AuthResult.Error("Connection timeout")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Unknown error occurred")
        }
    }

    override suspend fun loginWithMicrosoft(authCode: String): Result<AuthToken> {
        return try {
            Result.failure(NotImplementedError("Microsoft login not yet implemented"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun refreshToken(refreshToken: String): Result<AuthToken> {
        return try {
            Result.failure(NotImplementedError("Token refresh not yet implemented"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        tokenManager.clearToken()
    }

    override suspend fun getStoredToken(): AuthToken? {
        return null
    }

    override suspend fun isAuthenticated(): Boolean {
        return getStoredToken() != null
    }
}
