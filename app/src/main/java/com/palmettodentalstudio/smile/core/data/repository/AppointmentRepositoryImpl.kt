package com.palmettodentalstudio.smile.core.data.repository

import com.palmettodentalstudio.smile.core.data.remote.dto.AppointmentDto
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.domain.repository.AppointmentRepository
import com.palmettodentalstudio.smile.core.model.Appointment
import com.palmettodentalstudio.smile.core.model.AppointmentPreference
import com.palmettodentalstudio.smile.core.model.AppointmentStatus
import com.palmettodentalstudio.smile.core.model.TimeOfDayPreference
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppointmentRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
) : AppointmentRepository {

    override suspend fun getAppointments(): Result<List<Appointment>> = safeApiCall {
        supabaseClient.postgrest.from("appointments")
            .select()
            .decodeList<AppointmentDto>()
            .map { it.toDomain() }
    }

    override suspend fun getAppointmentById(id: String): Result<Appointment?> = safeApiCall {
        supabaseClient.postgrest.from("appointments")
            .select { filter { eq("id", id) } }
            .decodeSingleOrNull<AppointmentDto>()
            ?.toDomain()
    }

    override suspend fun requestAppointment(
        leadId: String?,
        preference: AppointmentPreference,
        reasonSummary: String,
        isEmergency: Boolean,
    ): Result<String> = safeApiCall {
        val dto = AppointmentDto(
            leadId = leadId,
            requestedDate = preference.preferredDateMillis?.let {
                DateTimeFormatter.ISO_LOCAL_DATE.format(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC))
            },
            timeOfDayPreference = preference.preferredTimeOfDay?.name,
            reasonSummary = reasonSummary,
            isEmergency = isEmergency,
        )
        val inserted = supabaseClient.postgrest.from("appointments")
            .insert(dto) { select() }
            .decodeSingle<AppointmentDto>()
        requireNotNull(inserted.id) { "Supabase did not return an appointment id" }
    }

    private fun AppointmentDto.toDomain(): Appointment = Appointment(
        id = requireNotNull(id),
        leadId = leadId,
        status = runCatching { AppointmentStatus.valueOf(status) }.getOrDefault(AppointmentStatus.REQUESTED),
        requestedDateMillis = requestedDate?.toEpochMillisOrNull(),
        confirmedDateMillis = confirmedDate?.toEpochMillisOrNull(),
        timeOfDayPreference = timeOfDayPreference?.let { runCatching { TimeOfDayPreference.valueOf(it) }.getOrNull() },
        reasonSummary = reasonSummary,
        isEmergency = isEmergency,
    )

    private fun String.toEpochMillisOrNull(): Long? =
        runCatching { java.time.LocalDate.parse(this).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }.getOrNull()
}
