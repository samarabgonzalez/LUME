package com.samara.lume.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/*
  API DE OPEN-METEO (data/remote)

  Esta interfaz DESCRIBE la petición: método (GET), ruta y parámetros.
  El código de red no lo escribo yo: Retrofit lo genera a partir de la
  interfaz, igual que Room genera el código del DAO a partir de sus anotaciones.

  Petición que sale al llamar a obtenerTiempo(40.4168, -3.7038):
  GET https://api.open-meteo.com/v1/forecast?latitude=40.4168&longitude=-3.7038
      &current=temperature_2m,weather_code&timezone=auto

  Open-Meteo es gratuita para uso no comercial y NO necesita clave (API key).
*/
interface OpenMeteoApi {

    // @GET: petición HTTP GET a la dirección base + "v1/forecast".
    // @Query añade cada parámetro a la URL: ?latitude=..&longitude=..
    @GET("v1/forecast")
    suspend fun obtenerTiempo(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") datos: String = "temperature_2m,weather_code",
        @Query("timezone") zonaHoraria: String = "auto"
    ): RespuestaTiempo
}
