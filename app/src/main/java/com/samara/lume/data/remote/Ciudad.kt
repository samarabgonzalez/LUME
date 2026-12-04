package com.samara.lume.data.remote

/*
  CIUDADES DISPONIBLES (data/remote)

  Open-Meteo no busca por nombre: pide latitud y longitud. Cada Ciudad junta
  el nombre que ve el usuario con sus coordenadas.
  CIUDADES es la lista fija de los chips de la pantalla Hoy.
*/
data class Ciudad(
    val nombre: String,
    val latitud: Double,
    val longitud: Double
)

// Lista fija: el orden es el orden de los chips. La primera sale elegida al abrir.
val CIUDADES = listOf(
    Ciudad("Madrid", 40.4168, -3.7038),
    Ciudad("Barcelona", 41.3874, 2.1686),
    Ciudad("Sevilla", 37.3891, -5.9845),
    Ciudad("Las Palmas", 28.1235, -15.4363)
)
