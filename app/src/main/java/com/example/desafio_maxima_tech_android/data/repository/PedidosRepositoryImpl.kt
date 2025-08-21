package com.example.desafio_maxima_tech_android.data.repository

import com.example.desafio_maxima_tech_android.data.local.dao.PedidoDao
import com.example.desafio_maxima_tech_android.data.local.entity.PedidoEntity
import com.example.desafio_maxima_tech_android.data.remote.api.PedidosApi
import com.example.desafio_maxima_tech_android.data.repository.networkBoundResource
import com.example.desafio_maxima_tech_android.domain.model.Pedido
import com.example.desafio_maxima_tech_android.domain.repository.PedidosRepository
import com.example.desafio_maxima_tech_android.domain.repository.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PedidosRepositoryImpl(
    private val api: PedidosApi,
    private val pedidoDao: PedidoDao
) : PedidosRepository {

    override fun observePedidosDoCliente(clienteId: Long): Flow<Resource<List<Pedido>>> =
        networkBoundResource(
            query = {
                // Room -> Domain
                pedidoDao.observeByCliente(clienteId).map { list -> list.map { it.toDomain() } }
            },
            fetch = {
                // DTOs
                api.getPedidosAndroid().filter { it.clienteId == clienteId }
            },
            saveFetchResult = { dtos ->
                // DTO -> Domain -> Entity
                val entities: List<PedidoEntity> = dtos.map { dto ->
                    PedidoEntity.fromDomain(dto.toDomain())
                }
                // ideal: transação; se não tiver @Transaction no DAO, faça manualmente
                pedidoDao.clearForCliente(clienteId)
                pedidoDao.upsertAll(entities)
            },
            shouldFetch = { local: List<Pedido>? -> local.isNullOrEmpty() }
        )

    override fun observePedidoPorNumero(rca: String): Flow<Resource<Pedido?>> =
        networkBoundResource(
            query = { pedidoDao.observeByRca(rca).map { it?.toDomain() } },
            fetch = {
                api.getPedidosAndroid().firstOrNull { it.numeroRca == rca }
            },
            saveFetchResult = { dtoOrNull ->
                dtoOrNull?.let { dto ->
                    pedidoDao.upsert(PedidoEntity.fromDomain(dto.toDomain()))
                }
            },
            shouldFetch = { local: Pedido? -> local == null }
        )

    override suspend fun refreshPedidosDoCliente(clienteId: Long) {
        val dtos = api.getPedidosAndroid().filter { it.clienteId == clienteId }
        val entities = dtos.map { dto -> PedidoEntity.fromDomain(dto.toDomain()) }
        pedidoDao.clearForCliente(clienteId)
        pedidoDao.upsertAll(entities)
    }

    override suspend fun refreshPedidoPorNumero(rca: String) {
        val dto = api.getPedidosAndroid().firstOrNull { it.numeroRca == rca }
        if (dto != null) {
            pedidoDao.upsert(PedidoEntity.fromDomain(dto.toDomain()))
        }
    }
}
