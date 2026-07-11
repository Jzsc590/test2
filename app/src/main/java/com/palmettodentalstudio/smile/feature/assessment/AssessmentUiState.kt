package com.palmettodentalstudio.smile.feature.assessment

import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.domain.repository.PhotoUploadRecord
import com.palmettodentalstudio.smile.core.domain.usecase.EducationalOptionGroup
import com.palmettodentalstudio.smile.core.model.AssessmentDraft
import com.palmettodentalstudio.smile.core.model.FinancingConfig
import com.palmettodentalstudio.smile.core.model.PricingItem

data class AssessmentUiState(
    val draft: AssessmentDraft? = null,
    val isLoading: Boolean = true,
    val photoUploads: List<PhotoUploadRecord> = emptyList(),
    val educationalOptions: List<EducationalOptionGroup> = emptyList(),
    val pricingItems: DataState<List<PricingItem>> = DataState.Idle,
    val financingConfig: FinancingConfig = FinancingConfig(),
    val isSubmittingPreview: Boolean = false,
    val previewSubmitted: Boolean = false,
    val isSubmittingAssessment: Boolean = false,
    val submitError: String? = null,
    val submittedLeadId: String? = null,
    val photoError: PhotoError? = null,
) {
    val safeDraft: AssessmentDraft get() = draft ?: AssessmentDraft(id = "")
}

enum class PhotoError { UNSUPPORTED_TYPE, TOO_LARGE, UNKNOWN }
