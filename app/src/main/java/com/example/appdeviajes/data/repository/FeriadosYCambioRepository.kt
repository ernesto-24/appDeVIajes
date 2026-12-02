package com.example.appdeviajes.data.repository

import com.example.appdeviajes.data.model.FeriadosYCambio
import com.example.appdeviajes.data.model.toDomain
import com.example.appdeviajes.data.remote.RetrofitClient
import com.example.appdeviajes.data.remote.exchangerate.ExchangeRateApiService
import com.example.appdeviajes.data.remote.publicholiday.PublicHolidayApiService
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class FeriadosYCambioRepository(
    private val publicHolidayApi: PublicHolidayApiService =
        RetrofitClient.createService(PublicHolidayApiService.BASE_URL),
    private val exchangeRateApi: ExchangeRateApiService =
        RetrofitClient.createService(ExchangeRateApiService.BASE_URL)
) {

    suspend fun obtenerFeriadosYCambio(
        codigoPais: String,
        anio: Int,
        monedaBase: String
    ): FeriadosYCambio = coroutineScope {
        val codigo = codigoPais.uppercase()
        val feriados = async { publicHolidayApi.getPublicHolidays(anio, codigo).map { it.toDomain() } }
        val finesLargos = async { publicHolidayApi.getLongWeekends(anio, codigo).map { it.toDomain() } }
        val tasa = async { exchangeRateApi.getLatestRates(monedaBase.uppercase()).toDomain() }
        FeriadosYCambio(
            codigoPais = codigo,
            anio = anio,
            feriados = feriados.await().sortedBy { it.fecha },
            finesDeSemanaLargos = finesLargos.await().sortedBy { it.fechaInicio },
            tasaDeCambio = tasa.await()
        )
    }
}
