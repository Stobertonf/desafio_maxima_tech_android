// data/local/entity/ClienteEntity.kt
import androidx.room.*

@Entity(tableName = "clientes")
data class ClienteEntity(
    @PrimaryKey val id: Long,
    val nome: String,
    val documento: String?,
    val status: String?
) {
    fun toDomain() = Cliente(id, nome, documento, status)
    companion object {
        fun fromDomain(d: Cliente) = ClienteEntity(d.id, d.nome, d.documento, d.status)
    }
}

// data/local/entity/PedidoEntity.kt
@Entity(
    tableName = "pedidos",
    indices = [Index("clienteId")],
    foreignKeys = [ForeignKey(
        entity = ClienteEntity::class,
        parentColumns = ["id"],
        childColumns = ["clienteId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class PedidoEntity(
    @PrimaryKey val id: Long,
    val numeroRca: String,
    val clienteId: Long,
    val valorTotal: Double,
    val data: String
) {
    fun toDomain() = Pedido(id, numeroRca, clienteId, valorTotal, data)
    companion object {
        fun fromDomain(d: Pedido) =
            PedidoEntity(d.id, d.numeroRca, d.clienteId, d.valorTotal, d.data)
    }
}
