package com.example.desafio_maxima_tech_android.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.desafio_maxima_tech_android.data.local.dao.ClienteDao
import com.example.desafio_maxima_tech_android.data.local.dao.PedidoDao
import com.example.desafio_maxima_tech_android.data.local.entity.ClienteEntity
import com.example.desafio_maxima_tech_android.data.local.entity.PedidoEntity

@Database(
    entities = [
        ClienteEntity::class,
        PedidoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clienteDao(): ClienteDao
    abstract fun pedidoDao(): PedidoDao
}
