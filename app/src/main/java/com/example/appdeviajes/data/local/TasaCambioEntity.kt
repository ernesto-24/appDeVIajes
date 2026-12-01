package com.example.appdeviajes.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "tasas_cambio")
data class TasaCambioEntity(
    @PrimaryKey val monedaBase: String,
    val tasas: Map<String, Double>,
    val ultimaActualizacion: Instant?,
    val proximaActualizacion: Instant?
)
