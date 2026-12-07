package mx.edu.utez.examenrecupera.model.remota

data class AlertaGRequest(
    val valorG: Float,
    val umbral: Float,
    val timestamp: Long
)