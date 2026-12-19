package com.example.suplaihub.data.api

import com.example.suplaihub.data.model.ApiResponse
import com.example.suplaihub.data.model.AuthData
import com.example.suplaihub.data.model.LoginRequest
import com.example.suplaihub.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<AuthData>>

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<AuthData>>
}
