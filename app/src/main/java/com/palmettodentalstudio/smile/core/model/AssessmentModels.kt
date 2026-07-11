package com.palmettodentalstudio.smile.core.model

/**
 * All option enums use a stable [key]-free name (the enum name itself) for
 * persistence/analytics; screens map each entry to a localized string
 * resource rather than storing display text.
 */
enum class ConcernOption {
    WHITEN_TEETH,
    STRAIGHTEN_TEETH,
    CLOSE_GAPS,
    REPAIR_CHIPPED_TOOTH,
    REPAIR_BROKEN_TOOTH,
    IMPROVE_TOOTH_SHAPE,
    REPLACE_MISSING_TOOTH,
    IMPROVE_SEVERAL_TEETH,
    REDUCE_VISIBLE_STAINING,
    ADDRESS_TOOTH_PAIN,
    IMPROVE_OLD_DENTAL_WORK,
    IMPROVE_ENTIRE_SMILE,
    NOT_SURE,
    SOMETHING_ELSE,
}

enum class PriorityOption {
    NATURAL_LOOKING_RESULT,
    MOST_AFFORDABLE_OPTION,
    FASTEST_AVAILABLE_OPTION,
    LONG_LASTING_RESULT,
    MINIMAL_DENTAL_WORK,
    ONE_SPECIFIC_TOOTH,
    ENTIRE_SMILE,
    UNDERSTAND_ALL_OPTIONS,
}

enum class TimelineOption {
    AS_SOON_AS_POSSIBLE,
    WITHIN_ONE_MONTH,
    WITHIN_THREE_MONTHS,
    WITHIN_SIX_MONTHS,
    RESEARCHING_ONLY,
}

enum class AnxietyConcern {
    FEAR_OF_PAIN,
    FEAR_OF_NEEDLES,
    EMBARRASSMENT,
    COST_CONCERNS,
    PREVIOUS_NEGATIVE_EXPERIENCE,
    SENSITIVITY_TO_SOUNDS,
    TROUBLE_STAYING_COMFORTABLE,
    GENERAL_ANXIETY,
    SOMETHING_ELSE,
}

data class DentalHistoryAnswers(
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
    val anxietyConcerns: Set<AnxietyConcern> = emptySet(),
)

enum class PhotoSlotType {
    FULL_SMILE,
    TEETH_TOGETHER_FRONT,
    UPPER_TEETH,
    LOWER_TEETH,
    AREA_OF_CONCERN,
}

enum class PhotoUploadState { NOT_UPLOADED, QUEUED, UPLOADING, UPLOADED, FAILED }

data class AssessmentPhoto(
    val slotType: PhotoSlotType,
    val localUri: String,
    val remoteUrl: String? = null,
    val uploadState: PhotoUploadState = PhotoUploadState.NOT_UPLOADED,
)

enum class SmilePreviewChoice { YES_SHOW_PREVIEW, INFO_ONLY, NOT_SURE }

enum class SmilePreviewInterest {
    WHITER_SMILE,
    STRAIGHTER_APPEARANCE,
    CLOSED_GAPS,
    IMPROVED_TOOTH_SHAPE,
    REPLACED_MISSING_TOOTH_APPEARANCE,
    MORE_EVEN_SMILE,
    NATURAL_VENEER_STYLE_APPEARANCE,
}

enum class PreferredContactMethod { PHONE_CALL, TEXT_MESSAGE, EMAIL }

enum class PatientStatus { NEW_PATIENT, EXISTING_PATIENT }

data class ContactInfo(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val mobilePhone: String = "",
    val preferredContactMethod: PreferredContactMethod? = null,
    val preferredLanguage: AppLanguage = AppLanguage.ENGLISH,
    val patientStatus: PatientStatus? = null,
)

data class AppointmentPreference(
    val preferredDateMillis: Long? = null,
    val preferredTimeOfDay: TimeOfDayPreference? = null,
    val note: String = "",
)

enum class TimeOfDayPreference { MORNING, AFTERNOON, EVENING, NO_PREFERENCE }

/**
 * Aggregate root for the whole "Smile Assessment" flow. Persisted as a Room
 * draft after every step so the patient can resume later without an
 * account, and submitted to Supabase as a Lead once completed.
 */
data class AssessmentDraft(
    val id: String,
    val currentStep: Int = 0,
    val concerns: Set<ConcernOption> = emptySet(),
    val concernNotes: String = "",
    val priorities: Set<PriorityOption> = emptySet(),
    val timeline: TimelineOption? = null,
    val dentalHistory: DentalHistoryAnswers = DentalHistoryAnswers(),
    val photos: List<AssessmentPhoto> = emptyList(),
    val photoConsentGiven: Boolean = false,
    val smilePreviewChoice: SmilePreviewChoice? = null,
    val smilePreviewInterests: Set<SmilePreviewInterest> = emptySet(),
    val contactInfo: ContactInfo = ContactInfo(),
    val appointmentPreference: AppointmentPreference = AppointmentPreference(),
    val marketingSource: String? = null,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L,
    val submittedAtMillis: Long? = null,
) {
    val isSubmitted: Boolean get() = submittedAtMillis != null
}

const val ASSESSMENT_TOTAL_STEPS = 10
const val CONCERN_NOTES_MAX_LENGTH = 1000
