package com.palmettodentalstudio.smile.core.data.repository

import com.palmettodentalstudio.smile.core.data.remote.dto.LeadDto
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.domain.repository.LeadRepository
import com.palmettodentalstudio.smile.core.model.AppLanguage
import com.palmettodentalstudio.smile.core.model.ConcernOption
import com.palmettodentalstudio.smile.core.model.ContactInfo
import com.palmettodentalstudio.smile.core.model.EmergencyUrgency
import com.palmettodentalstudio.smile.core.model.Lead
import com.palmettodentalstudio.smile.core.model.LeadSource
import com.palmettodentalstudio.smile.core.model.LeadStatus
import com.palmettodentalstudio.smile.core.model.PatientStatus
import com.palmettodentalstudio.smile.core.model.PreferredContactMethod
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Staff-facing lead queue. Requires an authenticated staff session — RLS on
 * the `leads` table (see supabase/schema.sql) rejects SELECT/UPDATE for the
 * anonymous role, so these calls only succeed once
 * [com.palmettodentalstudio.smile.core.domain.repository.StaffAuthRepository]
 * has signed the user in.
 */
@Singleton
class LeadRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
) : LeadRepository {

    override suspend fun getLeads(): Result<List<Lead>> = safeApiCall {
        supabaseClient.postgrest.from("leads")
            .select { order("created_at", Order.DESCENDING) }
            .decodeList<LeadDto>()
            .map { it.toDomain() }
    }

    override suspend fun getLeadById(id: String): Result<Lead?> = safeApiCall {
        supabaseClient.postgrest.from("leads")
            .select { filter { eq("id", id) } }
            .decodeSingleOrNull<LeadDto>()
            ?.toDomain()
    }

    override suspend fun updateLeadStatus(id: String, status: LeadStatus): Result<Unit> = safeApiCall {
        supabaseClient.postgrest.from("leads").update(LeadStatusUpdate(status.name)) {
            filter { eq("id", id) }
        }
        Unit
    }

    @Serializable
    private data class LeadStatusUpdate(@SerialName("status") val status: String)

    private fun LeadDto.toDomain(): Lead = Lead(
        id = requireNotNull(id),
        source = runCatching { LeadSource.valueOf(source) }.getOrDefault(LeadSource.SMILE_ASSESSMENT),
        status = runCatching { LeadStatus.valueOf(status) }.getOrDefault(LeadStatus.NEW),
        contactInfo = ContactInfo(
            firstName = firstName,
            lastName = lastName,
            email = email,
            mobilePhone = mobilePhone,
            preferredContactMethod = preferredContactMethod?.let { runCatching { PreferredContactMethod.valueOf(it) }.getOrNull() },
            preferredLanguage = AppLanguage.fromTag(preferredLanguage),
            patientStatus = patientStatus?.let { runCatching { PatientStatus.valueOf(it) }.getOrNull() },
        ),
        concerns = concerns.mapNotNull { runCatching { ConcernOption.valueOf(it) }.getOrNull() }.toSet(),
        concernNotes = concernNotes,
        isEmergency = isEmergency,
        emergencyUrgency = emergencyUrgency?.let { runCatching { EmergencyUrgency.valueOf(it) }.getOrNull() },
        marketingSource = marketingSource,
        createdAtMillis = createdAt?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() } ?: 0L,
        assessmentDraftId = assessmentDraftId,
    )
}
