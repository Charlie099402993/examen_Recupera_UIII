package mx.edu.utez.examenrecupera.model.repository

import kotlinx.coroutines.flow.Flow
import mx.edu.utez.examenrecupera.model.local.FuerzaGDao
import mx.edu.utez.examenrecupera.model.local.FuerzaGEntity
import mx.edu.utez.examenrecupera.model.remota.AlertaGRequest
import mx.edu.utez.examenrecupera.model.remota.ApiService
import java.io.IOException

sealed class ResultadoEnvio {
    data class Exito(val mensaje: String) : ResultadoEnvio()
    data class ErrorConexion(val mensaje: String) : ResultadoEnvio()
}

class FuerzaGRepository(
    private val dao: FuerzaGDao,
    private val api: ApiService
) {
    val historial: Flow<List<FuerzaGEntity>> = dao.obtenerHistorial()

    suspend fun registrarYEnviarEvento(valorG: Float, umbral: Float): ResultadoEnvio {
        val timestamp = System.currentTimeMillis()
        var sincronizado = false
        var resultado: ResultadoEnvio

        try {
            val response = api.enviarAlerta(AlertaGRequest(valorG, umbral, timestamp))
            if (response.isSuccessful) {
                sincronizado = true
                resultado = ResultadoEnvio.Exito("POST enviado (HTTP ${response.code()})")
            } else {
                resultado = ResultadoEnvio.ErrorConexion("Error HTTP ${response.code()}. Guardado en local.")
            }
        } catch (e: IOException) {
            resultado = ResultadoEnvio.ErrorConexion("Sin conexión al servidor. Guardado en Room.")
        } catch (e: Exception) {
            resultado = ResultadoEnvio.ErrorConexion("Error: ${e.message}")
        }

        dao.insertarEvento(
            FuerzaGEntity(
                valorG = valorG,
                umbralConfigurado = umbral,
                timestamp = timestamp,
                sincronizado = sincronizado
            )
        )

        return resultado
    }
}