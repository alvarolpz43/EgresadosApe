package com.example.egresadosape.sugerencias

import com.example.egresadosape.network.ApiService
import com.example.egresadosape.utils.TokenManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class SugerenciasRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager,
    private val io: CoroutineDispatcher
) {
    suspend fun getTrabajosAfines(): Result<TrabajosDto> = withContext(io) {
        try {
            val rawToken = tokenManager.token.first()
                ?: return@withContext Result.failure(IllegalStateException("Sin token"))

            val authHeader = "Bearer $rawToken"

            val resp = api.getTrabajosAfines(authHeader)

            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(NullPointerException("Respuesta vacía"))
                }
            } else {
                Result.failure(HttpException(resp))
            }
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}