package com.palmettodentalstudio.smile.core.ui.labels

import androidx.annotation.StringRes
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.domain.usecase.TreatmentPossibility
import com.palmettodentalstudio.smile.core.model.AnxietyConcern
import com.palmettodentalstudio.smile.core.model.AppointmentStatus
import com.palmettodentalstudio.smile.core.model.ConcernOption
import com.palmettodentalstudio.smile.core.model.EmergencyUrgency
import com.palmettodentalstudio.smile.core.model.LeadSource
import com.palmettodentalstudio.smile.core.model.LeadStatus
import com.palmettodentalstudio.smile.core.model.PatientStatus
import com.palmettodentalstudio.smile.core.model.PhotoSlotType
import com.palmettodentalstudio.smile.core.model.PreferredContactMethod
import com.palmettodentalstudio.smile.core.model.PricingCategory
import com.palmettodentalstudio.smile.core.model.PricingUnit
import com.palmettodentalstudio.smile.core.model.PriorityOption
import com.palmettodentalstudio.smile.core.model.ServiceCategory
import com.palmettodentalstudio.smile.core.model.SmilePreviewChoice
import com.palmettodentalstudio.smile.core.model.SmilePreviewInterest
import com.palmettodentalstudio.smile.core.model.TimeOfDayPreference
import com.palmettodentalstudio.smile.core.model.TimelineOption

/**
 * Every enum defined in core/model that is shown directly to the patient
 * maps to a string resource here, rather than screens hard-coding display
 * text — keeps English/Spanish copy centralized in strings.xml.
 */

@StringRes
fun ConcernOption.labelRes(): Int = when (this) {
    ConcernOption.WHITEN_TEETH -> R.string.concern_whiten_teeth
    ConcernOption.STRAIGHTEN_TEETH -> R.string.concern_straighten_teeth
    ConcernOption.CLOSE_GAPS -> R.string.concern_close_gaps
    ConcernOption.REPAIR_CHIPPED_TOOTH -> R.string.concern_repair_chipped_tooth
    ConcernOption.REPAIR_BROKEN_TOOTH -> R.string.concern_repair_broken_tooth
    ConcernOption.IMPROVE_TOOTH_SHAPE -> R.string.concern_improve_tooth_shape
    ConcernOption.REPLACE_MISSING_TOOTH -> R.string.concern_replace_missing_tooth
    ConcernOption.IMPROVE_SEVERAL_TEETH -> R.string.concern_improve_several_teeth
    ConcernOption.REDUCE_VISIBLE_STAINING -> R.string.concern_reduce_visible_staining
    ConcernOption.ADDRESS_TOOTH_PAIN -> R.string.concern_address_tooth_pain
    ConcernOption.IMPROVE_OLD_DENTAL_WORK -> R.string.concern_improve_old_dental_work
    ConcernOption.IMPROVE_ENTIRE_SMILE -> R.string.concern_improve_entire_smile
    ConcernOption.NOT_SURE -> R.string.concern_not_sure
    ConcernOption.SOMETHING_ELSE -> R.string.concern_something_else
}

@StringRes
fun PriorityOption.labelRes(): Int = when (this) {
    PriorityOption.NATURAL_LOOKING_RESULT -> R.string.priority_natural_looking_result
    PriorityOption.MOST_AFFORDABLE_OPTION -> R.string.priority_most_affordable_option
    PriorityOption.FASTEST_AVAILABLE_OPTION -> R.string.priority_fastest_available_option
    PriorityOption.LONG_LASTING_RESULT -> R.string.priority_long_lasting_result
    PriorityOption.MINIMAL_DENTAL_WORK -> R.string.priority_minimal_dental_work
    PriorityOption.ONE_SPECIFIC_TOOTH -> R.string.priority_one_specific_tooth
    PriorityOption.ENTIRE_SMILE -> R.string.priority_entire_smile
    PriorityOption.UNDERSTAND_ALL_OPTIONS -> R.string.priority_understand_all_options
}

@StringRes
fun TimelineOption.labelRes(): Int = when (this) {
    TimelineOption.AS_SOON_AS_POSSIBLE -> R.string.timeline_as_soon_as_possible
    TimelineOption.WITHIN_ONE_MONTH -> R.string.timeline_within_one_month
    TimelineOption.WITHIN_THREE_MONTHS -> R.string.timeline_within_three_months
    TimelineOption.WITHIN_SIX_MONTHS -> R.string.timeline_within_six_months
    TimelineOption.RESEARCHING_ONLY -> R.string.timeline_researching_only
}

@StringRes
fun AnxietyConcern.labelRes(): Int = when (this) {
    AnxietyConcern.FEAR_OF_PAIN -> R.string.anxiety_fear_of_pain
    AnxietyConcern.FEAR_OF_NEEDLES -> R.string.anxiety_fear_of_needles
    AnxietyConcern.EMBARRASSMENT -> R.string.anxiety_embarrassment
    AnxietyConcern.COST_CONCERNS -> R.string.anxiety_cost_concerns
    AnxietyConcern.PREVIOUS_NEGATIVE_EXPERIENCE -> R.string.anxiety_previous_negative_experience
    AnxietyConcern.SENSITIVITY_TO_SOUNDS -> R.string.anxiety_sensitivity_to_sounds
    AnxietyConcern.TROUBLE_STAYING_COMFORTABLE -> R.string.anxiety_trouble_staying_comfortable
    AnxietyConcern.GENERAL_ANXIETY -> R.string.anxiety_general_anxiety
    AnxietyConcern.SOMETHING_ELSE -> R.string.anxiety_something_else
}

@StringRes
fun SmilePreviewChoice.labelRes(): Int = when (this) {
    SmilePreviewChoice.YES_SHOW_PREVIEW -> R.string.preview_choice_yes_show_preview
    SmilePreviewChoice.INFO_ONLY -> R.string.preview_choice_info_only
    SmilePreviewChoice.NOT_SURE -> R.string.preview_choice_not_sure
}

@StringRes
fun SmilePreviewInterest.labelRes(): Int = when (this) {
    SmilePreviewInterest.WHITER_SMILE -> R.string.preview_interest_whiter_smile
    SmilePreviewInterest.STRAIGHTER_APPEARANCE -> R.string.preview_interest_straighter_appearance
    SmilePreviewInterest.CLOSED_GAPS -> R.string.preview_interest_closed_gaps
    SmilePreviewInterest.IMPROVED_TOOTH_SHAPE -> R.string.preview_interest_improved_tooth_shape
    SmilePreviewInterest.REPLACED_MISSING_TOOTH_APPEARANCE -> R.string.preview_interest_replaced_missing_tooth_appearance
    SmilePreviewInterest.MORE_EVEN_SMILE -> R.string.preview_interest_more_even_smile
    SmilePreviewInterest.NATURAL_VENEER_STYLE_APPEARANCE -> R.string.preview_interest_natural_veneer_style_appearance
}

@StringRes
fun TreatmentPossibility.labelRes(): Int = when (this) {
    TreatmentPossibility.PROFESSIONAL_IN_OFFICE_WHITENING -> R.string.possibility_professional_in_office_whitening
    TreatmentPossibility.DENTIST_SUPERVISED_TAKE_HOME_WHITENING -> R.string.possibility_dentist_supervised_take_home_whitening
    TreatmentPossibility.CLEANING_AND_STAIN_REMOVAL -> R.string.possibility_cleaning_and_stain_removal
    TreatmentPossibility.RESTORATIVE_OPTIONS_FOR_DISCOLORATION -> R.string.possibility_restorative_options_for_discoloration
    TreatmentPossibility.DENTAL_BONDING -> R.string.possibility_dental_bonding
    TreatmentPossibility.PORCELAIN_VENEERS -> R.string.possibility_porcelain_veneers
    TreatmentPossibility.CLEAR_ALIGNERS -> R.string.possibility_clear_aligners
    TreatmentPossibility.COMBINATION_OF_TREATMENTS -> R.string.possibility_combination_of_treatments
    TreatmentPossibility.DENTAL_IMPLANT -> R.string.possibility_dental_implant
    TreatmentPossibility.DENTAL_BRIDGE -> R.string.possibility_dental_bridge
    TreatmentPossibility.REMOVABLE_PARTIAL_DENTURE -> R.string.possibility_removable_partial_denture
    TreatmentPossibility.OTHER_OPTIONS_AFTER_EXAMINATION -> R.string.possibility_other_options_after_examination
    TreatmentPossibility.DENTAL_EXAMINATION -> R.string.possibility_dental_examination
    TreatmentPossibility.XRAYS -> R.string.possibility_xrays
    TreatmentPossibility.FILLING -> R.string.possibility_filling
    TreatmentPossibility.CROWN -> R.string.possibility_crown
    TreatmentPossibility.ROOT_CANAL_TREATMENT -> R.string.possibility_root_canal_treatment
    TreatmentPossibility.EXTRACTION -> R.string.possibility_extraction
    TreatmentPossibility.OTHER_CARE_DEPENDING_ON_CAUSE -> R.string.possibility_other_care_depending_on_cause
}

@StringRes
fun PreferredContactMethod.labelRes(): Int = when (this) {
    PreferredContactMethod.PHONE_CALL -> R.string.contact_method_phone_call
    PreferredContactMethod.TEXT_MESSAGE -> R.string.contact_method_text_message
    PreferredContactMethod.EMAIL -> R.string.contact_method_email
}

@StringRes
fun PatientStatus.labelRes(): Int = when (this) {
    PatientStatus.NEW_PATIENT -> R.string.patient_status_new_patient
    PatientStatus.EXISTING_PATIENT -> R.string.patient_status_existing_patient
}

@StringRes
fun TimeOfDayPreference.labelRes(): Int = when (this) {
    TimeOfDayPreference.MORNING -> R.string.time_of_day_morning
    TimeOfDayPreference.AFTERNOON -> R.string.time_of_day_afternoon
    TimeOfDayPreference.EVENING -> R.string.time_of_day_evening
    TimeOfDayPreference.NO_PREFERENCE -> R.string.time_of_day_no_preference
}

@StringRes
fun LeadStatus.labelRes(): Int = when (this) {
    LeadStatus.NEW -> R.string.lead_status_new
    LeadStatus.CONTACTED -> R.string.lead_status_contacted
    LeadStatus.SCHEDULED -> R.string.lead_status_scheduled
    LeadStatus.COMPLETED -> R.string.lead_status_completed
    LeadStatus.NOT_INTERESTED -> R.string.lead_status_not_interested
}

@StringRes
fun LeadSource.labelRes(): Int = when (this) {
    LeadSource.SMILE_ASSESSMENT -> R.string.lead_source_smile_assessment
    LeadSource.EMERGENCY_TRIAGE -> R.string.lead_source_emergency_triage
    LeadSource.ASK_A_QUESTION -> R.string.lead_source_ask_a_question
    LeadSource.APPOINTMENT_REQUEST -> R.string.lead_source_appointment_request
}

@StringRes
fun AppointmentStatus.labelRes(): Int = when (this) {
    AppointmentStatus.REQUESTED -> R.string.appointment_status_requested
    AppointmentStatus.CONFIRMED -> R.string.appointment_status_confirmed
    AppointmentStatus.RESCHEDULED -> R.string.appointment_status_rescheduled
    AppointmentStatus.CANCELLED -> R.string.appointment_status_cancelled
    AppointmentStatus.COMPLETED -> R.string.appointment_status_completed
}

@StringRes
fun ServiceCategory.labelRes(): Int = when (this) {
    ServiceCategory.COSMETIC -> R.string.service_category_cosmetic
    ServiceCategory.RESTORATIVE -> R.string.service_category_restorative
    ServiceCategory.PREVENTIVE -> R.string.service_category_preventive
    ServiceCategory.IMPLANTS -> R.string.service_category_implants
    ServiceCategory.EMERGENCY -> R.string.service_category_emergency
    ServiceCategory.ORTHODONTIC -> R.string.service_category_orthodontic
}

@StringRes
fun EmergencyUrgency.titleRes(): Int = when (this) {
    EmergencyUrgency.SEEK_IMMEDIATE_CARE -> R.string.emergency_result_seek_immediate_care_title
    EmergencyUrgency.CONTACT_OFFICE_TODAY -> R.string.emergency_result_contact_office_today_title
    EmergencyUrgency.SCHEDULE_SOON -> R.string.emergency_result_schedule_soon_title
    EmergencyUrgency.NOT_LIKELY_EMERGENCY -> R.string.emergency_result_not_likely_emergency_title
}

@StringRes
fun EmergencyUrgency.bodyRes(): Int = when (this) {
    EmergencyUrgency.SEEK_IMMEDIATE_CARE -> R.string.emergency_result_seek_immediate_care_body
    EmergencyUrgency.CONTACT_OFFICE_TODAY -> R.string.emergency_result_contact_office_today_body
    EmergencyUrgency.SCHEDULE_SOON -> R.string.emergency_result_schedule_soon_body
    EmergencyUrgency.NOT_LIKELY_EMERGENCY -> R.string.emergency_result_not_likely_emergency_body
}

@StringRes
fun PricingCategory.labelRes(): Int = when (this) {
    PricingCategory.PROFESSIONAL_WHITENING -> R.string.pricing_category_professional_whitening
    PricingCategory.DENTAL_BONDING -> R.string.pricing_category_dental_bonding
    PricingCategory.PORCELAIN_VENEERS -> R.string.pricing_category_porcelain_veneers
    PricingCategory.CLEAR_ALIGNERS -> R.string.pricing_category_clear_aligners
    PricingCategory.DENTAL_IMPLANT -> R.string.pricing_category_dental_implant
    PricingCategory.CROWN -> R.string.pricing_category_crown
    PricingCategory.BRIDGE -> R.string.pricing_category_bridge
    PricingCategory.EMERGENCY_EXAMINATION -> R.string.pricing_category_emergency_examination
    PricingCategory.NEW_PATIENT_EXAMINATION -> R.string.pricing_category_new_patient_examination
    PricingCategory.CLEANING -> R.string.pricing_category_cleaning
}

@StringRes
fun PricingUnit.labelRes(): Int = when (this) {
    PricingUnit.FLAT -> R.string.pricing_unit_flat
    PricingUnit.PER_TOOTH -> R.string.pricing_unit_per_tooth
    PricingUnit.PER_ARCH -> R.string.pricing_unit_per_arch
    PricingUnit.PER_VISIT -> R.string.pricing_unit_per_visit
}

@StringRes
fun PhotoSlotType.labelRes(): Int = when (this) {
    PhotoSlotType.FULL_SMILE -> R.string.photo_slot_full_smile
    PhotoSlotType.TEETH_TOGETHER_FRONT -> R.string.photo_slot_teeth_together_front
    PhotoSlotType.UPPER_TEETH -> R.string.photo_slot_upper_teeth
    PhotoSlotType.LOWER_TEETH -> R.string.photo_slot_lower_teeth
    PhotoSlotType.AREA_OF_CONCERN -> R.string.photo_slot_area_of_concern
}
