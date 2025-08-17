package com.example.desafio_maxima_tech_android.data.remote.api

import com.example.desafio_maxima_tech_android.data.remote.dto.PedidoDto
import retrofit2.http.GET
import retrofit2.http.Query

interface PedidosApi {   
    @GET("android/pedido")
    suspend fun getPedidosAndroid(): List<PedidoDto>
}
