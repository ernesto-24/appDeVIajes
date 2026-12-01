package com.example.appdeviajes.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla de una sola fila: guarda el último origen detectado por IP.
@Entity(tableName = "origen")
data class OrigenEntity(
    @PrimaryKey val id: Int = ID_UNICO,
    val codigoPais: String,
    val nombrePais: String,
    val ciudad: String?,
    val monedaCodigo: String,
    val monedaNombre: String?,
    val monedaSimbolo: String?
) {
    companion object {
        const val ID_UNICO = 1
    }
}
