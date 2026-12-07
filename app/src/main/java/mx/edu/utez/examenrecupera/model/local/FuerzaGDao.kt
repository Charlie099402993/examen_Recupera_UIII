package mx.edu.utez.examenrecupera.model.local

import kotlinx.coroutines.flow.Flow

interface FuerzaGDao {
    suspend fun insertarEvento(evento: FuerzaGEntity)
    fun obtenerHistorial(): Flow<List<FuerzaGEntity>>
}