package com.example.ucp2pam.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.repository.TernakRepository
import kotlinx.coroutines.launch

data class AuthUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isRegisterMode: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoggedIn: Boolean = false
)

class LoginViewModel(
    private val repository: TernakRepository
) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun updateUsername(value: String) {
        uiState = uiState.copy(username = value, errorMessage = null)
    }

    fun updateEmail(value: String) {
        uiState = uiState.copy(email = value, errorMessage = null)
    }

    fun updatePassword(value: String) {
        uiState = uiState.copy(password = value, errorMessage = null)
    }

    fun toggleMode() {
        uiState = uiState.copy(
            isRegisterMode = !uiState.isRegisterMode,
            errorMessage = null,
            successMessage = null
        )
    }

    fun submitAuth() {
        if (uiState.email.isBlank() || uiState.password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email dan password wajib diisi")
            return
        }
        if (uiState.isRegisterMode && uiState.username.isBlank()) {
            uiState = uiState.copy(errorMessage = "Username wajib diisi untuk registrasi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            if (uiState.isRegisterMode) {
                val result = repository.register(
                    username = uiState.username.trim(),
                    email = uiState.email.trim(),
                    password = uiState.password
                )
                result.fold(
                    onSuccess = {
                        uiState = uiState.copy(
                            isLoading = false,
                            isRegisterMode = false,
                            successMessage = "Registrasi berhasil! Silakan login."
                        )
                    },
                    onFailure = { err ->
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Registrasi gagal"
                        )
                    }
                )
            } else {
                val result = repository.login(
                    email = uiState.email.trim(),
                    password = uiState.password
                )
                result.fold(
                    onSuccess = {
                        uiState = uiState.copy(
                            isLoading = false,
                            isLoggedIn = true
                        )
                    },
                    onFailure = { err ->
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Login gagal"
                        )
                    }
                )
            }
        }
    }

    fun resetLoginFlag() {
        uiState = uiState.copy(isLoggedIn = false)
    }
}