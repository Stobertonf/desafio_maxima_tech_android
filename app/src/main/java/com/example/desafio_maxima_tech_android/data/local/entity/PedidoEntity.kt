package com.example.desafio_maxima_tech_android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.desafio_maxima_tech_android.domain.model.Pedido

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
        fun fromDomain(d: Pedido) = PedidoEntity(
            id = d.id,
            numeroRca = d.numeroRca,
            clienteId = d.clienteId,
            valorTotal = d.valorTotal,
            data = d.data
        )
    }
}
