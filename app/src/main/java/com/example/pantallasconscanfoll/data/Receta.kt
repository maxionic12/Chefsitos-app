package com.example.pantallasconscanfoll.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recetas")
data class Receta(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val tiempoPreparacion: String,
    val ingredientes: String,
    val procedimiento: String,
    val descripcion: String = "Receta del usuario"
)