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