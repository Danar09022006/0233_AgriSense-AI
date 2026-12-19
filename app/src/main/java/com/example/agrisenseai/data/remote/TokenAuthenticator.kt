package com.example.agrisenseai.data.remote

import com.google.gson.annotations.SerializedName
import com.example.agrisenseai.data.local.SessionManager
import com.example.agrisenseai.data.remote.dto.ApiResponse
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

data class RefreshTokenRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class RefreshTokenPayload(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String
)

interface TokenRefreshApi {
    @POST("auth/refresh")
    fun refreshToken(@Body request: RefreshTokenRequest): Call<ApiResponse<RefreshTokenPayload>>
}

