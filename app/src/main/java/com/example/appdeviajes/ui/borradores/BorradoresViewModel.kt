package com.example.appdeviajes.ui.borradores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdeviajes.data.model.BorradorViaje
import com.example.appdeviajes.data.repository.ViajeRepository
import com.example.appdeviajes.ui.comun.mensajeParaUsuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BorradoresUiState(
    val borradores: List<BorradorViaje> = emptyList(),
    val cargando: Boolean = true,
    // Mensaje corto para el Snackbar; la pantalla llama a errorMostrado() cuando ya lo mostró.
    val error: String? = null
)

class BorradoresViewModel(private val repositorio: ViajeRepository) : ViewModel() {

    private val _error = MutableStateFlow<String?>(null)

    // Los borradores vienen de Room; cuando se guarda o elimina uno, la lista se actualiza sola.
    val uiState: StateFlow<BorradoresUiState> =
        combine(repositorio.observarBorradores(), _error) { borradores, error ->
            BorradoresUiState(borradores = borradores, cargando = false, error = error)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BorradoresUiState()
        )

    fun eliminar(id: Long) {
        viewModelScope.launch {
            try {
                repositorio.eliminarBorrador(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "No pudimos eliminar el borrador. ${e.mensajeParaUsuario()}"
            }
        }
    }

    fun errorMostrado() {
        _error.value = null
    }
}
