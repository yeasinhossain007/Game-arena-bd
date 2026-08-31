package com.example.data.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow

/**
 * A generic class that holds a value with its loading status and offline-origin metadata.
 */
sealed class Resource<out T>(
    val data: T? = null,
    val message: String? = null,
    val isOfflineCache: Boolean = false
) {
    class Success<out T>(data: T, isOfflineCache: Boolean = false) : Resource<T>(data = data, isOfflineCache = isOfflineCache)
    class Loading<out T>(data: T? = null) : Resource<T>(data = data)
    class Error<out T>(message: String, data: T? = null) : Resource<T>(data = data, message = message)

    val isSuccess: Boolean get() = this is Success
    val isLoading: Boolean get() = this is Loading
    val isError: Boolean get() = this is Error
}

/**
 * Offline-first Network Bound Resource implementation:
 * 1. Emits local Room cached database data immediately (single source of truth).
 * 2. If shouldFetch condition is met, attempts to fetch fresh data from the remote API.
 * 3. Saves newly fetched network data directly into Room database.
 * 4. Re-emits updated Room data to subscribers.
 * 5. If remote call fails (e.g. offline, timeout, server unavailable), preserves local Room data and emits fallback.
 */
inline fun <ResultType, RequestType> networkBoundResource(
    crossinline query: () -> Flow<ResultType>,
    crossinline fetch: suspend () -> RequestType,
    crossinline saveFetchResult: suspend (RequestType) -> Unit,
    crossinline shouldFetch: (ResultType) -> Boolean = { true },
    crossinline onFetchFailed: (Throwable) -> Unit = {}
): Flow<Resource<ResultType>> = flow {
    // 1. Collect initial local data from Room database
    query().collect { localData ->
        emit(Resource.Loading(localData))

        if (shouldFetch(localData)) {
            try {
                // 2. Fetch fresh data from remote endpoint
                val remoteData = fetch()
                // 3. Persist fetched data to Room database
                saveFetchResult(remoteData)
                emit(Resource.Success(localData, isOfflineCache = false))
            } catch (throwable: Throwable) {
                onFetchFailed(throwable)
                // 4. Remote failed: Emit local cache with Error or Success with isOfflineCache flag
                emit(Resource.Success(localData, isOfflineCache = true))
            }
        } else {
            emit(Resource.Success(localData, isOfflineCache = true))
        }
    }
}.catch { throwable ->
    emit(Resource.Error(throwable.message ?: "Unknown repository stream error"))
}
