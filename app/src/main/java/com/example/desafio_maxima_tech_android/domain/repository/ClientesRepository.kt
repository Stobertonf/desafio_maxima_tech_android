package com.example.desafio_maxima_tech_android.domain.repository

import com.example.desafio_maxima_tech_android.domain.model.Cliente
import kotlinx.coroutines.flow.Flow

sealed class Resource<out T> {
    data class Success<T>(val data: T): Resource<T>()
    data class Loading<T>(val data: T? = null): Resource<T>()
    data class Error<T>(val throwable: Throwable, val data: T? = null): Resource<T>()
}

interface ClientesRepository {
    fun observeClientes(): Flow<Resource<List<Cliente>>>
    fun observeCliente(id: Long): Flow<Resource<Cliente?>>
    suspend fun refreshClientes()
}
