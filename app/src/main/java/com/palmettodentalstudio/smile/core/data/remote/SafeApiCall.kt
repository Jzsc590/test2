package com.palmettodentalstudio.smile.core.data.remote

import kotlinx.coroutines.CancellationException

/**
 * Wraps a Supabase/Ktor call so repositories can turn network/parsing
 * failures into UI-safe fallback states (e.g. "pricing not configured")
 * instead of crashing the assessment or pricing flows.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (error: Exception) {
    Result.failure(error)
}
