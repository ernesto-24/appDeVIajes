package com.example.appdeviajes

import android.app.Application
import com.example.appdeviajes.data.local.ViajaloVosDatabase
import com.example.appdeviajes.data.repository.ViajeRepository

class ViajaloVosApp : Application() {
    val baseDeDatos: ViajaloVosDatabase by lazy { ViajaloVosDatabase.obtener(this) }
    val repositorio: ViajeRepository by lazy {
        ViajeRepository(
            paisDao = baseDeDatos.paisDao(),
            tasaCambioDao = baseDeDatos.tasaCambioDao(),
            calendarioFeriadosDao = baseDeDatos.calendarioFeriadosDao(),
            origenDao = baseDeDatos.origenDao(),
            borradorDao = baseDeDatos.borradorDao()
        )
    }
}
