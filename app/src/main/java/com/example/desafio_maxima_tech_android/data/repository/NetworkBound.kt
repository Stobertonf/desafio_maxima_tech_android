import kotlinx.coroutines.flow.*

sealed class Resource<out T> {
    data class Success<T>(val data: T): Resource<T>()
    data class Loading<T>(val data: T? = null): Resource<T>()
    data class Error<T>(val throwable: Throwable, val data: T? = null): Resource<T>()
}

fun <T> networkBoundResource(
    query: () -> Flow<T>,
    shouldFetch: (T) -> Boolean = { true },
    fetch: suspend () -> T,
    saveFetchResult: suspend (T) -> Unit
): Flow<Resource<T>> = flow {
    emit(Resource.Loading())
    val cached = query().first()
    if (shouldFetch(cached)) {
        try {
            val remote = fetch()
            saveFetchResult(remote)
            emitAll(query().map { Resource.Success(it) })
        } catch (t: Throwable) {
            emitAll(query().map { Resource.Error(t, it) })
        }
    } else {
        emitAll(query().map { Resource.Success(it) })
    }
}
