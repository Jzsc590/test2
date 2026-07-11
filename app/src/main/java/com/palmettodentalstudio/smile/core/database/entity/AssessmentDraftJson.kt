package com.palmettodentalstudio.smile.core.database.entity

import com.palmettodentalstudio.smile.core.model.AnxietyConcern
import com.palmettodentalstudio.smile.core.model.AppLanguage
import com.palmettodentalstudio.smile.core.model.AppointmentPreference
import com.palmettodentalstudio.smile.core.model.AssessmentDraft
import com.palmettodentalstudio.smile.core.model.AssessmentPhoto
import com.palmettodentalstudio.smile.core.model.ConcernOption
import com.palmettodentalstudio.smile.core.model.ContactInfo
import com.palmettodentalstudio.smile.core.model.DentalHistoryAnswers
import com.palmettodentalstudio.smile.core.model.PatientStatus
import com.palmettodentalstudio.smile.core.model.PhotoSlotType
import com.palmettodentalstudio.smile.core.model.PhotoUploadState
import com.palmettodentalstudio.smile.core.model.PreferredContactMethod
import com.palmettodentalstudio.smile.core.model.PriorityOption
import com.palmettodentalstudio.smile.core.model.SmilePreviewChoice
import com.palmettodentalstudio.smile.core.model.SmilePreviewInterest
import com.palmettodentalstudio.smile.core.model.TimeOfDayPreference
import com.palmettodentalstudio.smile.core.model.TimelineOption
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * JSON-serializable mirror of [AssessmentDraft] used only for local
 * persistence (see [AssessmentDraftEntity.payloadJson]). Enums are stored by
 * name so the schema tolerates adding new options without a migration.
 */
@Serializable
data class AssessmentDraftJson(
    val concerns: Set<String> = emptySet(),
    val concernNotes: String = "",
    val priorities: Set<String> = emptySet(),
    val timeline: String? = null,
    val hasPain: Boolean? = null,
    val painSeverity: Int = 0,
    val hasSwelling: Boolean? = null,
    val hasActiveBleeding: Boolean? = null,
    val hasBrokenTooth: Boolean? = null,
    val toothKnockedOut: Boolean? = null,
    val recentTrauma: Boolean? = null,
    val seeingAnotherDentist: Boolean? = null,
    val hasExistingTreatmentPlan: Boolean? = null,
    val hasDentalInsurance: Boolean? = null,
    val interestedInPaymentPlans: Boolean? = null,
    val hasDentalAnxiety: Boolean? = null,
    val anxietyConcerns: Set<String> = emptySet(),
    val photos: List<PhotoJson> = emptyList(),
    val photoConsentGiven: Boolean = false,
    val smilePreviewChoice: String? = null,
    val smilePreviewInterests: Set<String> = emptySet(),
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val mobilePhone: String = "",
    val preferredContactMethod: String? = null,
    val preferredLanguage: String = AppLanguage.ENGLISH.tag,
    val patientStatus: String? = null,
    val preferredDateMillis: Long? = null,
    val preferredTimeOfDay: String? = null,
    val appointmentNote: String = "",
    val marketingSource: String? = null,
) {
    @Serializable
    data class PhotoJson(
        val slotType: String,
        val localUri: String,
        val remoteUrl: String? = null,
        val uploadState: String = PhotoUploadState.NOT_UPLOADED.name,
    )

    companion object {
        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

        fun encode(draft: AssessmentDraft): String = json.encodeToString(serializer(), draft.toJsonDto())

        fun decode(payload: String): AssessmentDraftJson = json.decodeFromString(serializer(), payload)
    }
}

private fun <T : Enum<T>> Set<T>.namesOf(): Set<String> = map { it.name }.toSet()

private inline fun <reified T : Enum<T>> Set<String>.toEnumSet(): Set<T> =
    mapNotNull { name -> enumValues<T>().firstOrNull { it.name == name } }.toSet()

private inline fun <reified T : Enum<T>> String?.toEnumOrNull(): T? =
    this?.let { name -> enumValues<T>().firstOrNull { it.name == name } }

fun AssessmentDraft.toJsonDto(): AssessmentDraftJson = AssessmentDraftJson(
    concerns = concerns.namesOf(),
    concernNotes = concernNotes,
    priorities = priorities.namesOf(),
    timeline = timeline?.name,
    hasPain = dentalHistory.hasPain,
    painSeverity = dentalHistory.painSeverity,
    hasSwelling = dentalHistory.hasSwelling,
    hasActiveBleeding = dentalHistory.hasActiveBleeding,
    hasBrokenTooth = dentalHistory.hasBrokenTooth,
    toothKnockedOut = dentalHistory.toothKnockedOut,
    recentTrauma = dentalHistory.recentTrauma,
    seeingAnotherDentist = dentalHistory.seeingAnotherDentist,
    hasExistingTreatmentPlan = dentalHistory.hasExistingTreatmentPlan,
    hasDentalInsurance = dentalHistory.hasDentalInsurance,
    interestedInPaymentPlans = dentalHistory.interestedInPaymentPlans,
    hasDentalAnxiety = dentalHistory.hasDentalAnxiety,
    anxietyConcerns = dentalHistory.anxietyConcerns.namesOf(),
    photos = photos.map {
        AssessmentDraftJson.PhotoJson(
            slotType = it.slotType.name,
            localUri = it.localUri,
            remoteUrl = it.remoteUrl,
            uploadState = it.uploadState.name,
        )
    },
    photoConsentGiven = photoConsentGiven,
    smilePreviewChoice = smilePreviewChoice?.name,
    smilePreviewInterests = smilePreviewInterests.namesOf(),
    firstName = contactInfo.firstName,
    lastName = contactInfo.lastName,
    email = contactInfo.email,
    mobilePhone = contactInfo.mobilePhone,
    preferredContactMethod = contactInfo.preferredContactMethod?.name,
    preferredLanguage = contactInfo.preferredLanguage.tag,
    patientStatus = contactInfo.patientStatus?.name,
    preferredDateMillis = appointmentPreference.preferredDateMillis,
    preferredTimeOfDay = appointmentPreference.preferredTimeOfDay?.name,
    appointmentNote = appointmentPreference.note,
    marketingSource = marketingSource,
)

fun AssessmentDraftJson.toDomain(
    id: String,
    currentStep: Int,
    createdAtMillis: Long,
    updatedAtMillis: Long,
    submittedAtMillis: Long?,
): AssessmentDraft = AssessmentDraft(
    id = id,
    currentStep = currentStep,
    concerns = concerns.toEnumSet<ConcernOption>(),
    concernNotes = concernNotes,
    priorities = priorities.toEnumSet<PriorityOption>(),
    timeline = timeline.toEnumOrNull<TimelineOption>(),
    dentalHistory = DentalHistoryAnswers(
        hasPain = hasPain,
        painSeverity = painSeverity,
        hasSwelling = hasSwelling,
        hasActiveBleeding = hasActiveBleeding,
        hasBrokenTooth = hasBrokenTooth,
        toothKnockedOut = toothKnockedOut,
        recentTrauma = recentTrauma,
        seeingAnotherDentist = seeingAnotherDentist,
        hasExistingTreatmentPlan = hasExistingTreatmentPlan,
        hasDentalInsurance = hasDentalInsurance,
        interestedInPaymentPlans = interestedInPaymentPlans,
        hasDentalAnxiety = hasDentalAnxiety,
        anxietyConcerns = anxietyConcerns.toEnumSet<AnxietyConcern>(),
    ),
    photos = photos.map {
        AssessmentPhoto(
            slotType = it.slotType.toEnumOrNull<PhotoSlotType>() ?: PhotoSlotType.FULL_SMILE,
            localUri = it.localUri,
            remoteUrl = it.remoteUrl,
            uploadState = it.uploadState.toEnumOrNull<PhotoUploadState>() ?: PhotoUploadState.NOT_UPLOADED,
        )
    },
    photoConsentGiven = photoConsentGiven,
    smilePreviewChoice = smilePreviewChoice.toEnumOrNull<SmilePreviewChoice>(),
    smilePreviewInterests = smilePreviewInterests.toEnumSet<SmilePreviewInterest>(),
    contactInfo = ContactInfo(
        firstName = firstName,
        lastName = lastName,
        email = email,
        mobilePhone = mobilePhone,
        preferredContactMethod = preferredContactMethod.toEnumOrNull<PreferredContactMethod>(),
        preferredLanguage = AppLanguage.fromTag(preferredLanguage),
        patientStatus = patientStatus.toEnumOrNull<PatientStatus>(),
    ),
    appointmentPreference = AppointmentPreference(
        preferredDateMillis = preferredDateMillis,
        preferredTimeOfDay = preferredTimeOfDay.toEnumOrNull<TimeOfDayPreference>(),
        note = appointmentNote,
    ),
    marketingSource = marketingSource,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis,
    submittedAtMillis = submittedAtMillis,
)

fun AssessmentDraftEntity.toDomain(): AssessmentDraft =
    AssessmentDraftJson.decode(payloadJson).toDomain(
        id = id,
        currentStep = currentStep,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis,
        submittedAtMillis = submittedAtMillis,
    )

fun AssessmentDraft.toEntity(): AssessmentDraftEntity = AssessmentDraftEntity(
    id = id,
    currentStep = currentStep,
    payloadJson = AssessmentDraftJson.encode(this),
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis,
    submittedAtMillis = submittedAtMillis,
)
