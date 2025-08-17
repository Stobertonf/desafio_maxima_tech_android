
import kotlinx.coroutines.flow.map

class ClientesRepositoryImpl(
    private val api: ClientesApi,
    private val clienteDao: ClienteDao
) : ClientesRepository {

    override fun observeClientes() =
        networkBoundResource(
            query = { clienteDao.observeAll().map { it.map { e -> e.toDomain() } } },
            fetch = { api.getClientes().map { it.toDomain() } },
            saveFetchResult = { list -> clienteDao.upsertAll(list.map { ClienteEntity.fromDomain(it) }) }
        )

    override fun observeCliente(id: Long) =
        networkBoundResource(
            query = { clienteDao.observeById(id).map { it?.toDomain() } },
            fetch = { api.getCliente(id).toDomain() },
            saveFetchResult = { d -> clienteDao.upsert(ClienteEntity.fromDomain(d)) }
        )

    override suspend fun refreshClientes() {
        val remote = api.getClientes().map { it.toDomain() }
        clienteDao.upsertAll(remote.map { ClienteEntity.fromDomain(it) })
    }
}
