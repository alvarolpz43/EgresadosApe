package com.example.egresadosape.sugerencias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class SugerenciasViewModelFactory(
    private val repo: SugerenciasRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(SugerenciasViewModel::class.java))
        return SugerenciasViewModel(repo) as T
    }
}