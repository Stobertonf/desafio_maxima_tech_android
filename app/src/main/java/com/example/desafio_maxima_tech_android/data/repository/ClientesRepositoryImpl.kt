package com.example.desafio_maxima_tech_android.data.repository

import com.example.desafio_maxima_tech_android.data.local.dao.ClienteDao
import com.example.desafio_maxima_tech_android.data.local.entity.ClienteEntity
import com.example.desafio_maxima_tech_android.data.remote.api.ClientesApi
import com.example.desafio_maxima_tech_android.data.util.networkBoundResource
import com.example.desafio_maxima_tech_android.domain.model.Cliente
import com.example.desafio_maxima_tech_android.domain.repository.ClientesRepository
import com.example.desafio_maxima_tech_android.domain.repository.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ClientesRepositoryImpl(
    private val api: ClientesApi,
    private val clienteDao: ClienteDao
) : ClientesRepository {

    override fun observeClientes(): Flow<Resource<List<Cliente>>> =
        networkBoundResource(
            query = {
                clienteDao.observeAll()
                    .map { list -> list.map { it.toDomain() } }
            },
            fetch = {
              
                api.getClientesAndroid().map { it.toDomain() }
            },
            saveFetchResult = { list ->
                clienteDao.upsertAll(list.map { ClienteEntity.fromDomain(it) })
            }
        )

    override fun observeCliente(id: Long): Flow<Resource<Cliente?>> =
        networkBoundResource(
            query = { clienteDao.observeById(id).map { it?.toDomain() } },
            fetch = {
               
                val all = api.getClientesAndroid().map { it.toDomain() }
                all.firstOrNull { it.id == id }
            },
            saveFetchResult = { item ->
                item?.let { clienteDao.upsert(ClienteEntity.fromDomain(it)) }
            }
        )

    override suspend fun refreshClientes() {
        val remote = api.getClientesAndroid().map { it.toDomain() }
        clienteDao.upsertAll(remote.map { ClienteEntity.fromDomain(it) })
    }
}
