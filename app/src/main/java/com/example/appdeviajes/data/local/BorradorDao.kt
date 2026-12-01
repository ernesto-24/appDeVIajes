package com.example.appdeviajes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BorradorDao {

    @Query("SELECT * FROM borradores ORDER BY actualizadoEn DESC")
    fun observarTodos(): Flow<List<BorradorEntity>>

    // Emite null si el borrador no existe o se eliminó.
    @Query("SELECT * FROM borradores WHERE id = :id")
    fun observarPorId(id: Long): Flow<BorradorEntity?>

    // Devuelve el id que generó Room.
    @Insert
    suspend fun insertar(borrador: BorradorEntity): Long

    // Devuelve cuántas filas cambió: 0 si el borrador ya no existe.
    @Update
    suspend fun actualizar(borrador: BorradorEntity): Int

    @Query("DELETE FROM borradores WHERE id = :id")
    suspend fun eliminarPorId(id: Long)
}
