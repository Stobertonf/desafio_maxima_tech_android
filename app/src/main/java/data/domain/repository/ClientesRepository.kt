import kotlinx.coroutines.flow.Flow

interface ClientesRepository {
    fun observeClientes(): Flow<Resource<List<Cliente>>>
    fun observeCliente(id: Long): Flow<Resource<Cliente?>>
    suspend fun refreshClientes()
}
kotlin
Copy
Edit
