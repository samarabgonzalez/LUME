package com.samara.lume.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.samara.lume.data.repository.TiempoRepository

/*
  FACTORÍA DEL VIEWMODEL DE HOY

  La tercera Factory de la app y la misma forma que las otras dos:
  HoyViewModel recibe el repositorio en el constructor y Android no sabe
  de dónde sacarlo.
*/
class HoyViewModelFactory(
    private val repository: TiempoRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HoyViewModel::class.java)) {
            return HoyViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}
