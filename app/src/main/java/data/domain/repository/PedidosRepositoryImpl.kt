// data/repository/PedidosRepositoryImpl.kt
import kotlinx.coroutines.flow.map

class PedidosRepositoryImpl(
    private val api: PedidosApi,
    private val pedidoDao: PedidoDao
) : PedidosRepository {

    override fun observePedidosDoCliente(clienteId: Long) =
        networkBoundResource(
            query = { pedidoDao.observeByCliente(clienteId).map { it.map { e -> e.toDomain() } } },
            fetch = { api.getPedidos(clienteId).map { it.toDomain() } },
            saveFetchResult = { list ->
                // simples: limpa e insere do cliente; pode sofisticar com diff
                if (list.isNotEmpty()) pedidoDao.clearForCliente(list.first().clienteId)
                pedidoDao.upsertAll(list.map { PedidoEntity.fromDomain(it) })
            }
        )

    override fun observePedidoPorNumero(rca: String) =
        networkBoundResource(
            query = { pedidoDao.observeByRca(rca).map { it?.toDomain() } },
            fetch = { api.getPedidoPorNumero(rca)?.toDomain() ?: return@networkBoundResource null },
            saveFetchResult = { d -> if (d != null) pedidoDao.upsert(PedidoEntity.fromDomain(d)) }
        )

    override suspend fun refreshPedidosDoCliente(clienteId: Long) {
        val remote = api.getPedidos(clienteId).map { it.toDomain() }
        if (remote.isNotEmpty()) pedidoDao.clearForCliente(clienteId)
        pedidoDao.upsertAll(remote.map { PedidoEntity.fromDomain(it) })
    }

    override suspend fun refreshPedidoPorNumero(rca: String) {
        api.getPedidoPorNumero(rca)?.toDomain()?.let { pedidoDao.upsert(PedidoEntity.fromDomain(it)) }
    }
}
