package com.example.appdeviajes.data.model

import java.time.LocalDate

// Con id = 0 es un borrador nuevo. El repositorio pone creadoEn y actualizadoEn al guardarlo.
data class BorradorViaje(
    val id: Long = 0,
    val codigoPaisDestino: String,
    val nombrePaisDestino: String,
    val presupuesto: Double,
    val monedaOrigen: String,
    val monedaDestino: String,
    val montoDestino: Double? = null,
    val tipoFecha: TipoFechaViaje? = null,
    val fechaInicio: LocalDate? = null,
    val fechaFin: LocalDate? = null,
    val descripcionFecha: String? = null,
    val creadoEn: Long = 0,
    val actualizadoEn: Long = 0
)

// En Room se guarda el nombre: si se renombra un valor, los borradores viejos pierden su tipo.
enum class TipoFechaViaje {
    FERIADO,
    FIN_DE_SEMANA_LARGO
}
