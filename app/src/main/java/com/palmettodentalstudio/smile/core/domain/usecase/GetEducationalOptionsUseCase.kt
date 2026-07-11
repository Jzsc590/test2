package com.palmettodentalstudio.smile.core.domain.usecase

import com.palmettodentalstudio.smile.core.model.ConcernOption
import javax.inject.Inject

/**
 * General, non-diagnostic educational possibilities keyed off the patient's
 * selected concerns (product spec section 15). This is deliberately a
 * lookup table, not a scoring/ranking "AI" system — it never claims the
 * patient has a specific condition or needs a specific procedure, and every
 * screen that renders its output must show the accompanying disclaimer
 * ("These are general possibilities... A licensed dentist must examine
 * you...").
 */
class GetEducationalOptionsUseCase @Inject constructor() {

    operator fun invoke(concerns: Set<ConcernOption>): List<EducationalOptionGroup> {
        if (concerns.isEmpty()) return emptyList()

        return concerns
            .mapNotNull { concern -> possibilitiesFor(concern)?.let { EducationalOptionGroup(concern, it) } }
            .distinctBy { it.forConcern }
    }

    private fun possibilitiesFor(concern: ConcernOption): List<TreatmentPossibility>? = when (concern) {
        ConcernOption.WHITEN_TEETH, ConcernOption.REDUCE_VISIBLE_STAINING -> listOf(
            TreatmentPossibility.PROFESSIONAL_IN_OFFICE_WHITENING,
            TreatmentPossibility.DENTIST_SUPERVISED_TAKE_HOME_WHITENING,
            TreatmentPossibility.CLEANING_AND_STAIN_REMOVAL,
            TreatmentPossibility.RESTORATIVE_OPTIONS_FOR_DISCOLORATION,
        )

        ConcernOption.STRAIGHTEN_TEETH, ConcernOption.CLOSE_GAPS, ConcernOption.IMPROVE_TOOTH_SHAPE -> listOf(
            TreatmentPossibility.DENTAL_BONDING,
            TreatmentPossibility.PORCELAIN_VENEERS,
            TreatmentPossibility.CLEAR_ALIGNERS,
            TreatmentPossibility.COMBINATION_OF_TREATMENTS,
        )

        ConcernOption.REPLACE_MISSING_TOOTH -> listOf(
            TreatmentPossibility.DENTAL_IMPLANT,
            TreatmentPossibility.DENTAL_BRIDGE,
            TreatmentPossibility.REMOVABLE_PARTIAL_DENTURE,
            TreatmentPossibility.OTHER_OPTIONS_AFTER_EXAMINATION,
        )

        ConcernOption.REPAIR_CHIPPED_TOOTH, ConcernOption.REPAIR_BROKEN_TOOTH, ConcernOption.ADDRESS_TOOTH_PAIN -> listOf(
            TreatmentPossibility.DENTAL_EXAMINATION,
            TreatmentPossibility.XRAYS,
            TreatmentPossibility.FILLING,
            TreatmentPossibility.CROWN,
            TreatmentPossibility.ROOT_CANAL_TREATMENT,
            TreatmentPossibility.EXTRACTION,
            TreatmentPossibility.OTHER_CARE_DEPENDING_ON_CAUSE,
        )

        ConcernOption.IMPROVE_SEVERAL_TEETH, ConcernOption.IMPROVE_ENTIRE_SMILE, ConcernOption.IMPROVE_OLD_DENTAL_WORK -> listOf(
            TreatmentPossibility.DENTAL_BONDING,
            TreatmentPossibility.PORCELAIN_VENEERS,
            TreatmentPossibility.CROWN,
            TreatmentPossibility.COMBINATION_OF_TREATMENTS,
        )

        ConcernOption.NOT_SURE, ConcernOption.SOMETHING_ELSE -> null
    }
}

enum class TreatmentPossibility {
    PROFESSIONAL_IN_OFFICE_WHITENING,
    DENTIST_SUPERVISED_TAKE_HOME_WHITENING,
    CLEANING_AND_STAIN_REMOVAL,
    RESTORATIVE_OPTIONS_FOR_DISCOLORATION,
    DENTAL_BONDING,
    PORCELAIN_VENEERS,
    CLEAR_ALIGNERS,
    COMBINATION_OF_TREATMENTS,
    DENTAL_IMPLANT,
    DENTAL_BRIDGE,
    REMOVABLE_PARTIAL_DENTURE,
    OTHER_OPTIONS_AFTER_EXAMINATION,
    DENTAL_EXAMINATION,
    XRAYS,
    FILLING,
    CROWN,
    ROOT_CANAL_TREATMENT,
    EXTRACTION,
    OTHER_CARE_DEPENDING_ON_CAUSE,
}

data class EducationalOptionGroup(
    val forConcern: ConcernOption,
    val possibilities: List<TreatmentPossibility>,
)
