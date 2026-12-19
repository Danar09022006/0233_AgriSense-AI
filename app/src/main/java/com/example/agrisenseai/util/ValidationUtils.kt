package com.example.agrisenseai.util

import android.util.Patterns

object ValidationUtils {
    private const val MIN_PASSWORD_LENGTH = 6

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()
    }

    fun isValidPassword(password: String): Boolean {
        return password.length >= MIN_PASSWORD_LENGTH
    }

    fun isNotBlank(value: String): Boolean {
        return value.trim().isNotEmpty()
    }
}