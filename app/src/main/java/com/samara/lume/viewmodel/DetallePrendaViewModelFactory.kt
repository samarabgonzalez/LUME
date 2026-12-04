package com.samara.lume.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.samara.lume.data.repository.PrendaRepository

/*
  FACTORÍA DEL VIEWMODEL DE DETALLE

  Igual que PrendaViewModelFactory: DetallePrendaViewModel recibe el
  repositorio en el constructor y Android no sabe de dónde sacarlo.
*/
class DetallePrendaViewModelFactory(
    private val repository: PrendaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetallePrendaViewModel::class.java)) {
            return DetallePrendaViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}
