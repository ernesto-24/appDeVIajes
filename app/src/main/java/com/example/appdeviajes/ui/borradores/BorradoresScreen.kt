package com.example.appdeviajes.ui.borradores

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appdeviajes.data.model.BorradorViaje
import com.example.appdeviajes.data.model.TipoFechaViaje
import com.example.appdeviajes.ui.comun.IndicadorCargando
import com.example.appdeviajes.ui.comun.formatearFecha
import com.example.appdeviajes.ui.comun.formatearMonto
import com.example.appdeviajes.ui.comun.formatearRango

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorradoresScreen(
    viewModel: BorradoresViewModel,
    onBorradorElegido: (String) -> Unit,
    onVolver: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.errorMostrado()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Mis borradores") },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Text("←", style = MaterialTheme.typography.titleLarge) }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                uiState.cargando -> IndicadorCargando("Cargando borradores…")
                uiState.borradores.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aún no tienes borradores",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(uiState.borradores, key = { it.id }) { borrador ->
                        FilaBorrador(
                            borrador = borrador,
                            onClick = { onBorradorElegido(borrador.codigoPaisDestino) },
                            onEliminar = { viewModel.eliminar(borrador.id) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaBorrador(borrador: BorradorViaje, onClick: () -> Unit, onEliminar: () -> Unit) {
    ListItem(
        headlineContent = { Text(borrador.nombrePaisDestino) },
        supportingContent = {
            Column {
                Text(textoPresupuesto(borrador))
                Text(textoFecha(borrador))
            }
        },
        trailingContent = { TextButton(onClick = onEliminar) { Text("Eliminar") } },
        modifier = Modifier.clickable(onClick = onClick)
    )
}

private fun textoPresupuesto(borrador: BorradorViaje): String = buildString {
    append("Presupuesto: ")
    append(formatearMonto(borrador.presupuesto)).append(' ').append(borrador.monedaOrigen)
    if (borrador.montoDestino != null) {
        append(" ≈ ")
        append(formatearMonto(borrador.montoDestino)).append(' ').append(borrador.monedaDestino)
    } else {
        append(" · Moneda del destino: ").append(borrador.monedaDestino)
    }
}

private fun textoFecha(borrador: BorradorViaje): String {
    val inicio = borrador.fechaInicio ?: return "Fecha: sin elegir"
    val fin = borrador.fechaFin ?: inicio
    val titulo = borrador.descripcionFecha ?: when (borrador.tipoFecha) {
        TipoFechaViaje.FERIADO -> "Feriado"
        TipoFechaViaje.FIN_DE_SEMANA_LARGO -> "Fin de semana largo"
        null -> "Fecha"
    }
    val fecha = if (inicio == fin) formatearFecha(inicio) else formatearRango(inicio, fin)
    return "Fecha: $titulo · $fecha (${inicio.year})"
}
