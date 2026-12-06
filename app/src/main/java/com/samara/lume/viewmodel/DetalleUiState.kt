package com.samara.lume.viewmodel

import androidx.annotation.StringRes
import com.samara.lume.data.local.PrendaEntity

/*
  ESTADO DE LA PANTALLA DE DETALLE

  La pantalla de detalle solo puede estar en UNA de estas tres situaciones:
  - Cargando: la consulta a Room todavía no ha terminado -> ruedecita.
  - Exito:    la prenda se ha encontrado -> la guardo dentro del estado.
  - Error:    no se ha encontrado -> guardo el mensaje para mostrarlo.

  Cargando es un "object" porque no lleva datos; Exito y Error son
  "data class" porque cada uno transporta un dato.
*/
sealed interface DetalleUiState {
    object Cargando : DetalleUiState
    data class Exito(val prenda: PrendaEntity) : DetalleUiState
    data class Error(@StringRes val mensajeRes: Int) : DetalleUiState
}
