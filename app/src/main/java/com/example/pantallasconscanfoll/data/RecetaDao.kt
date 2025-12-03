package com.example.pantallasconscanfoll.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaDao {
    @Query("SELECT * from recetas ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<Receta>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(receta: Receta)

    @Delete suspend fun eliminar(receta: Receta)
}