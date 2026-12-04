package com.samara.lume.data.remote

import com.google.gson.annotations.SerializedName

/*
  MODELO DE LA API · RESPUESTA DEL TIEMPO (data/remote)

  Representa la respuesta de Open-Meteo. No es una entidad de Room (no lleva
  @Entity): no se guarda en el móvil, solo se muestra.

  El JSON trae un objeto "current" dentro de la respuesta, así que aquí hay
  dos clases: la respuesta entera y lo que va dentro de "current".
*/
data class RespuestaTiempo(
    @SerializedName("current")
    val actual: TiempoActual
)

data class TiempoActual(
    @SerializedName("temperature_2m")
    val temperatura: Double,  // grados a 2 metros del suelo: 12.4
    @SerializedName("weather_code")
    val codigo: Int           // código WMO: 0 despejado, 3 nublado, 61 lluvia...
)
