package com.example.desafio_maxima_tech_android.data.util

import com.example.desafio_maxima_tech_android.domain.repository.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.emitAll


fun <T> networkBoundResource(
    query: () -> Flow<T>,
    fetch: suspend () -> T,
    saveFetchResult: suspend (T) -> Unit,
    shouldFetch: (T) -> Boolean = { true }
): Flow<Resource<T>> = flow {
    emit(Resource.Loading())
    val cached = try { query().first() } catch (_: Throwable) { null as T }

    if (cached == null || shouldFetch(cached)) {
        try {
            val remote = fetch()
            saveFetchResult(remote)
            emitAll(query().map { Resource.Success(it) })
        } catch (t: Throwable) {
            // Se falhar, devolve o cache (se houver) + erro
            if (cached != null) {
                emit(Resource.Error(t, cached))
            } else {
                // sem cache também: propaga erro com data = null
                @Suppress("UNCHECKED_CAST")
                emit(Resource.Error<T>(t, null))
            }
        }
    } else {
        emitAll(query().map { Resource.Success(it) })
    }
}
