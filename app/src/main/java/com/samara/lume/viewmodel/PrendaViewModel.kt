package com.samara.lume.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samara.lume.data.local.PrendaEntity
import com.samara.lume.data.repository.PrendaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/*
  CAPA VIEWMODEL

  Guarda el estado que necesitan las pantallas (la lista de prendas) y recibe
  las acciones del usuario (guardar, marcar como favorita...). No dibuja nada
  ni conoce Room: delega las operaciones de datos en el repositorio.

  Sobrevive a los cambios de configuración (por ejemplo, girar el móvil), así
  que la lista no se pierde.
*/
class PrendaViewModel(
    private val repository: PrendaRepository
) : ViewModel() {

    /*
      Convierte el Flow de Room en un StateFlow que la UI puede observar.
      - viewModelScope: la recogida se cancela sola cuando se destruye el ViewModel.
      - WhileSubscribed(5_000): solo escucha a Room mientras alguna pantalla lo
        observa; los 5 segundos de margen evitan repetir la consulta al girar el móvil.
      - initialValue: hasta que llega la primera emisión, la UI ve una lista vacía.
     */
    val listaPrendas: StateFlow<List<PrendaEntity>> = repository.prendas
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Lo llama la lista al pulsar el corazón.
    // copy() crea una copia cambiando solo favorita (las data class son
    // inmutables: no modificamos el objeto original).
    fun cambiarFavorita(prenda: PrendaEntity) {
        viewModelScope.launch {
            repository.actualizar(prenda.copy(favorita = !prenda.favorita))
        }
    }
}
