package com.example.desafio_maxima_tech_android.ui.customers

import com.example.desafio_maxima_tech_android.domain.model.Cliente

fun Cliente.toCustomer(): Customer =
    Customer(
        id = id.toString(),   
        name = nome,
        document = documento ?: ""
    )
