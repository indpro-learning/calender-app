package com.indpro.calendarapp.data.remote

import com.indpro.calendarapp.data.remote.dto.LoginRequest
import com.indpro.calendarapp.data.remote.dto.RegisterRequest
import com.indpro.calendarapp.data.remote.dto.MessageResponse
import com.indpro.calendarapp.data.remote.dto.TokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<MessageResponse>

    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<TokenResponse>
}
