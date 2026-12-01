package com.example.appdeviajes.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

// Si cambia una columna, hay que subir la versión de la base y agregar otra migración.
@Entity(tableName = "borradores")
data class BorradorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val codigoPaisDestino: String,
    val nombrePaisDestino: String,
    // Monto en la moneda de origen.
    val presupuesto: Double,
    val monedaOrigen: String,
    val monedaDestino: String,
    // Es null si el presupuesto todavía no se convirtió.
    val montoDestino: Double?,
    // Nombre de un TipoFechaViaje. Es null si aún no eligió cuándo viajar.
    val tipoFecha: String?,
    val fechaInicio: LocalDate?,
    val fechaFin: LocalDate?,
    val descripcionFecha: String?,
    val creadoEn: Long,
    val actualizadoEn: Long
)
