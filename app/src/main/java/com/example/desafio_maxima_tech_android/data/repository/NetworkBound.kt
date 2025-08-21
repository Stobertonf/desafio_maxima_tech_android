package com.example.desafio_maxima_tech_android.data.repository

import com.example.desafio_maxima_tech_android.domain.repository.Resource
import kotlinx.coroutines.flow.*

inline fun <ResultType, RequestType> networkBoundResource(
    crossinline query: () -> Flow<ResultType>,
    crossinline fetch: suspend () -> RequestType,
    crossinline saveFetchResult: suspend (RequestType) -> Unit,
    crossinline shouldFetch: (ResultType?) -> Boolean = { true },
): Flow<Resource<ResultType>> = flow {
    val local = query().firstOrNull()

    if (shouldFetch(local)) {
        emit(Resource.Loading(local))
        try {
            val remote = fetch()
            saveFetchResult(remote)
            emitAll(query().map { Resource.Success(it) })
        } catch (t: Throwable) {
            emit(Resource.Error(t, data = local))
        }
    } else {
        emitAll(query().map { Resource.Success(it) })
    }
}.catch { e ->
    emit(Resource.Error(e))
}

