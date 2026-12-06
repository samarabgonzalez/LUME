package com.samara.lume.viewmodel

import androidx.annotation.StringRes
import com.samara.lume.data.remote.TiempoActual

/*
  ESTADO DE LA PANTALLA HOY

  La misma idea que DetalleUiState (paso 12), con otros datos:
  - Cargando: la petición a Open-Meteo aún no ha vuelto -> ruedecita.
  - Exito:    ha llegado el tiempo -> va dentro.
  - Error:    no hay red o el servidor falla -> el mensaje va dentro.
*/
sealed interface HoyUiState {
    object Cargando : HoyUiState
    data class Exito(val tiempo: TiempoActual) : HoyUiState
    // El texto vive en strings.xml: aquí solo guardo su id (y el código HTTP si lo hay).
    data class Error(@StringRes val mensajeRes: Int, val codigo: Int? = null) : HoyUiState
}
