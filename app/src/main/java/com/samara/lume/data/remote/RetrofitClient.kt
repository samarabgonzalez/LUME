package com.samara.lume.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/*
  CLIENTE RETROFIT (data/remote)

  "object" = una sola instancia en toda la app (Singleton). Es la misma idea
  que AppDatabase.getDatabase() del paso 4, pero escrita de forma más corta.

  "by lazy": Retrofit se construye la primera vez que alguien usa "api".
*/
object RetrofitClient {

    // Dirección común a todas las peticiones. Tiene que acabar en "/".
    private const val BASE_URL = "https://api.open-meteo.com/"

    // "by lazy": se crea la primera vez que se usa y se reutiliza después.
    val api: OpenMeteoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> Kotlin con Gson
            .build()
            .create(OpenMeteoApi::class.java)
    }
}
