package com.example.desafio_maxima_tech_android.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.desafio_maxima_tech_android.domain.repository.ClientesRepository
import org.koin.java.KoinJavaComponent.inject

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    // Injeta o repository via Koin
    private val clientesRepository: ClientesRepository by inject(ClientesRepository::class.java)

    override suspend fun doWork(): Result {
        return runCatching {
            clientesRepository.refreshClientes()
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() }
        )
    }
}
