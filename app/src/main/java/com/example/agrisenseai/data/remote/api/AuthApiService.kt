package com.example.agrisenseai.data.remote.api

import com.example.agrisenseai.data.remote.dto.ApiResponse
import com.example.agrisenseai.data.remote.dto.LoginRequest
import com.example.agrisenseai.data.remote.dto.LoginResponseData
import com.example.agrisenseai.data.remote.dto.RegisterRequest
import com.example.agrisenseai.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<LoginResponseData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>
}