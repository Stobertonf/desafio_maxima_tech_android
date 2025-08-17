package com.example.desafio_maxima_tech_android.domain.model

data class Pedido(
    val id: Long,
    val numeroRca: String,
    val clienteId: Long,
    val valorTotal: Double,
    val data: String,         
)
