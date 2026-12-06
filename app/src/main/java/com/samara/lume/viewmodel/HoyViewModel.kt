package com.samara.lume.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samara.lume.R
import com.samara.lume.data.remote.CIUDADES
import com.samara.lume.data.remote.Ciudad
import com.samara.lume.data.repository.TiempoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

/*
  VIEWMODEL DE LA PANTALLA HOY

  Pide el tiempo al repositorio y expone dos cosas:
  - uiState: en qué situación está la carga (HoyUiState).
  - ciudad:  qué ciudad está elegida en los chips.
  Misma estructura que DetallePrendaViewModel: un MutableStateFlow PRIVADO
  que solo cambia el ViewModel y un StateFlow PÚBLICO de solo lectura.
*/
class HoyViewModel(
    private val repository: TiempoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HoyUiState>(HoyUiState.Cargando)
    val uiState: StateFlow<HoyUiState> = _uiState.asStateFlow()

    // La ciudad elegida vive aquí (y no en la pantalla) porque el botón ⟳
    // de la barra superior también necesita saberla.
    // Patrón _privado / público: dentro del ViewModel puedo cambiar el valor,
    // pero la pantalla solo puede leerlo.
    private val _ciudad = MutableStateFlow(CIUDADES.first())
    val ciudad: StateFlow<Ciudad> = _ciudad.asStateFlow()

    // init se ejecuta una sola vez, al crear el ViewModel: el tiempo se pide
    // nada más abrir la app, sin esperar a que nadie pulse nada.
    init {
        cargarTiempo()
    }

    // Lo llaman los chips de ciudad.
    fun elegirCiudad(nueva: Ciudad) {
        _ciudad.value = nueva
        cargarTiempo()
    }

    // También lo llaman el botón ⟳ de la barra y "Reintentar" (paso 14).
    fun cargarTiempo() {
        viewModelScope.launch {
            _uiState.value = HoyUiState.Cargando

            try {
                // La petición va en un hilo secundario (IO), como la lectura del detalle.
                val tiempo = withContext(Dispatchers.IO) {
                    repository.obtenerTiempo(_ciudad.value)
                }
                _uiState.value = HoyUiState.Exito(tiempo)
            // Si la petición falla, en vez de cerrarse la app pasamos al estado Error.
            } catch (e: IOException) {
                // No hay red: modo avión, sin Wi-Fi, el servidor no contesta...
                _uiState.value = HoyUiState.Error(R.string.error_red)
            } catch (e: HttpException) {
                // Hay red, pero el servidor responde con error (400, 429, 500...).
                _uiState.value = HoyUiState.Error(R.string.error_servidor, e.code())
            }
        }
    }
}
