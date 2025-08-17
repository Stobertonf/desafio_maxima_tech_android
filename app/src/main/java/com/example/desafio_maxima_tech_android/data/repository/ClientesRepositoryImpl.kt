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
        networkBoundResource<List<Cliente>>(
            query = {
                clienteDao.observeAll()
                    .map { list -> list.map { entity -> entity.toDomain() } }
            },
            fetch = {
                api.getClientes().map { dto -> dto.toDomain() }
            },
            saveFetchResult = { list ->
                val entities = list.map { ClienteEntity.fromDomain(it) }
                clienteDao.upsertAll(entities)
            }
        )

    override fun observeCliente(id: Long): Flow<Resource<Cliente?>> =
        networkBoundResource<Cliente?>(
            query = { clienteDao.observeById(id).map { it?.toDomain() } },
            fetch = { api.getCliente(id).toDomain() },
            saveFetchResult = { item ->

                item?.let { clienteDao.upsert(ClienteEntity.fromDomain(it)) }
            }
        )

    override suspend fun refreshClientes() {
        val remote = api.getClientes().map { it.toDomain() }
        clienteDao.upsertAll(remote.map { ClienteEntity.fromDomain(it) })
    }
}
