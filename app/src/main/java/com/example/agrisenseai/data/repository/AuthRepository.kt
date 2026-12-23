package com.example.agrisenseai.data.repository

import android.content.Context
import com.example.agrisenseai.R
import com.example.agrisenseai.data.local.SessionManager
import com.example.agrisenseai.data.local.UserSession
import com.example.agrisenseai.data.remote.api.AuthApiService
import com.example.agrisenseai.data.remote.dto.LoginRequest
import com.example.agrisenseai.data.remote.dto.RegisterRequest
import com.example.agrisenseai.data.remote.dto.UserDto
import com.example.agrisenseai.util.ApiErrorParser
import com.example.agrisenseai.util.Resource

class AuthRepository(
    private val context: Context,
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager
) {

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    fun getCurrentUser(): UserSession? = sessionManager.getUserSession()

    suspend fun register(name: String, email: String, password: String): Resource<UserDto> {
        return try {
            val response = authApiService.register(
                RegisterRequest(
                    name = name.trim(),
                    email = email.trim().lowercase(),
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Resource.Success(data = body.data, message = body.message)
            } else {
                Resource.Error(
                    message = ApiErrorParser.parseError(
                        response = response,
                        fallbackMessage = context.getString(R.string.error_generic)
                    ),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            Resource.Error(
                message = ApiErrorParser.parseException(
                    throwable = e,
                    networkFallback = context.getString(R.string.error_network),
                    genericFallback = context.getString(R.string.error_generic)
                )
            )
        }
    }

    suspend fun login(email: String, password: String): Resource<UserSession> {
        return try {
            val response = authApiService.login(
                LoginRequest(
                    email = email.trim().lowercase(),
                    password = password
                )
            )
            val body = response.body()
            val loginData = body?.data
            if (response.isSuccessful && body?.success == true && loginData != null) {
                val userSession = UserSession(
                    id = loginData.user.id,
                    name = loginData.user.name,
                    email = loginData.user.email,
                    role = loginData.user.role
                )
                sessionManager.saveSession(
                    accessToken = loginData.accessToken,
                    refreshToken = loginData.refreshToken,
                    user = userSession
                )
                Resource.Success(data = userSession, message = body.message)
            } else {
                Resource.Error(
                    message = ApiErrorParser.parseError(
                        response = response,
                        fallbackMessage = context.getString(R.string.error_generic)
                    ),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            Resource.Error(
                message = ApiErrorParser.parseException(
                    throwable = e,
                    networkFallback = context.getString(R.string.error_network),
                    genericFallback = context.getString(R.string.error_generic)
                )
            )
        }
    }

    suspend fun logout(): Resource<Unit> {
        return try {
            authApiService.logout()
            Resource.Success(Unit)
        } catch (_: Exception) {
            // Tetap sukses keluar secara lokal meski server tidak terjangkau
            Resource.Success(Unit)
        } finally {
            sessionManager.clearSession()
        }
    }
}