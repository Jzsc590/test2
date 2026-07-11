package com.palmettodentalstudio.smile.core.data.repository

import com.palmettodentalstudio.smile.core.data.remote.dto.LeadDto
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.domain.repository.EmergencyRepository
import com.palmettodentalstudio.smile.core.model.ContactInfo
import com.palmettodentalstudio.smile.core.model.EmergencyAnswers
import com.palmettodentalstudio.smile.core.model.EmergencyTriageResult
import com.palmettodentalstudio.smile.core.model.LeadSource
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmergencyRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
) : EmergencyRepository {

    override suspend fun submitEmergencyLead(
        contactInfo: ContactInfo,
        answers: EmergencyAnswers,
        result: EmergencyTriageResult,
        notes: String,
    ): Result<String> = safeApiCall {
        val dto = LeadDto(
            source = LeadSource.EMERGENCY_TRIAGE.name,
            firstName = contactInfo.firstName,
            lastName = contactInfo.lastName,
            email = contactInfo.email,
            mobilePhone = contactInfo.mobilePhone,
            preferredContactMethod = contactInfo.preferredContactMethod?.name,
            preferredLanguage = contactInfo.preferredLanguage.tag,
            patientStatus = contactInfo.patientStatus?.name,
            concernNotes = notes,
            isEmergency = true,
            emergencyUrgency = result.urgency.name,
        )
        val inserted = supabaseClient.postgrest.from("leads")
            .insert(dto) { select() }
            .decodeSingle<LeadDto>()
        requireNotNull(inserted.id) { "Supabase did not return a lead id" }
    }
}
