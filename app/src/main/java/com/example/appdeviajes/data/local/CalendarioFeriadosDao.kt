package com.example.appdeviajes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CalendarioFeriadosDao {

    @Query("SELECT * FROM calendarios_feriados WHERE codigoPais = :codigoPais AND anio = :anio")
    suspend fun obtener(codigoPais: String, anio: Int): CalendarioFeriadosEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(calendario: CalendarioFeriadosEntity)
}
