package com.example.desafio_maxima_tech_android.data.remote.api

import com.example.desafio_maxima_tech_android.data.remote.dto.ClienteDto
import retrofit2.http.GET
import retrofit2.http.Path

interface ClientesApi {
    @GET("clientes")
    suspend fun getClientes(): List<ClienteDto>

    @GET("clientes/{id}")
    suspend fun getCliente(@Path("id") id: Long): ClienteDto
}
