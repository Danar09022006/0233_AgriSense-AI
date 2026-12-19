package com.example.agrisenseai.util

import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.Response
import java.io.IOException

sealed class Resource<out T> {
    data class Success<T>(val data: T, val message: String? = null) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

object ApiErrorParser {
    private val gson = Gson()

    fun parseError(response: Response<*>, fallbackMessage: String): String {
        val errorBodyString = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }

        if (!errorBodyString.isNullOrBlank()) {
            try {
                val json = gson.fromJson(errorBodyString, JsonObject::class.java)
                val serverMessage = json?.get("message")?.asString
                if (!serverMessage.isNullOrBlank()) {
                    return serverMessage
                }
            } catch (_: Exception) {
                // Abaikan jika bukan JSON valid
            }
        }
        return fallbackMessage
    }

    fun parseException(throwable: Throwable, networkFallback: String, genericFallback: String): String {
        return when (throwable) {
            is IOException -> networkFallback
            else -> throwable.localizedMessage?.takeIf { it.isNotBlank() } ?: genericFallback
        }
    }
}