package com.example.myapplicationplay.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "juegos")
data class Juego(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val categoria: String = "Acción",
    val enCarrito: Boolean = false,
    val comprado: Boolean = false,
    val cantidad: Int = 1,
    val imagenResId: Int,
    val imagenUri: String? = null
)