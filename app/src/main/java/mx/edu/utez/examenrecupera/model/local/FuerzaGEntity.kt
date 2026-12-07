package mx.edu.utez.examenrecupera.model.local

data class FuerzaGEntity(
    val id: Int = 0,
    val valorG: Float,
    val umbralConfigurado: Float,
    val timestamp: Long = System.currentTimeMillis(),
    val sincronizado: Boolean
)