package com.example.appdeviajes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PaisDao {

    @Query("SELECT * FROM paises WHERE buscadoEn IS NOT NULL ORDER BY buscadoEn DESC")
    fun observarRecientes(): Flow<List<PaisEntity>>

    @Query("SELECT * FROM paises WHERE codigoIso2 = :codigo")
    suspend fun obtenerPorCodigo(codigo: String): PaisEntity?

    // IGNORE y no REPLACE: si el país ya estaba guardado, no se pisa su buscadoEn.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(pais: PaisEntity)

    @Query("UPDATE paises SET buscadoEn = :momento WHERE codigoIso2 = :codigo")
    suspend fun marcarBuscado(codigo: String, momento: Long)
}
