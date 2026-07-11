package com.palmettodentalstudio.smile.core.model

enum class LeadStatus { NEW, CONTACTED, SCHEDULED, COMPLETED, NOT_INTERESTED }

enum class LeadSource { SMILE_ASSESSMENT, EMERGENCY_TRIAGE, ASK_A_QUESTION, APPOINTMENT_REQUEST }

/**
 * What staff see in the lead-management queue (staff/leads, staff/lead/{id}).
 * Built from a submitted [AssessmentDraft] or emergency/contact submission.
 */
data class Lead(
    val id: String,
    val source: LeadSource,
    val status: LeadStatus,
    val contactInfo: ContactInfo,
    val concerns: Set<ConcernOption> = emptySet(),
    val concernNotes: String = "",
    val isEmergency: Boolean = false,
    val emergencyUrgency: EmergencyUrgency? = null,
    val marketingSource: String? = null,
    val createdAtMillis: Long = 0L,
    val assessmentDraftId: String? = null,
)
