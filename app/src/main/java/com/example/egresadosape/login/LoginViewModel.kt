package com.example.egresadosape.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)


class LoginViewModel (
    private val repo: AuthRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(LoginUiState())
    val ui: StateFlow<LoginUiState> = _ui

    fun onEmailChange(v: String) = _ui.update { it.copy(email = v, error = null) }
    fun onPasswordChange(v: String) = _ui.update { it.copy(password = v, error = null) }
    fun togglePassword() = _ui.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }

    fun login(onSuccess: () -> Unit) = viewModelScope.launch {
        val email = ui.value.email.trim()
        val pass = ui.value.password

        // Validaciones básicas
        if (email.isEmpty() || pass.isEmpty()) {
            _ui.update { it.copy(error = "Ingresa correo y contraseña") }
            return@launch
        }
//        if (!android.util.Patterns..matcher(email).matches()) {
//            _ui.update { it.copy(error = "Correo inválido") }
//            return@launch
//        }

        _ui.update { it.copy(isLoading = true, error = null) }
        runCatching { repo.login(email, pass) }
            .onSuccess {
                _ui.update { it.copy(isLoading = false) }
                onSuccess()
            }
            .onFailure { e ->
                _ui.update { it.copy(isLoading = false, error = e.message ?: "Error al iniciar sesión") }
            }
    }
}