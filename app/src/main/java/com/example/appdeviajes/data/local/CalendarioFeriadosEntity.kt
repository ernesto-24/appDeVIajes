package com.example.appdeviajes.data.local

import androidx.room.Entity
import com.example.appdeviajes.data.model.Feriado
import com.example.appdeviajes.data.model.FinDeSemanaLargo

// La clave es el par país + año: cada país tiene un calendario distinto por año.
@Entity(tableName = "calendarios_feriados", primaryKeys = ["codigoPais", "anio"])
data class CalendarioFeriadosEntity(
    val codigoPais: String,
    val anio: Int,
    val feriados: List<Feriado>,
    val finesDeSemanaLargos: List<FinDeSemanaLargo>
)
