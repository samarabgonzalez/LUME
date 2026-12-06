package com.samara.lume.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samara.lume.R
import com.samara.lume.data.local.PrendaEntity
import com.samara.lume.data.repository.PrendaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/*
  VIEWMODEL DE LA PANTALLA DE DETALLE

  Distinto al de la lista porque tiene otro trabajo: cargar UNA prenda
  concreta y exponer el estado de esa carga (DetalleUiState).

  - _uiState: MutableStateFlow PRIVADO, solo el ViewModel puede cambiarlo.
  - uiState:  StateFlow PÚBLICO de solo lectura, que es lo que observa la pantalla.
*/
class DetallePrendaViewModel(
    private val repository: PrendaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Cargando)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    // Lo llama la pantalla (desde LaunchedEffect) al entrar.
    fun cargarDetallePrenda(prendaId: Int) {
        viewModelScope.launch {
            _uiState.value = DetalleUiState.Cargando

            // La lectura va en un hilo secundario (IO) para no bloquear la interfaz.
            val resultado = withContext(Dispatchers.IO) {
                repository.obtenerPorId(prendaId)
            }

            // Otra vez en el hilo principal, que es donde se toca el estado.
            if (resultado != null) {
                _uiState.value = DetalleUiState.Exito(resultado)
            } else {
                _uiState.value = DetalleUiState.Error(R.string.error_prenda_no_encontrada)
            }
        }
    }

    // Checkbox del detalle: guarda en Room y actualiza también esta pantalla.
    fun cambiarFavorita(prenda: PrendaEntity) {
        viewModelScope.launch {
            val actualizada = prenda.copy(favorita = !prenda.favorita)
            repository.actualizar(actualizada)
            _uiState.value = DetalleUiState.Exito(actualizada)
        }
    }
}
