package com.palmettodentalstudio.smile.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Mirrors the `leads` table. Patients can only INSERT (see RLS policies); staff can SELECT/UPDATE. */
@Serializable
data class LeadDto(
    val id: String? = null,
    val source: String,
    val status: String = "NEW",
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String,
    val email: String,
    @SerialName("mobile_phone") val mobilePhone: String,
    @SerialName("preferred_contact_method") val preferredContactMethod: String? = null,
    @SerialName("preferred_language") val preferredLanguage: String = "en",
    @SerialName("patient_status") val patientStatus: String? = null,
    val concerns: List<String> = emptyList(),
    @SerialName("concern_notes") val concernNotes: String = "",
    @SerialName("is_emergency") val isEmergency: Boolean = false,
    @SerialName("emergency_urgency") val emergencyUrgency: String? = null,
    @SerialName("marketing_source") val marketingSource: String? = null,
    @SerialName("assessment_draft_id") val assessmentDraftId: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

/** Mirrors the `assessment_submissions` table: a full JSON snapshot for staff review. */
@Serializable
data class AssessmentSubmissionDto(
    val id: String? = null,
    @SerialName("lead_id") val leadId: String,
    val payload: String,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class SmilePreviewRequestDto(
    val id: String? = null,
    @SerialName("assessment_draft_id") val assessmentDraftId: String,
    @SerialName("lead_id") val leadId: String? = null,
    val interests: List<String> = emptyList(),
    @SerialName("source_photo_url") val sourcePhotoUrl: String? = null,
    val status: String = "QUEUED_FOR_STAFF",
    @SerialName("generated_image_url") val generatedImageUrl: String? = null,
    @SerialName("generation_provider_id") val generationProviderId: String? = null,
    @SerialName("staff_approved") val staffApproved: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class AppointmentDto(
    val id: String? = null,
    @SerialName("lead_id") val leadId: String? = null,
    val status: String = "REQUESTED",
    @SerialName("requested_date") val requestedDate: String? = null,
    @SerialName("confirmed_date") val confirmedDate: String? = null,
    @SerialName("time_of_day_preference") val timeOfDayPreference: String? = null,
    @SerialName("reason_summary") val reasonSummary: String = "",
    @SerialName("is_emergency") val isEmergency: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
)

/** Mirrors `staff_profiles`, which links a Supabase Auth user to a display name and role. */
@Serializable
data class StaffProfileDto(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String,
    val role: String,
)

@Serializable
data class StaffTaskDto(
    val id: String? = null,
    val title: String,
    @SerialName("related_lead_id") val relatedLeadId: String? = null,
    @SerialName("is_complete") val isComplete: Boolean = false,
    @SerialName("due_at") val dueAt: String? = null,
)
