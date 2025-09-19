package com.example.egresadosape.sugerencias

data class TrabajosDto(
    val algoritmo: String,
    val perfil: String,
    val red: String,
    val total: Int,
    val trabajos: List<TrabajosStructureDto>
)

data class TrabajosStructureDto(
    val descripcion: String,
    val perfil_requerido: String,
    val salario: Int,
    val score_compatibilidad: Int,
    val titulo: String
)
