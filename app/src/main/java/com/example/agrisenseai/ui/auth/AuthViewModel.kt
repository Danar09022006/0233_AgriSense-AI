package com.example.agrisenseai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenseai.R
import com.example.agrisenseai.data.repository.AuthRepository
import com.example.agrisenseai.util.Resource
import com.example.agrisenseai.util.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(currentUser = authRepository.getCurrentUser())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()

    fun refreshUserSession() {
        _uiState.update { it.copy(currentUser = authRepository.getCurrentUser()) }
    }

    fun clearFieldErrors() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                nameErrorRes = null,
                emailErrorRes = null,
                passwordErrorRes = null,
                confirmPasswordErrorRes = null
            )
        }
    }

    fun consumeNavigationEvents() {
        _uiState.update {
            it.copy(
                isLoginSuccess = false,
                isRegisterSuccess = false,
                isLogoutSuccess = false,
                errorMessage = null
            )
        }
    }

    fun login(email: String, password: String) {
        val emailErr = if (!ValidationUtils.isValidEmail(email)) R.string.err_email_invalid else null
        val passErr = if (!ValidationUtils.isValidPassword(password)) R.string.err_password_min else null

        if (emailErr != null || passErr != null) {
            _uiState.update {
                it.copy(
                    emailErrorRes = emailErr,
                    passwordErrorRes = passErr,
                    errorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    emailErrorRes = null,
                    passwordErrorRes = null
                )
            }

            when (val result = authRepository.login(email, password)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = result.data,
                            isLoginSuccess = true
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun register(name: String, email: String, password: String, confirmPassword: String) {
        val nameErr = if (!ValidationUtils.isNotBlank(name)) R.string.err_name_required else null
        val emailErr = if (!ValidationUtils.isValidEmail(email)) R.string.err_email_invalid else null
        val passErr = if (!ValidationUtils.isValidPassword(password)) R.string.err_password_min else null
        val confirmErr = if (confirmPassword != password) R.string.err_password_mismatch else null

        if (nameErr != null || emailErr != null || passErr != null || confirmErr != null) {
            _uiState.update {
                it.copy(
                    nameErrorRes = nameErr,
                    emailErrorRes = emailErr,
                    passwordErrorRes = passErr,
                    confirmPasswordErrorRes = confirmErr,
                    errorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    nameErrorRes = null,
                    emailErrorRes = null,
                    passwordErrorRes = null,
                    confirmPasswordErrorRes = null
                )
            }

            when (val result = authRepository.register(name, email, password)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRegisterSuccess = true
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.logout()
            _uiState.update {
                AuthUiState(
                    isLoading = false,
                    currentUser = null,
                    isLogoutSuccess = true
                )
            }
        }
    }
}