package com.palmettodentalstudio.smile.core.common

/**
 * Generic wrapper for anything loaded from Room or Supabase so screens can
 * render loading/error states without leaking exceptions into Compose.
 */
sealed interface DataState<out T> {
    data object Idle : DataState<Nothing>
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String, val cause: Throwable? = null) : DataState<Nothing>
}

inline fun <T> DataState<T>.onSuccess(action: (T) -> Unit): DataState<T> {
    if (this is DataState.Success) action(data)
    return this
}
