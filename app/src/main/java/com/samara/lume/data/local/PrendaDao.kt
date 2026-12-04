package com.samara.lume.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Acciones sobre la base de datos pero sin escribir la implementación
@Dao
interface PrendaDao {

    // Devuelve un Flow porque es como una tubería que detecta los cambios que haces en la lista
    @Query("SELECT * FROM prendas ORDER BY fechaAlta DESC")
    fun obtenerTodas(): Flow<List<PrendaEntity>>

    // Paso 12 (Maestro-Detalle): busca UNA prenda por su clave primaria.
    // - ":id" se enlaza con el parámetro "id" de la función.
    // - Es suspend (y no Flow) porque devuelve un único resultado, una sola vez.
    // - Devuelve PrendaEntity? (nullable): si no existe ninguna fila con
    //   ese id devuelve null, y el ViewModel lo traduce al estado Error.
    @Query("SELECT * FROM prendas WHERE id = :id")
    suspend fun obtenerPorId(id: Int): PrendaEntity?

    @Insert
    suspend fun insertar(prenda: PrendaEntity)

    // Room busca la fila por su clave primaria (id) y actualiza el resto de columnas.
    @Update
    suspend fun actualizar(prenda: PrendaEntity)

    // Borra la fila cuyo id coincide.
    @Delete
    suspend fun eliminar(prenda: PrendaEntity)

}