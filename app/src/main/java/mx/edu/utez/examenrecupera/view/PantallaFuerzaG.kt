package mx.edu.utez.examenrecupera.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.edu.utez.examenrecupera.model.local.FuerzaGEntity
import mx.edu.utez.examenrecupera.viewModel.FuerzaGViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PantallaFuerzaG(viewModel: FuerzaGViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val historial by viewModel.historial.collectAsState()
    var mostrarHistorial by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Monitor Fuerza G",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (state.fuerzaGActual > state.umbralSensibilidad)
                    MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Fuerza G Actual", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = "${"%.2f".format(state.fuerzaGActual)} G",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Sensibilidad (Umbral): ${"%.1f".format(state.umbralSensibilidad)} G",
            style = MaterialTheme.typography.titleMedium
        )
        Slider(
            value = state.umbralSensibilidad,
            onValueChange = { viewModel.actualizarUmbral(it) },
            valueRange = 1.2f..6.0f,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (state.esErrorConexion) Color(0xFFFFE0E0) else Color(0xFFE8F5E9)
            )
        ) {
            Text(
                text = state.mensajeEstado,
                color = if (state.esErrorConexion) Color(0xFFB00020) else Color(0xFF1B5E20),
                modifier = Modifier.padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { mostrarHistorial = !mostrarHistorial },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (mostrarHistorial) "Ocultar BD Local" else "Ver Registros Room (${historial.size})")
        }

        if (mostrarHistorial) {
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(historial) { evento ->
                    ItemEventoG(evento)
                }
            }
        }
    }
}

@Composable
fun ItemEventoG(evento: FuerzaGEntity) {
    val formatoFecha = remember { SimpleDateFormat("HH:mm:ss dd/MM", Locale.getDefault()) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Pico: ${"%.2f".format(evento.valorG)} G (Umbral: ${"%.1f".format(evento.umbralConfigurado)} G)",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatoFecha.format(Date(evento.timestamp)),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = if (evento.sincronizado) "POST OK" else "Solo Local",
                color = if (evento.sincronizado) Color(0xFF2E7D32) else Color(0xFFC62828),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}