package com.example.desafio_maxima_tech_android.data.repository

import com.example.desafio_maxima_tech_android.data.local.dao.PedidoDao
import com.example.desafio_maxima_tech_android.data.local.entity.PedidoEntity
import com.example.desafio_maxima_tech_android.data.remote.api.PedidosApi
import com.example.desafio_maxima_tech_android.data.util.networkBoundResource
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
                pedidoDao.observeByCliente(clienteId).map { list -> list.map { it.toDomain() } }
            },
            fetch = {
              
                api.getPedidosAndroid()
                    .map { it.toDomain() }
                    .filter { it.clienteId == clienteId }
            },
            saveFetchResult = { list ->
                if (list.isNotEmpty()) pedidoDao.clearForCliente(clienteId)
                pedidoDao.upsertAll(list.map { PedidoEntity.fromDomain(it) })
            }
        )

    override fun observePedidoPorNumero(rca: String): Flow<Resource<Pedido?>> =
        networkBoundResource(
            query = { pedidoDao.observeByRca(rca).map { it?.toDomain() } },
            fetch = {
                api.getPedidosAndroid()
                    .map { it.toDomain() }
                    .firstOrNull { it.numeroRca == rca }
            },
            saveFetchResult = { d -> d?.let { pedidoDao.upsert(PedidoEntity.fromDomain(it)) } }
        )

    override suspend fun refreshPedidosDoCliente(clienteId: Long) {
        val remote = api.getPedidosAndroid()
            .map { it.toDomain() }
            .filter { it.clienteId == clienteId }

        if (remote.isNotEmpty()) pedidoDao.clearForCliente(clienteId)
        pedidoDao.upsertAll(remote.map { PedidoEntity.fromDomain(it) })
    }

    override suspend fun refreshPedidoPorNumero(rca: String) {
        val d = api.getPedidosAndroid()
            .map { it.toDomain() }
            .firstOrNull { it.numeroRca == rca }
        if (d != null) pedidoDao.upsert(PedidoEntity.fromDomain(d))
    }
}
