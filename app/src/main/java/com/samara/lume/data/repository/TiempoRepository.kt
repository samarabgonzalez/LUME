package com.samara.lume.data.repository

import com.samara.lume.data.remote.Ciudad
import com.samara.lume.data.remote.OpenMeteoApi
import com.samara.lume.data.remote.TiempoActual

/*
  REPOSITORIO DEL TIEMPO (data/repository)

  Mismo papel que PrendaRepository: es el único sitio por el que el ViewModel
  pide datos. Lo que cambia es la fuente: aquí no es Room, es la API de
  Open-Meteo a través de Retrofit.
*/
class TiempoRepository(private val api: OpenMeteoApi) {

    // suspend porque la petición a internet tarda.
    // Pido la respuesta entera y devuelvo solo lo de dentro de "current".
    suspend fun obtenerTiempo(ciudad: Ciudad): TiempoActual =
        api.obtenerTiempo(ciudad.latitud, ciudad.longitud).actual
}
