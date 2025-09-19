package com.example.egresadosape.network

import com.example.egresadosape.login.LoginRequest
import com.example.egresadosape.login.LoginResponse
import com.example.egresadosape.sugerencias.TrabajosDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {
    @POST("login") // ajusta a tu endpoint real
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("trabajos")
    suspend fun getTrabajosAfines(
        @Header("Authorization") token: String
    ): Response<TrabajosDto>
}