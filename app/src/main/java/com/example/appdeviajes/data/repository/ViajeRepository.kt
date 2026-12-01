package com.example.appdeviajes.data.repository

import com.example.appdeviajes.BuildConfig
import com.example.appdeviajes.data.local.BorradorDao
import com.example.appdeviajes.data.local.CalendarioFeriadosDao
import com.example.appdeviajes.data.local.OrigenDao
import com.example.appdeviajes.data.local.PaisDao
import com.example.appdeviajes.data.local.TasaCambioDao
import com.example.appdeviajes.data.model.BorradorViaje
import com.example.appdeviajes.data.model.CalendarioFeriados
import com.example.appdeviajes.data.model.ConversionPresupuesto
import com.example.appdeviajes.data.model.Destino
import com.example.appdeviajes.data.model.DetalleDestino
import com.example.appdeviajes.data.model.Feriado
import com.example.appdeviajes.data.model.FinDeSemanaLargo
import com.example.appdeviajes.data.model.Moneda
import com.example.appdeviajes.data.model.OrigenViaje
import com.example.appdeviajes.data.model.Pais
import com.example.appdeviajes.data.model.TasaDeCambio
import com.example.appdeviajes.data.model.UbicacionUsuario
import com.example.appdeviajes.data.model.toDomain
import com.example.appdeviajes.data.model.toEntity
import com.example.appdeviajes.data.remote.RetrofitClient
import com.example.appdeviajes.data.remote.exchangerate.ExchangeRateApiService
import com.example.appdeviajes.data.remote.ipgeolocation.IpGeolocationApiService
import com.example.appdeviajes.data.remote.publicholiday.PublicHolidayApiService
import com.example.appdeviajes.data.remote.restcountries.RestCountriesApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.text.Collator
import java.time.Instant
import java.util.Locale

class ViajeRepository(
    private val publicHolidayApi: PublicHolidayApiService =
        RetrofitClient.createService(PublicHolidayApiService.BASE_URL),
    private val restCountriesApi: RestCountriesApiService =
        RetrofitClient.createService(RestCountriesApiService.BASE_URL),
    private val exchangeRateApi: ExchangeRateApiService =
        RetrofitClient.createService(ExchangeRateApiService.BASE_URL),
    private val ipGeolocationApi: IpGeolocationApiService =
        RetrofitClient.createService(IpGeolocationApiService.BASE_URL),
    private val paisDao: PaisDao,
    private val tasaCambioDao: TasaCambioDao,
    private val calendarioFeriadosDao: CalendarioFeriadosDao,
    private val origenDao: OrigenDao,
    private val borradorDao: BorradorDao,
    private val restCountriesApiKey: String = BuildConfig.RESTCOUNTRIES_API_KEY
) {

    private val mutexOrigen = Mutex()

    @Volatile
    private var origenGuardado: OrigenViaje? = null

    suspend fun obtenerFeriados(codigoPais: String, anio: Int): List<Feriado> =
        publicHolidayApi.getPublicHolidays(anio, codigoPais.uppercase()).map { it.toDomain() }

    suspend fun obtenerFinesDeSemanaLargos(codigoPais: String, anio: Int): List<FinDeSemanaLargo> =
        publicHolidayApi.getLongWeekends(anio, codigoPais.uppercase()).map { it.toDomain() }

    // Los feriados de un año no cambian: si ya están en Room, no se vuelven a pedir.
    suspend fun obtenerCalendarioFeriados(codigoPais: String, anio: Int): CalendarioFeriados? {
        val codigo = codigoPais.uppercase()
        calendarioFeriadosDao.obtener(codigo, anio)?.let { return it.toDomain() }
        val calendario = descargarCalendarioFeriados(codigo, anio) ?: return null
        calendarioFeriadosDao.guardar(calendario.toEntity())
        return calendario
    }

    private suspend fun descargarCalendarioFeriados(codigoPais: String, anio: Int): CalendarioFeriados? =
        coroutineScope {
            val feriados = async { nullSiNoHayDatos { obtenerFeriados(codigoPais, anio) } }
            val finesLargos = async { nullSiNoHayDatos { obtenerFinesDeSemanaLargos(codigoPais, anio) } }
            val listaFeriados = feriados.await()
            if (listaFeriados.isNullOrEmpty()) {
                finesLargos.cancel()
                null
            } else {
                CalendarioFeriados(
                    codigoPais = codigoPais.uppercase(),
                    anio = anio,
                    feriados = listaFeriados.sortedBy { it.fecha },
                    finesDeSemanaLargos = finesLargos.await().orEmpty().sortedBy { it.fechaInicio }
                )
            }
        }

    // Los datos de un país casi no cambian, así que no vencen. Guardarlo no lo marca como buscado.
    suspend fun obtenerPais(codigoPais: String): Pais {
        val codigo = codigoPais.uppercase()
        paisDao.obtenerPorCodigo(codigo)?.let { return it.toDomain() }
        check(restCountriesApiKey.isNotBlank()) { "Falta RESTCOUNTRIES_API_KEY en local.properties" }
        val pais = restCountriesApi.getCountryByCode(codigo, "Bearer $restCountriesApiKey")
            .data?.objects?.firstOrNull()?.toDomain()
            ?: throw NoSuchElementException("No se encontró el país con código $codigoPais")
        paisDao.insertar(pais.toEntity())
        return pais
    }

    suspend fun obtenerMoneda(codigoPais: String): String = monedaPrincipal(codigoPais).codigo

    suspend fun obtenerDestinos(): List<Destino> = withContext(Dispatchers.Default) {
        val orden = Collator.getInstance(ESPANOL)
        Locale.getISOCountries()
            .map { Destino(codigoPais = it, nombre = nombreEnEspanol(it), urlBandera = urlBandera(it)) }
            .sortedWith(compareBy(orden) { it.nombre })
    }

    fun observarRecientes(): Flow<List<Destino>> =
        paisDao.observarRecientes().map { paises ->
            paises.map {
                Destino(
                    codigoPais = it.codigoIso2,
                    nombre = nombreEnEspanol(it.codigoIso2).ifBlank { it.nombre },
                    urlBandera = urlBandera(it.codigoIso2)
                )
            }
        }

    suspend fun obtenerDetalleDestino(codigoPais: String): DetalleDestino {
        val pais = obtenerPais(codigoPais)
        // Elegido como destino: sube al primer lugar de recientes.
        paisDao.marcarBuscado(pais.codigoIso2.uppercase(), System.currentTimeMillis())
        return DetalleDestino(
            nombre = nombreEnEspanol(pais.codigoIso2).ifBlank { pais.nombre },
            urlBandera = urlBandera(pais.codigoIso2),
            pais = pais
        )
    }

    // Primero se intenta detectar; sin conexión se usa el último guardado (sin memorizarlo).
    suspend fun obtenerOrigen(): OrigenViaje {
        origenGuardado?.let { return it }
        return mutexOrigen.withLock {
            origenGuardado ?: try {
                detectarOrigen().also {
                    origenDao.guardar(it.toEntity())
                    origenGuardado = it
                }
            } catch (e: IOException) {
                origenDao.obtener()?.toDomain() ?: throw e
            } catch (e: HttpException) {
                origenDao.obtener()?.toDomain() ?: throw e
            }
        }
    }

    private suspend fun detectarOrigen(): OrigenViaje {
        val ubicacion = obtenerUbicacionUsuario()
        val moneda = monedaPrincipal(ubicacion.codigoPais)
        return OrigenViaje(
            codigoPais = ubicacion.codigoPais.uppercase(),
            nombrePais = nombreEnEspanol(ubicacion.codigoPais).ifBlank { ubicacion.nombrePais.orEmpty() },
            ciudad = ubicacion.ciudad,
            moneda = moneda
        )
    }

    // Room mientras no venza; si venció, la API; sin conexión, la copia vieja marcada.
    suspend fun obtenerTasas(monedaBase: String): TasaDeCambio {
        val codigo = monedaBase.uppercase()
        val guardada = tasaCambioDao.obtener(codigo)?.toDomain()
        val proxima = guardada?.proximaActualizacion
        if (guardada != null && proxima != null && Instant.now().isBefore(proxima)) {
            return guardada
        }
        return try {
            exchangeRateApi.getLatestRates(codigo).toDomain()
                .also { tasaCambioDao.guardar(it.toEntity()) }
        } catch (e: IOException) {
            guardada?.copy(desactualizada = true) ?: throw e
        } catch (e: HttpException) {
            guardada?.copy(desactualizada = true) ?: throw e
        }
    }

    suspend fun convertir(monto: Double, desde: String, hacia: String): Double {
        val tasaDeCambio = obtenerTasas(desde)
        val tasa = tasaDeCambio.tasas[hacia.uppercase()]
            ?: throw IllegalArgumentException("Moneda no soportada: $hacia")
        return monto * tasa
    }

    suspend fun convertirPresupuesto(monto: Double, codigoPaisDestino: String): ConversionPresupuesto {
        val origen = obtenerOrigen()
        val monedaDestino = monedaPrincipal(codigoPaisDestino)
        val tasaDeCambio = obtenerTasas(origen.moneda.codigo)
        val tasa = tasaDeCambio.tasas[monedaDestino.codigo.uppercase()]
            ?: throw IllegalArgumentException(
                "Exchange Rate no tiene tasa de ${origen.moneda.codigo} a ${monedaDestino.codigo}"
            )
        return ConversionPresupuesto(
            montoOrigen = monto,
            monedaOrigen = origen.moneda,
            montoDestino = monto * tasa,
            monedaDestino = monedaDestino,
            tasa = tasa,
            fechaTasa = tasaDeCambio.ultimaActualizacion,
            tasaDesactualizada = tasaDeCambio.desactualizada
        )
    }

    fun observarBorradores(): Flow<List<BorradorViaje>> =
        borradorDao.observarTodos().map { borradores -> borradores.map { it.toDomain() } }

    fun observarBorrador(id: Long): Flow<BorradorViaje?> =
        borradorDao.observarPorId(id).map { it?.toDomain() }

    // Con id = 0 crea un borrador; si no, actualiza el existente y devuelve su mismo id.
    // Para editar hay que usar copy() sobre el borrador leído, así se conserva su creadoEn.
    suspend fun guardarBorrador(borrador: BorradorViaje): Long {
        val ahora = System.currentTimeMillis()
        if (borrador.id == 0L) {
            return borradorDao.insertar(borrador.copy(creadoEn = ahora, actualizadoEn = ahora).toEntity())
        }
        val filas = borradorDao.actualizar(borrador.copy(actualizadoEn = ahora).toEntity())
        if (filas == 0) throw NoSuchElementException("No se encontró el borrador con id ${borrador.id}")
        return borrador.id
    }

    suspend fun eliminarBorrador(id: Long) = borradorDao.eliminarPorId(id)

    suspend fun obtenerUbicacionUsuario(): UbicacionUsuario =
        ipGeolocationApi.getCurrentLocation().toDomain()

    suspend fun obtenerUbicacionPorIp(ip: String): UbicacionUsuario =
        ipGeolocationApi.getLocationByIp(ip).toDomain()

    private suspend fun monedaPrincipal(codigoPais: String): Moneda =
        obtenerPais(codigoPais).monedas.firstOrNull()
            ?: throw NoSuchElementException("El país $codigoPais no tiene moneda registrada")

    private suspend fun <T> nullSiNoHayDatos(consulta: suspend () -> List<T>): List<T>? =
        try {
            consulta()
        } catch (e: HttpException) {
            if (e.code() == 404) null else throw e
        } catch (e: NullPointerException) {
            null
        }

    private fun nombreEnEspanol(codigoPais: String): String =
        runCatching {
            Locale.Builder().setRegion(codigoPais.uppercase()).build().getDisplayCountry(ESPANOL)
        }.getOrDefault("")

    private fun urlBandera(codigoPais: String): String =
        "https://flagcdn.com/w160/${codigoPais.lowercase()}.png"

    private companion object {
        val ESPANOL: Locale = Locale.forLanguageTag("es")
    }
}
