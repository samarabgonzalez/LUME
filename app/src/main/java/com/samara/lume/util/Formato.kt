package com.samara.lume.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
  UTILIDADES · FORMATO

  Room guarda la fecha de alta como 1794960000000 (milisegundos); el usuario
  tiene que ver "12/11/2026". Esta función hace la traducción.
  No es @Composable: es una función normal de Kotlin.
*/

private val es = Locale.forLanguageTag("es-ES")

// 1794960000000 -> "12/11/2026"
fun formatearFecha(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", es).format(Date(millis))
