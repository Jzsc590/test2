package com.palmettodentalstudio.smile.core.domain.repository

import com.palmettodentalstudio.smile.core.model.SmilePreviewInterest
import com.palmettodentalstudio.smile.core.model.SmilePreviewRequest

interface PreviewRepository {
    suspend fun submitPreviewRequest(
        assessmentDraftId: String,
        interests: Set<SmilePreviewInterest>,
        sourcePhotoUrl: String?,
    ): Result<String>

    /** Staff-facing queue (staff/previews). */
    suspend fun getPendingPreviewRequests(): Result<List<SmilePreviewRequest>>
    suspend fun approveAndSendPreview(id: String, generatedImageUrl: String?): Result<Unit>
    suspend fun declinePreview(id: String): Result<Unit>
}
