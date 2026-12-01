package com.example.appdeviajes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PaisEntity::class,
        TasaCambioEntity::class,
        CalendarioFeriadosEntity::class,
        OrigenEntity::class,
        BorradorEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Convertidores::class)
abstract class ViajaloVosDatabase : RoomDatabase() {

    abstract fun paisDao(): PaisDao
    abstract fun tasaCambioDao(): TasaCambioDao
    abstract fun calendarioFeriadosDao(): CalendarioFeriadosDao
    abstract fun origenDao(): OrigenDao
    abstract fun borradorDao(): BorradorDao

    companion object {
        // Agrega la tabla de borradores sin borrar lo ya guardado. Las columnas deben
        // coincidir exactamente con BorradorEntity o Room falla al abrir la base.
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `borradores` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `codigoPaisDestino` TEXT NOT NULL,
                        `nombrePaisDestino` TEXT NOT NULL,
                        `presupuesto` REAL NOT NULL,
                        `monedaOrigen` TEXT NOT NULL,
                        `monedaDestino` TEXT NOT NULL,
                        `montoDestino` REAL,
                        `tipoFecha` TEXT,
                        `fechaInicio` TEXT,
                        `fechaFin` TEXT,
                        `descripcionFecha` TEXT,
                        `creadoEn` INTEGER NOT NULL,
                        `actualizadoEn` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instancia: ViajaloVosDatabase? = null

        // Singleton: una sola instancia de la base de datos en toda la app.
        fun obtener(context: Context): ViajaloVosDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    ViajaloVosDatabase::class.java,
                    "viajalovos.db"
                ).addMigrations(MIGRACION_1_2).build().also { instancia = it }
            }
    }
}
