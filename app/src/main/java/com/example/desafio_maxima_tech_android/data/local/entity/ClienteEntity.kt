
import androidx.room.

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



