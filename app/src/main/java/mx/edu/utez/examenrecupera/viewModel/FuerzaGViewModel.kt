package mx.edu.utez.examenrecupera.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import mx.edu.utez.examenrecupera.model.local.AppDatabase
import mx.edu.utez.examenrecupera.model.local.FuerzaGEntity
import mx.edu.utez.examenrecupera.model.remota.RetrofitClient
import mx.edu.utez.examenrecupera.model.repository.FuerzaGRepository
import mx.edu.utez.examenrecupera.model.repository.ResultadoEnvio
import mx.edu.utez.examenrecupera.model.sensor.AcelerometroHelper

class FuerzaGViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FuerzaGRepository(
        dao = AppDatabase.getDatabase(application).fuerzaGDao(),
        api = RetrofitClient.api
    )
    private val acelerometro = AcelerometroHelper(application)

    private val _uiState = MutableStateFlow(FuerzaGUIState())
    val uiState: StateFlow<FuerzaGUIState> = _uiState.asStateFlow()

    val historial: StateFlow<List<FuerzaGEntity>> = repository.historial
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var ultimoEnvioTimestamp = 0L
    private val cooldownMs = 3000L

    init {
        iniciarMonitoreo()
    }

    private fun iniciarMonitoreo() {
        viewModelScope.launch {
            acelerometro.observarFuerzaG().collect { g ->
                _uiState.update { it.copy(fuerzaGActual = g) }

                val umbral = _uiState.value.umbralSensibilidad
                val ahora = System.currentTimeMillis()

                if (g > umbral && (ahora - ultimoEnvioTimestamp) > cooldownMs) {
                    ultimoEnvioTimestamp = ahora
                    procesarImpacto(g, umbral)
                }
            }
        }
    }

    fun actualizarUmbral(nuevoUmbral: Float) {
        _uiState.update { it.copy(umbralSensibilidad = nuevoUmbral) }
    }

    private fun procesarImpacto(valorG: Float, umbral: Float) {
        viewModelScope.launch {
            when (val res = repository.registrarYEnviarEvento(valorG, umbral)) {
                is ResultadoEnvio.Exito -> {
                    _uiState.update {
                        it.copy(mensajeEstado = res.mensaje, esErrorConexion = false)
                    }
                }
                is ResultadoEnvio.ErrorConexion -> {
                    _uiState.update {
                        it.copy(mensajeEstado = res.mensaje, esErrorConexion = true)
                    }
                }
            }
        }
    }
}