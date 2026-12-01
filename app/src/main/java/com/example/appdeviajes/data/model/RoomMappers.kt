package com.example.appdeviajes.data.model

import com.example.appdeviajes.data.local.BorradorEntity
import com.example.appdeviajes.data.local.CalendarioFeriadosEntity
import com.example.appdeviajes.data.local.OrigenEntity
import com.example.appdeviajes.data.local.PaisEntity
import com.example.appdeviajes.data.local.TasaCambioEntity

fun PaisEntity.toDomain(): Pais = Pais(
    nombre = nombre,
    codigoIso2 = codigoIso2,
    codigoIso3 = codigoIso3,
    capital = capital,
    idiomas = idiomas,
    monedas = monedas
)

fun Pais.toEntity(): PaisEntity = PaisEntity(
    codigoIso2 = codigoIso2.uppercase(),
    nombre = nombre,
    codigoIso3 = codigoIso3,
    capital = capital,
    idiomas = idiomas,
    monedas = monedas
)

fun TasaCambioEntity.toDomain(): TasaDeCambio = TasaDeCambio(
    monedaBase = monedaBase,
    tasas = tasas,
    ultimaActualizacion = ultimaActualizacion,
    proximaActualizacion = proximaActualizacion
)

fun TasaDeCambio.toEntity(): TasaCambioEntity = TasaCambioEntity(
    monedaBase = monedaBase.uppercase(),
    tasas = tasas,
    ultimaActualizacion = ultimaActualizacion,
    proximaActualizacion = proximaActualizacion
)

fun CalendarioFeriadosEntity.toDomain(): CalendarioFeriados = CalendarioFeriados(
    codigoPais = codigoPais,
    anio = anio,
    feriados = feriados,
    finesDeSemanaLargos = finesDeSemanaLargos
)

fun CalendarioFeriados.toEntity(): CalendarioFeriadosEntity = CalendarioFeriadosEntity(
    codigoPais = codigoPais.uppercase(),
    anio = anio,
    feriados = feriados,
    finesDeSemanaLargos = finesDeSemanaLargos
)

fun OrigenEntity.toDomain(): OrigenViaje = OrigenViaje(
    codigoPais = codigoPais,
    nombrePais = nombrePais,
    ciudad = ciudad,
    moneda = Moneda(codigo = monedaCodigo, nombre = monedaNombre, simbolo = monedaSimbolo)
)

fun OrigenViaje.toEntity(): OrigenEntity = OrigenEntity(
    codigoPais = codigoPais.uppercase(),
    nombrePais = nombrePais,
    ciudad = ciudad,
    monedaCodigo = moneda.codigo,
    monedaNombre = moneda.nombre,
    monedaSimbolo = moneda.simbolo
)

fun BorradorEntity.toDomain(): BorradorViaje = BorradorViaje(
    id = id,
    codigoPaisDestino = codigoPaisDestino,
    nombrePaisDestino = nombrePaisDestino,
    presupuesto = presupuesto,
    monedaOrigen = monedaOrigen,
    monedaDestino = monedaDestino,
    montoDestino = montoDestino,
    // Un valor desconocido queda como null en vez de lanzar un error.
    tipoFecha = TipoFechaViaje.entries.find { it.name == tipoFecha },
    fechaInicio = fechaInicio,
    fechaFin = fechaFin,
    descripcionFecha = descripcionFecha,
    creadoEn = creadoEn,
    actualizadoEn = actualizadoEn
)

fun BorradorViaje.toEntity(): BorradorEntity = BorradorEntity(
    id = id,
    codigoPaisDestino = codigoPaisDestino.uppercase(),
    nombrePaisDestino = nombrePaisDestino,
    presupuesto = presupuesto,
    monedaOrigen = monedaOrigen.uppercase(),
    monedaDestino = monedaDestino.uppercase(),
    montoDestino = montoDestino,
    tipoFecha = tipoFecha?.name,
    fechaInicio = fechaInicio,
    fechaFin = fechaFin,
    descripcionFecha = descripcionFecha,
    creadoEn = creadoEn,
    actualizadoEn = actualizadoEn
)
