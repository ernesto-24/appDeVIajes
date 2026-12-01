package com.example.appdeviajes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TasaCambioDao {

    @Query("SELECT * FROM tasas_cambio WHERE monedaBase = :monedaBase")
    suspend fun obtener(monedaBase: String): TasaCambioEntity?

    // REPLACE: una tasa nueva reemplaza a la anterior de la misma moneda.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(tasa: TasaCambioEntity)
}
