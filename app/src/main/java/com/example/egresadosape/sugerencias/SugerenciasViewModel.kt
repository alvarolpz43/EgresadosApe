// com/example/egresadosape/sugerencias/SugerenciasViewModel.kt
package com.example.egresadosape.sugerencias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SugerenciasUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val algoritmo: String? = null,
    val perfil: String? = null,
    val red: String? = null,
    val total: Int = 0,
    val trabajos: List<TrabajosStructureDto> = emptyList()
)

class SugerenciasViewModel(
    private val repo: SugerenciasRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(SugerenciasUiState(isLoading = true))
    val ui: StateFlow<SugerenciasUiState> = _ui

    init {
        refresh()
    }

    fun refresh() = viewModelScope.launch {
        _ui.update { it.copy(isLoading = true, error = null) }
        val result = repo.getTrabajosAfines()
        result
            .onSuccess { dto ->
                _ui.update {
                    it.copy(
                        isLoading = false,
                        error = null,
                        algoritmo = dto.algoritmo,
                        perfil = dto.perfil,
                        red = dto.red,
                        total = dto.total,
                        trabajos = dto.trabajos
                    )
                }
            }
            .onFailure { e ->
                _ui.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error obteniendo sugerencias"
                    )
                }
            }
    }
}
