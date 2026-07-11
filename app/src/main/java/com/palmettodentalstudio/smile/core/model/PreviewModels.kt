package com.palmettodentalstudio.smile.core.model

enum class PreviewRequestStatus { QUEUED_FOR_STAFF, GENERATING, PENDING_STAFF_APPROVAL, APPROVED_AND_SENT, DECLINED }

/**
 * A patient's request for a visual smile preview. The app is intentionally
 * provider-agnostic about how (or whether) an image is generated — see
 * core/domain/preview/ImagePreviewProvider.kt — and every preview, however
 * produced, must be approved by staff before being shown to the patient.
 */
data class SmilePreviewRequest(
    val id: String,
    val assessmentDraftId: String,
    val interests: Set<SmilePreviewInterest>,
    val sourcePhotoUrl: String?,
    val status: PreviewRequestStatus,
    val generatedImageUrl: String? = null,
    val generationProviderId: String? = null,
    val staffApproved: Boolean = false,
    val createdAtMillis: Long = 0L,
)
