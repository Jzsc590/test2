package com.palmettodentalstudio.smile.core.data.repository

import com.palmettodentalstudio.smile.core.data.remote.dto.StaffTaskDto
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.domain.repository.StaffTaskRepository
import com.palmettodentalstudio.smile.core.model.StaffTask
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StaffTaskRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
) : StaffTaskRepository {

    override suspend fun getTasks(): Result<List<StaffTask>> = safeApiCall {
        supabaseClient.postgrest.from("staff_tasks")
            .select()
            .decodeList<StaffTaskDto>()
            .map { it.toDomain() }
    }

    override suspend fun setTaskComplete(id: String, complete: Boolean): Result<Unit> = safeApiCall {
        supabaseClient.postgrest.from("staff_tasks").update(TaskCompletionUpdate(complete)) {
            filter { eq("id", id) }
        }
        Unit
    }

    private fun StaffTaskDto.toDomain(): StaffTask = StaffTask(
        id = requireNotNull(id),
        title = title,
        relatedLeadId = relatedLeadId,
        isComplete = isComplete,
        dueAtMillis = dueAt?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() },
    )

    @Serializable
    private data class TaskCompletionUpdate(@SerialName("is_complete") val isComplete: Boolean)
}
