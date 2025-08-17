package com.example.desafio_maxima_tech_android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.desafio_maxima_tech_android.domain.  model.Cliente

@Entity(tableName = "clientes")
data class ClienteEntity(
    @PrimaryKey val id: Long,
    val nome: String,
    val documento: String?,
    val status: String?
) {
    fun toDomain() = Cliente(id, nome, documento, status)

    companion object {
        fun fromDomain(d: Cliente) = ClienteEntity(
            id = d.id,
            nome = d.nome,
            documento = d.documento,
            status = d.status
        )
    }
}
