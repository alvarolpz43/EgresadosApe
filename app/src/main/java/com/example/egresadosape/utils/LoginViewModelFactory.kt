package com.example.egresadosape.utils


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.egresadosape.login.AuthRepository
import com.example.egresadosape.login.LoginViewModel

class LoginViewModelFactory(
    private val tokenManager: TokenManager,
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(LoginViewModel::class.java))
        return LoginViewModel(authRepository) as T
    }
}