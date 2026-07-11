package com.palmettodentalstudio.smile.core.model

enum class AppointmentStatus { REQUESTED, CONFIRMED, RESCHEDULED, CANCELLED, COMPLETED }

data class Appointment(
    val id: String,
    val leadId: String?,
    val status: AppointmentStatus,
    val requestedDateMillis: Long?,
    val confirmedDateMillis: Long?,
    val timeOfDayPreference: TimeOfDayPreference?,
    val reasonSummary: String,
    val isEmergency: Boolean = false,
)
