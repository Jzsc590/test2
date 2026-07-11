package com.palmettodentalstudio.smile.core.domain.repository

import com.palmettodentalstudio.smile.core.model.Appointment
import com.palmettodentalstudio.smile.core.model.AppointmentPreference
import com.palmettodentalstudio.smile.core.model.ContactInfo
import com.palmettodentalstudio.smile.core.model.EmergencyAnswers
import com.palmettodentalstudio.smile.core.model.EmergencyTriageResult
import com.palmettodentalstudio.smile.core.model.Lead
import com.palmettodentalstudio.smile.core.model.LeadStatus

interface EmergencyRepository {
    suspend fun submitEmergencyLead(
        contactInfo: ContactInfo,
        answers: EmergencyAnswers,
        result: EmergencyTriageResult,
        notes: String,
    ): Result<String>
}

interface AppointmentRepository {
    suspend fun getAppointments(): Result<List<Appointment>>
    suspend fun getAppointmentById(id: String): Result<Appointment?>
    suspend fun requestAppointment(
        leadId: String?,
        preference: AppointmentPreference,
        reasonSummary: String,
        isEmergency: Boolean,
    ): Result<String>
}

/** Staff-facing lead management (staff/leads, staff/lead/{id}). Requires an authenticated staff session. */
interface LeadRepository {
    suspend fun getLeads(): Result<List<Lead>>
    suspend fun getLeadById(id: String): Result<Lead?>
    suspend fun updateLeadStatus(id: String, status: LeadStatus): Result<Unit>
}
