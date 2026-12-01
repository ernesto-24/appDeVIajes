package com.example.appdeviajes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        PaisEntity::class,
        TasaCambioEntity::class,
        CalendarioFeriadosEntity::class,
        OrigenEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Convertidores::class)
abstract class ViajaloVosDatabase : RoomDatabase() {

    abstract fun paisDao(): PaisDao
    abstract fun tasaCambioDao(): TasaCambioDao
    abstract fun calendarioFeriadosDao(): CalendarioFeriadosDao
    abstract fun origenDao(): OrigenDao

    companion object {
        @Volatile
        private var instancia: ViajaloVosDatabase? = null

        // Singleton: una sola instancia de la base de datos en toda la app.
        fun obtener(context: Context): ViajaloVosDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    ViajaloVosDatabase::class.java,
                    "viajalovos.db"
                ).build().also { instancia = it }
            }
    }
}
