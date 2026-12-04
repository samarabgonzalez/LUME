package com.samara.lume

import android.app.Application
import com.samara.lume.data.local.AppDatabase
import com.samara.lume.data.remote.RetrofitClient
import com.samara.lume.data.repository.PrendaRepository
import com.samara.lume.data.repository.TiempoRepository

/*
  CLASE APPLICATION

  Android la crea una sola vez, antes que cualquier Activity, y vive mientras
  vive el proceso de la app. Es el sitio ideal para crear lo que se comparte
  en toda la aplicación (base de datos y repositorio), porque así no se vuelve
  a crear al girar el móvil, como pasaría si lo creáramos en MainActivity.

  "by lazy" retrasa la creación hasta el primer acceso y guarda el resultado
  para los accesos siguientes.

  Cadena de creación:  AppDatabase  ->  prendaDao()  ->  PrendaRepository

  ¡No olvidar! Hay que registrarla en AndroidManifest.xml con
  android:name=".LumeApplication".
*/
class LumeApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { PrendaRepository(database.prendaDao()) }

    // Paso 13: el repositorio del tiempo. Su fuente no es Room sino
    // internet, pero se crea igual: una sola vez y solo cuando se usa.
    val tiempoRepository by lazy { TiempoRepository(RetrofitClient.api) }
}
