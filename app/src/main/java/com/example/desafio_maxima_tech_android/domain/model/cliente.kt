package com.example.desafio_maxima_tech_android.domain.model

data class Cliente(
    val id: Long,
    val nome: String,
    val documento: String?,
    val status: String?
)
