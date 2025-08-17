package com.example.desafio_maxima_tech_android.data.remote.dto

import com.example.desafio_maxima_tech_android.domain.model.Cliente

data class ClienteDto(
    val id: Long,
    val nome: String,
    val documento: String?,
    val status: String?
) {
    fun toDomain(): Cliente = Cliente(id, nome, documento, status)
}
