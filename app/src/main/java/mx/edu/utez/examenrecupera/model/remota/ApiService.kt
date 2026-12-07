package mx.edu.utez.examenrecupera.model.remota

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api")
    suspend fun enviarAlerta(@Body request: AlertaGRequest): Response<Unit>
}