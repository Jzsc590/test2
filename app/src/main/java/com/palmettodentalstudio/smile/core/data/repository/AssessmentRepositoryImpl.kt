package com.palmettodentalstudio.smile.core.data.repository

import com.palmettodentalstudio.smile.core.data.remote.dto.AssessmentSubmissionDto
import com.palmettodentalstudio.smile.core.data.remote.dto.LeadDto
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.database.dao.AssessmentDraftDao
import com.palmettodentalstudio.smile.core.database.entity.AssessmentDraftJson
import com.palmettodentalstudio.smile.core.database.entity.toDomain
import com.palmettodentalstudio.smile.core.database.entity.toEntity
import com.palmettodentalstudio.smile.core.domain.repository.AssessmentRepository
import com.palmettodentalstudio.smile.core.model.AssessmentDraft
import com.palmettodentalstudio.smile.core.model.LeadSource
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssessmentRepositoryImpl @Inject constructor(
    private val dao: AssessmentDraftDao,
    private val supabaseClient: SupabaseClient,
) : AssessmentRepository {

    override fun observeDraft(id: String): Flow<AssessmentDraft?> =
        dao.observe(id).map { it?.toDomain() }

    override fun observeMostRecentUnsubmittedDraft(): Flow<AssessmentDraft?> =
        dao.observeMostRecentUnsubmitted().map { it?.toDomain() }

    override suspend fun getDraft(id: String): AssessmentDraft? = dao.getById(id)?.toDomain()

    override suspend fun createDraft(marketingSource: String?): AssessmentDraft {
        val now = System.currentTimeMillis()
        val draft = AssessmentDraft(
            id = UUID.randomUUID().toString(),
            createdAtMillis = now,
            updatedAtMillis = now,
            marketingSource = marketingSource,
        )
        dao.upsert(draft.toEntity())
        return draft
    }

    override suspend fun saveDraft(draft: AssessmentDraft) {
        dao.upsert(draft.copy(updatedAtMillis = System.currentTimeMillis()).toEntity())
    }

    override suspend fun deleteDraft(id: String) {
        dao.deleteById(id)
    }

    override suspend fun submitDraft(draft: AssessmentDraft): Result<String> = safeApiCall {
        val leadDto = LeadDto(
            source = LeadSource.SMILE_ASSESSMENT.name,
            firstName = draft.contactInfo.firstName,
            lastName = draft.contactInfo.lastName,
            email = draft.contactInfo.email,
            mobilePhone = draft.contactInfo.mobilePhone,
            preferredContactMethod = draft.contactInfo.preferredContactMethod?.name,
            preferredLanguage = draft.contactInfo.preferredLanguage.tag,
            patientStatus = draft.contactInfo.patientStatus?.name,
            concerns = draft.concerns.map { it.name },
            concernNotes = draft.concernNotes,
            marketingSource = draft.marketingSource,
            assessmentDraftId = draft.id,
        )

        val insertedLead = supabaseClient.postgrest.from("leads")
            .insert(leadDto) { select() }
            .decodeSingle<LeadDto>()

        val leadId = requireNotNull(insertedLead.id) { "Supabase did not return a lead id" }

        supabaseClient.postgrest.from("assessment_submissions").insert(
            AssessmentSubmissionDto(
                leadId = leadId,
                payload = Json.encodeToString(AssessmentDraftJson.serializer(), draft.toJsonDto()),
            ),
        )

        val submitted = draft.copy(submittedAtMillis = System.currentTimeMillis())
        dao.upsert(submitted.toEntity())

        leadId
    }
}
