package com.example.appdeviajes.data.model

import java.time.Instant

data class TasaDeCambio(
    val monedaBase: String,
    val tasas: Map<String, Double>,
    val ultimaActualizacion: Instant?,
    val proximaActualizacion: Instant?,
    // No se guarda en Room: indica que se usó una copia vieja porque la API falló.
    val desactualizada: Boolean = false
)
