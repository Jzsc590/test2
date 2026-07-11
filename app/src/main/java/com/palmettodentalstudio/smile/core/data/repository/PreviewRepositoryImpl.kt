package com.palmettodentalstudio.smile.core.data.repository

import com.palmettodentalstudio.smile.core.data.remote.dto.SmilePreviewRequestDto
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.domain.preview.ImagePreviewProvider
import com.palmettodentalstudio.smile.core.domain.repository.PreviewRepository
import com.palmettodentalstudio.smile.core.model.PreviewRequestStatus
import com.palmettodentalstudio.smile.core.model.SmilePreviewInterest
import com.palmettodentalstudio.smile.core.model.SmilePreviewRequest
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Every preview request lands in the staff queue regardless of whether an
 * [ImagePreviewProvider] is configured (product spec section 14: "If no
 * image-generation provider is configured, place the request into a
 * staff-review queue" and "Require staff approval before a generated
 * preview is sent to the user"). When a provider *is* configured we still
 * only store its output as a candidate — [approveAndSendPreview] is the
 * single path that marks a preview visible to the patient.
 */
@Singleton
class PreviewRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val imagePreviewProvider: ImagePreviewProvider,
) : PreviewRepository {

    override suspend fun submitPreviewRequest(
        assessmentDraftId: String,
        interests: Set<SmilePreviewInterest>,
        sourcePhotoUrl: String?,
    ): Result<String> = safeApiCall {
        val generated = sourcePhotoUrl?.let {
            imagePreviewProvider.generatePreview(it, interests).getOrNull()
        }

        val dto = SmilePreviewRequestDto(
            assessmentDraftId = assessmentDraftId,
            interests = interests.map { it.name },
            sourcePhotoUrl = sourcePhotoUrl,
            status = if (generated != null) {
                PreviewRequestStatus.PENDING_STAFF_APPROVAL.name
            } else {
                PreviewRequestStatus.QUEUED_FOR_STAFF.name
            },
            generatedImageUrl = generated,
            generationProviderId = imagePreviewProvider.providerId,
        )

        val inserted = supabaseClient.postgrest.from("smile_preview_requests")
            .insert(dto) { select() }
            .decodeSingle<SmilePreviewRequestDto>()
        requireNotNull(inserted.id) { "Supabase did not return a preview request id" }
    }

    override suspend fun getPendingPreviewRequests(): Result<List<SmilePreviewRequest>> = safeApiCall {
        supabaseClient.postgrest.from("smile_preview_requests")
            .select { filter { eq("staff_approved", false) } }
            .decodeList<SmilePreviewRequestDto>()
            .map { it.toDomain() }
    }

    override suspend fun approveAndSendPreview(id: String, generatedImageUrl: String?): Result<Unit> = safeApiCall {
        supabaseClient.postgrest.from("smile_preview_requests").update(
            PreviewApprovalUpdate(
                status = PreviewRequestStatus.APPROVED_AND_SENT.name,
                staffApproved = true,
                generatedImageUrl = generatedImageUrl,
            ),
        ) {
            filter { eq("id", id) }
        }
        Unit
    }

    override suspend fun declinePreview(id: String): Result<Unit> = safeApiCall {
        supabaseClient.postgrest.from("smile_preview_requests").update(
            PreviewDeclineUpdate(status = PreviewRequestStatus.DECLINED.name),
        ) {
            filter { eq("id", id) }
        }
        Unit
    }

    private fun SmilePreviewRequestDto.toDomain(): SmilePreviewRequest = SmilePreviewRequest(
        id = requireNotNull(id),
        assessmentDraftId = assessmentDraftId,
        interests = interests.mapNotNull { runCatching { SmilePreviewInterest.valueOf(it) }.getOrNull() }.toSet(),
        sourcePhotoUrl = sourcePhotoUrl,
        status = runCatching { PreviewRequestStatus.valueOf(status) }.getOrDefault(PreviewRequestStatus.QUEUED_FOR_STAFF),
        generatedImageUrl = generatedImageUrl,
        generationProviderId = generationProviderId,
        staffApproved = staffApproved,
        createdAtMillis = createdAt?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() } ?: 0L,
    )

    @Serializable
    private data class PreviewApprovalUpdate(
        val status: String,
        @SerialName("staff_approved") val staffApproved: Boolean,
        @SerialName("generated_image_url") val generatedImageUrl: String?,
    )

    @Serializable
    private data class PreviewDeclineUpdate(val status: String)
}
