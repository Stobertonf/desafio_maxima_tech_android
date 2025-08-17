data class PedidoDto(
    val id: Long,
    val numeroRca: String,
    val clienteId: Long,
    val valorTotal: Double,
    val data: String
) {
    fun toDomain() = Pedido(id, numeroRca, clienteId, valorTotal, data)
}
kotlin
Copy
Edit
