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

class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val tokenRefreshApi: TokenRefreshApi
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Hindari infinite loop jika sudah dicoba ulang
        if (responseCount(response) >= MAX_RETRY_COUNT) {
            sessionManager.notifySessionExpired()
            return null
        }

        // Abaikan jika 401 memang berasal dari endpoint auth sendiri
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return null
        }

        val failedToken = response.request
            .header(AuthInterceptor.HEADER_AUTHORIZATION)
            ?.removePrefix(AuthInterceptor.BEARER_PREFIX)

        synchronized(this) {
            val currentAccessToken = sessionManager.getAccessToken()

            // Jika thread lain sudah lebih dulu me-refresh token, langsung pakai token baru tersebut
            if (!currentAccessToken.isNullOrBlank() && currentAccessToken != failedToken) {
                return response.request.newBuilder()
                    .header(
                        AuthInterceptor.HEADER_AUTHORIZATION,
                        "${AuthInterceptor.BEARER_PREFIX}$currentAccessToken"
                    )
                    .build()
            }

            val currentRefreshToken = sessionManager.getRefreshToken()
            if (currentRefreshToken.isNullOrBlank()) {
                sessionManager.notifySessionExpired()
                return null
            }

            return try {
                val refreshResponse = tokenRefreshApi
                    .refreshToken(RefreshTokenRequest(currentRefreshToken))
                    .execute()

                val newTokens = refreshResponse.body()?.data
                if (refreshResponse.isSuccessful && newTokens != null) {
                    // Simpan kedua token baru sesuai mekanisme Refresh Token Rotation di backend
                    sessionManager.updateTokens(
                        accessToken = newTokens.accessToken,
                        refreshToken = newTokens.refreshToken
                    )

                    response.request.newBuilder()
                        .header(
                            AuthInterceptor.HEADER_AUTHORIZATION,
                            "${AuthInterceptor.BEARER_PREFIX}${newTokens.accessToken}"
                        )
                        .build()
                } else {
                    sessionManager.notifySessionExpired()
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }

    companion object {
        private const val MAX_RETRY_COUNT = 2
    }
}