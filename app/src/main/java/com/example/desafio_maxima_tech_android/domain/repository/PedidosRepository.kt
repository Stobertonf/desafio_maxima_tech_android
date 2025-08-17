package com.example.desafio_maxima_tech_android.domain.repository

import com.example.desafio_maxima_tech_android.domain.model.Pedido
import kotlinx.coroutines.flow.Flow

interface PedidosRepository {
    fun observePedidosDoCliente(clienteId: Long): Flow<Resource<List<Pedido>>>
    fun observePedidoPorNumero(rca: String): Flow<Resource<Pedido?>>
    suspend fun refreshPedidosDoCliente(clienteId: Long)
    suspend fun refreshPedidoPorNumero(rca: String)
}
