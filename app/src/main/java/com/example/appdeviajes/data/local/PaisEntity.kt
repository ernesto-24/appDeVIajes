package com.example.appdeviajes.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.appdeviajes.data.model.Moneda

@Entity(tableName = "paises")
data class PaisEntity(
    @PrimaryKey val codigoIso2: String,
    val nombre: String,
    val codigoIso3: String?,
    val capital: String?,
    val idiomas: List<String>,
    val monedas: List<Moneda>,
    // Momento en que el usuario lo eligió como destino. Es null si solo se consultó
    // por otro motivo (por ejemplo, para saber la moneda del país de origen).
    val buscadoEn: Long? = null
)
