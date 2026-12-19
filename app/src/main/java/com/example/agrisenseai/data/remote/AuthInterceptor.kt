package com.example.agrisenseai.data.remote

import com.example.agrisenseai.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Jangan sisipkan Authorization header pada endpoint publik auth
        val isPublicAuthEndpoint = path.endsWith("/auth/login") ||
                path.endsWith("/auth/register") ||
                path.endsWith("/auth/refresh")

        if (isPublicAuthEndpoint) {
            return chain.proceed(originalRequest)
        }

        val accessToken = sessionManager.getAccessToken()
        val newRequest = if (!accessToken.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header(HEADER_AUTHORIZATION, "$BEARER_PREFIX$accessToken")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(newRequest)
    }

    companion object {
        const val HEADER_AUTHORIZATION = "Authorization"
        const val BEARER_PREFIX = "Bearer "
    }
}