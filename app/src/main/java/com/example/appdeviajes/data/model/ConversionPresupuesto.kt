package com.example.appdeviajes.data.model

import java.time.Instant

data class ConversionPresupuesto(
    val montoOrigen: Double,
    val monedaOrigen: Moneda,
    val montoDestino: Double,
    val monedaDestino: Moneda,
    val tasa: Double,
    val fechaTasa: Instant?,
    val tasaDesactualizada: Boolean = false
)
