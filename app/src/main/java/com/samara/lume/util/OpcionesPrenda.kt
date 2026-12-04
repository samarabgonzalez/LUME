package com.samara.lume.util

/*
  UTILIDADES · OPCIONES DE UNA PRENDA

  Las categorías y temporadas que puede tener una prenda. No son textos de la
  interfaz sino DATOS: se guardan tal cual en la columna "categoria" o
  "temporada" de Room (como un dato más de la prenda). Por eso viven en Kotlin
  y no en strings.xml.

  "object" = una sola instancia. Se usa sin crear nada:
  OpcionesPrenda.categorias, OpcionesPrenda.VERANO...
*/
object OpcionesPrenda {

    // El orden de la lista es el orden de los chips.
    val categorias = listOf(
        "Camiseta", "Camisa", "Jersey", "Pantalón", "Falda",
        "Vestido", "Abrigo", "Calzado", "Accesorio"
    )

    // const val: constante de verdad, se conoce al compilar.
    const val VERANO = "Verano"
    const val INVIERNO = "Invierno"
    const val TODO_ANIO = "Todo el año"

    val temporadas = listOf(VERANO, INVIERNO, TODO_ANIO)

    // Paso 13 · Qué temporada toca según la temperatura.
    // Devuelve null en entretiempo (entre 15 y 22 grados): solo vale la
    // ropa de "Todo el año".
    fun temporadaPara(temperatura: Double): String? = when {
        temperatura < 15 -> INVIERNO
        temperatura > 22 -> VERANO
        else -> null
    }
}
