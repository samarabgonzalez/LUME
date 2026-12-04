package com.samara.lume.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.samara.lume.data.repository.PrendaRepository

/*
  FACTORÍA DEL VIEWMODEL

  Necesito una Factory porque PrendaViewModel recibe el repositorio en su
  constructor y Android no sabe por sí solo de dónde sacarlo. La factoría es
  la "receta" que le explica a Android cómo fabricarlo.

  - <T : ViewModel>: obliga a que lo que me pidan sea sí o sí un ViewModel.
  - isAssignableFrom: compruebo que me piden justo PrendaViewModel.
  - as T: convierto el resultado al tipo exacto que me han pedido.
  - Si me piden otro ViewModel que no sé fabricar, lanzo IllegalArgumentException.
*/
class PrendaViewModelFactory(
    private val repository: PrendaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PrendaViewModel::class.java)) {
            return PrendaViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}
