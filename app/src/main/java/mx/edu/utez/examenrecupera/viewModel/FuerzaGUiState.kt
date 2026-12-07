package mx.edu.utez.examenrecupera.viewModel

data class FuerzaGUIState(
    val fuerzaGActual: Float = 1.0f,
    val umbralSensibilidad: Float = 2.5f,
    val mensajeEstado: String = "Monitoreando acelerómetro...",
    val esErrorConexion: Boolean = false
)