package com.palmettodentalstudio.smile.core.domain.repository

import com.palmettodentalstudio.smile.core.model.AssessmentDraft
import kotlinx.coroutines.flow.Flow

interface AssessmentRepository {
    fun observeDraft(id: String): Flow<AssessmentDraft?>
    fun observeMostRecentUnsubmittedDraft(): Flow<AssessmentDraft?>
    suspend fun getDraft(id: String): AssessmentDraft?
    suspend fun createDraft(marketingSource: String?): AssessmentDraft
    suspend fun saveDraft(draft: AssessmentDraft)
    suspend fun deleteDraft(id: String)

    /** Submits the completed draft as a Lead in Supabase. Returns the created lead id. */
    suspend fun submitDraft(draft: AssessmentDraft): Result<String>
}
