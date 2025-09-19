package com.example.egresadosape.login

import com.example.egresadosape.network.ApiService
import com.example.egresadosape.utils.TokenManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager,
    private val io: CoroutineDispatcher
) {
    suspend fun login(email: String, password: String) = withContext(io) {
        val res = api.login(LoginRequest(email, password))
        tokenManager.saveToken(res.token) // guarda JWT en DataStore
        res // por si necesitas userId u otros campos
    }

    suspend fun logout() = withContext(io) {
        tokenManager.clearToken()
    }
}