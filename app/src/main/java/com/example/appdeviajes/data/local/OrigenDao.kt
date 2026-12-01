package com.example.appdeviajes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface OrigenDao {

    @Query("SELECT * FROM origen WHERE id = ${OrigenEntity.ID_UNICO}")
    suspend fun obtener(): OrigenEntity?

    // Siempre usa el mismo id, así que REPLACE deja solo el último origen.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(origen: OrigenEntity)
}
