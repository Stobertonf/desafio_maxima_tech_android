package com.example.desafio_maxima_tech_android.data.remote.dto

import com.example.desafio_maxima_tech_android.domain.model.Pedido

data class PedidoDto(
    val id: Long,
    val numeroRca: String,
    val clienteId: Long,
    val valorTotal: Double,
    val data: String
) {
    fun toDomain(): Pedido = Pedido(id, numeroRca, clienteId, valorTotal, data)
}
