data class ClienteDto(
    val id: Long,
    val nome: String,
    val documento: String?,
    val status: String?
) {
    fun toDomain() = Cliente(id, nome, documento, status)
}
