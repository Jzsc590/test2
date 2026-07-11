package com.palmettodentalstudio.smile.core.model

data class EmergencyAnswers(
    val hasSevereBleeding: Boolean = false,
    val hasFacialSwelling: Boolean = false,
    val hasSevereTraumaOrKnockedOutTooth: Boolean = false,
    val hasSevereUncontrolledPain: Boolean = false,
    val painSeverity: Int = 0,
    val hasBrokenOrCrackedTooth: Boolean = false,
    val hasLostFillingOrCrown: Boolean = false,
    val symptomStartedRecently: Boolean = false,
)

enum class EmergencyUrgency { SEEK_IMMEDIATE_CARE, CONTACT_OFFICE_TODAY, SCHEDULE_SOON, NOT_LIKELY_EMERGENCY }

data class EmergencyTriageResult(
    val urgency: EmergencyUrgency,
    val recommendCall: Boolean,
)
