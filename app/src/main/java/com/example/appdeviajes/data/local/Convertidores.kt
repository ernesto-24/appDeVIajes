package com.example.appdeviajes.data.local

import androidx.room.TypeConverter
import com.example.appdeviajes.data.model.Feriado
import com.example.appdeviajes.data.model.FinDeSemanaLargo
import com.example.appdeviajes.data.model.Moneda
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.TypeAdapter
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import java.time.Instant
import java.time.LocalDate

// Room solo guarda tipos simples (texto, números). Estas funciones convierten
// las listas y mapas a texto JSON, los Instant a números y los LocalDate a texto
// ("2026-12-25"), para guardarlos en una columna.
class Convertidores {

    @TypeConverter
    fun desdeInstant(valor: Instant?): Long? = valor?.toEpochMilli()

    @TypeConverter
    fun aInstant(valor: Long?): Instant? = valor?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun desdeFecha(valor: LocalDate?): String? = valor?.toString()

    @TypeConverter
    fun aFecha(valor: String?): LocalDate? = valor?.let(LocalDate::parse)

    @TypeConverter
    fun desdeTextos(valor: List<String>): String = gson.toJson(valor)

    @TypeConverter
    fun aTextos(json: String): List<String> = gson.fromJson(json, TIPO_TEXTOS)

    @TypeConverter
    fun desdeMonedas(valor: List<Moneda>): String = gson.toJson(valor)

    @TypeConverter
    fun aMonedas(json: String): List<Moneda> = gson.fromJson(json, TIPO_MONEDAS)

    @TypeConverter
    fun desdeTasas(valor: Map<String, Double>): String = gson.toJson(valor)

    @TypeConverter
    fun aTasas(json: String): Map<String, Double> = gson.fromJson(json, TIPO_TASAS)

    @TypeConverter
    fun desdeFeriados(valor: List<Feriado>): String = gson.toJson(valor)

    @TypeConverter
    fun aFeriados(json: String): List<Feriado> = gson.fromJson(json, TIPO_FERIADOS)

    @TypeConverter
    fun desdeFinesDeSemanaLargos(valor: List<FinDeSemanaLargo>): String = gson.toJson(valor)

    @TypeConverter
    fun aFinesDeSemanaLargos(json: String): List<FinDeSemanaLargo> = gson.fromJson(json, TIPO_FINES_LARGOS)

    private companion object {
        // Gson no sabe convertir LocalDate: se guarda como texto "2026-12-25".
        val adaptadorFecha = object : TypeAdapter<LocalDate>() {
            override fun write(salida: JsonWriter, valor: LocalDate) {
                salida.value(valor.toString())
            }

            override fun read(entrada: JsonReader): LocalDate = LocalDate.parse(entrada.nextString())
        }.nullSafe()

        val gson: Gson = GsonBuilder()
            .registerTypeAdapter(LocalDate::class.java, adaptadorFecha)
            .create()

        val TIPO_TEXTOS = object : TypeToken<List<String>>() {}.type
        val TIPO_MONEDAS = object : TypeToken<List<Moneda>>() {}.type
        val TIPO_TASAS = object : TypeToken<Map<String, Double>>() {}.type
        val TIPO_FERIADOS = object : TypeToken<List<Feriado>>() {}.type
        val TIPO_FINES_LARGOS = object : TypeToken<List<FinDeSemanaLargo>>() {}.type
    }
}
