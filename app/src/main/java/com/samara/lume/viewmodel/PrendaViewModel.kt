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
        // launch: arranca una corrutina (trabajo en segundo plano) porque
        // actualizar() es "suspend" y no se puede llamar desde el hilo normal.
        viewModelScope.launch {
            repository.actualizar(prenda.copy(favorita = !prenda.favorita))
        }
    }

    // Lo llama el formulario al pulsar "Guardar".
    // El id no se indica: vale 0 por defecto y Room lo genera al insertar.
    fun agregarPrenda(
        nombre: String,
        categoria: String,
        color: String,
        talla: String,
        marca: String,
        temporada: String,
        fotoUri: String?,
        favorita: Boolean
    ) {
        viewModelScope.launch {
            repository.insertar(
                PrendaEntity(
                    nombre = nombre,
                    categoria = categoria,
                    color = color,
                    talla = talla,
                    marca = marca,
                    temporada = temporada,
                    fotoUri = fotoUri,
                    favorita = favorita,
                    fechaAlta = System.currentTimeMillis() // fecha y hora de ahora, en milisegundos
                )
            )
        }
    }

    // Lo llama el detalle al confirmar "Eliminar".
    // Va en este ViewModel y no en el del detalle: el del detalle se destruye
    // al volver atrás y podría cancelar el borrado a medias.
    fun eliminarPrenda(prenda: PrendaEntity) {
        viewModelScope.launch {
            repository.eliminar(prenda)
        }
    }
}
