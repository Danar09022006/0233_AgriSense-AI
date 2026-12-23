package com.example.agrisenseai.ui.auth

import androidx.annotation.StringRes
import com.example.agrisenseai.data.local.UserSession

data class AuthUiState(
    val isLoading: Boolean = false,
    val currentUser: UserSession? = null,
    val errorMessage: String? = null,
    @StringRes val nameErrorRes: Int? = null,
    @StringRes val emailErrorRes: Int? = null,
    @StringRes val passwordErrorRes: Int? = null,
    @StringRes val confirmPasswordErrorRes: Int? = null,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false,
    val isLogoutSuccess: Boolean = false
)