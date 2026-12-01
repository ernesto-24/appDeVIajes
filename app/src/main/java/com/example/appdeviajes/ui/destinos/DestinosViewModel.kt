package com.example.appdeviajes.ui.destinos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdeviajes.data.model.Destino
import com.example.appdeviajes.data.repository.ViajeRepository
import com.example.appdeviajes.ui.comun.mensajeParaUsuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer

data class DestinosUiState(
    val consulta: String = "",
    val recientes: List<Destino> = emptyList(),
    val sugerencias: List<Destino> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null
)

// Lo que el ViewModel maneja por su cuenta: el texto buscado y la lista local de países.
private data class EstadoBusqueda(
    val consulta: String = "",
    val todos: List<Destino> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null
)

class DestinosViewModel(private val repositorio: ViajeRepository) : ViewModel() {

    private val _busqueda = MutableStateFlow(EstadoBusqueda())

    // Los recientes vienen de Room; se combinan con la búsqueda.
    val uiState: StateFlow<DestinosUiState> =
        combine(_busqueda, repositorio.observarRecientes()) { busqueda, recientes ->
            DestinosUiState(
                consulta = busqueda.consulta,
                recientes = recientes,
                sugerencias = filtrar(busqueda.todos, busqueda.consulta),
                cargando = busqueda.cargando,
                error = busqueda.error
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DestinosUiState()
        )

    init {
        cargarDestinos()
    }

    fun cargarDestinos() {
        _busqueda.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val todos = repositorio.obtenerDestinos()
                _busqueda.update { it.copy(cargando = false, todos = todos) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _busqueda.update { it.copy(cargando = false, error = e.mensajeParaUsuario()) }
            }
        }
    }

    fun buscar(consulta: String) {
        _busqueda.update { it.copy(consulta = consulta) }
    }

    fun limpiarBusqueda() {
        _busqueda.update { it.copy(consulta = "") }
    }

    private fun filtrar(todos: List<Destino>, consulta: String): List<Destino> {
        val buscado = normalizar(consulta)
        if (buscado.isEmpty()) return emptyList()
        return todos.filter { normalizar(it.nombre).contains(buscado) }
    }

    private fun normalizar(texto: String): String =
        Normalizer.normalize(texto.trim().lowercase(), Normalizer.Form.NFD)
            .replace(DIACRITICOS, "")

    private companion object {
        val DIACRITICOS = Regex("\\p{Mn}+")
    }
}
