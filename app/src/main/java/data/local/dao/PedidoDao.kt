// data/local/dao/PedidoDao.kt
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {
    @Query("SELECT * FROM pedidos WHERE clienteId = :clienteId ORDER BY date(data) DESC")
    fun observeByCliente(clienteId: Long): Flow<List<PedidoEntity>>

    @Query("SELECT * FROM pedidos WHERE numeroRca = :rca LIMIT 1")
    fun observeByRca(rca: String): Flow<PedidoEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PedidoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PedidoEntity)

    @Query("DELETE FROM pedidos WHERE clienteId = :clienteId")
    suspend fun clearForCliente(clienteId: Long)
}
