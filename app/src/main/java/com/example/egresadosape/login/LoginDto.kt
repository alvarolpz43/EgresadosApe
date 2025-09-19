package com.example.egresadosape.login

import com.google.gson.annotations.SerializedName


data class LoginRequest(
    @SerializedName("cedula") val email: String,
    @SerializedName("ficha") val password: String
)

data class LoginResponse(
    val token: String,
    val userId: String? = null // si tu backend lo devuelve
)
