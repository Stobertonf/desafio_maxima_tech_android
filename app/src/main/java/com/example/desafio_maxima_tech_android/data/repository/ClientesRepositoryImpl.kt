package com.example.desafio_maxima_tech_android.data.repository

import com.example.desafio_maxima_tech_android.data.local.dao.ClienteDao
import com.example.desafio_maxima_tech_android.data.local.entity.ClienteEntity
import com.example.desafio_maxima_tech_android.data.remote.api.ClientesApi
import com.example.desafio_maxima_tech_android.data.repository.networkBoundResource // <-- importa daqui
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
                // Room -> Domain
                clienteDao.observeAll().map { list -> list.map { it.toDomain() } }
            },
            fetch = {
                // Só DTO aqui
                api.getClientesAndroid() // List<ClienteDto>
            },
            saveFetchResult = { dtos ->
                // DTO -> Domain -> Entity (usa o que você já tem)
                val entities: List<ClienteEntity> = dtos.map { dto ->
                    ClienteEntity.fromDomain(dto.toDomain())
                }
                clienteDao.upsertAll(entities)
            },
            shouldFetch = { local: List<Cliente>? -> local.isNullOrEmpty() } // <-- nullable
        )

    override fun observeCliente(id: Long): Flow<Resource<Cliente?>> =
        networkBoundResource(
            query = {
                // Room -> Domain (pode ser null)
                clienteDao.observeById(id).map { it?.toDomain() }
            },
            fetch = {
                // Preferível: api.getCliente(id)
                // Fallback: baixa a lista e filtra (overfetch)
                api.getClientesAndroid().firstOrNull { dto -> dto.id == id }
            },
            saveFetchResult = { dtoOrNull ->
                // Salva só se achou (DTO -> Domain -> Entity)
                dtoOrNull?.let { dto ->
                    clienteDao.upsert(ClienteEntity.fromDomain(dto.toDomain()))
                }
            },
            shouldFetch = { local: Cliente? -> local == null } // já estava ok
        )

    override suspend fun refreshClientes() {
        val dtos = api.getClientesAndroid()
        val entities = dtos.map { dto -> ClienteEntity.fromDomain(dto.toDomain()) }
        clienteDao.upsertAll(entities)
    }
}
