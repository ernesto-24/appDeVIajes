# Cómo agregar una API nueva a viajaloVos

Es el mismo camino que siguen las cuatro APIs actuales, recorrido de abajo hacia arriba:

```
JSON → DTO → ApiService → Model → Mapper → Repository → ViewModel → Screen
```

Como ejemplo se usa **Advice Slip** (`https://api.adviceslip.com/advice`), una API gratis y sin key que devuelve una frase al azar:

```json
{ "slip": { "id": 117, "advice": "Never pay for a printed copy of a ticket." } }
```

## Paso 0: Mirar el JSON

Antes de escribir código, abrir la URL en el navegador y fijarse en la forma exacta de la respuesta. El DTO depende de eso.

## Paso 1: DTO (`data/remote/consejo/ConsejoDtos.kt`)

Copia la forma del JSON. Como acá el JSON trae un objeto adentro de otro, se necesitan dos clases:

```kotlin
data class ConsejoRespuestaDto(
    @SerializedName("slip") val slip: SlipDto?
)

data class SlipDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("advice") val advice: String?
)
```
## Paso 2: ApiService (`data/remote/consejo/ConsejoApiService.kt`)

```kotlin
interface ConsejoApiService {
    @GET("advice")
    suspend fun getConsejo(): ConsejoRespuestaDto

    companion object {
        const val BASE_URL = "https://api.adviceslip.com/"  // tiene que terminar en "/"
    }
}
```

## Paso 3: Model (`data/model/Consejo.kt`)

Solo lo que la app necesita:

```kotlin
data class Consejo(val texto: String)
```

## Paso 4: Mapper (`data/model/ConsejoMappers.kt`)

```kotlin
fun ConsejoRespuestaDto.toDomain(): Consejo {
    val texto = slip?.advice
        ?: throw IllegalArgumentException("La API de consejos no devolvió texto")
    return Consejo(texto = texto)
}
```

## Paso 5: Repository (`data/repository/ViajeRepository.kt`)

Agregar el servicio al constructor, igual que los otros cuatro, y un método:

```kotlin
class ViajeRepository(
    ...,
    private val consejoApi: ConsejoApiService =
        RetrofitClient.createService(ConsejoApiService.BASE_URL),
    private val restCountriesApiKey: String = ...
) {
    suspend fun obtenerConsejo(): Consejo = consejoApi.getConsejo().toDomain()
}
```

## Paso 6: ViewModel (`ui/inicio/InicioViewModel.kt`)

Conviene darle un **estado aparte**. Así, si esta API falla, la pantalla de origen sigue funcionando normal:

```kotlin
private val _consejo = MutableStateFlow<String?>(null)
val consejo: StateFlow<String?> = _consejo.asStateFlow()

init {
    detectarOrigen()
    cargarConsejo()
}

private fun cargarConsejo() {
    viewModelScope.launch {
        _consejo.value = try {
            repositorio.obtenerConsejo().texto
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null  // si falla, simplemente no se muestra
        }
    }
}
```

## Paso 7: Pantalla (`ui/inicio/InicioScreen.kt`)

```kotlin
val consejo by viewModel.consejo.collectAsState()
...
consejo?.let { Text(text = it, style = MaterialTheme.typography.bodyMedium) }
```

## Lo que no hay que tocar

- **`ViajaloVosViewModelFactory`**: el ViewModel ya recibe el repositorio, y el servicio nuevo entra por el valor por defecto del constructor.
- **`AndroidManifest.xml`**: el permiso `INTERNET` ya está.
- **Gradle**: Retrofit y Gson ya están instalados.

## Si la API pide una key

Se hace lo mismo que con RestCountries: poner la key en `local.properties`, exponerla con `buildConfigField` en `build.gradle.kts` y pasarla al Repository por el constructor. Según cómo la pida la API, se manda como `@Header` o como `@Query` en el ApiService.

## Al final

Agregar la API nueva a `ARQUITECTURA.md`, porque el enunciado pide documentar las APIs.
