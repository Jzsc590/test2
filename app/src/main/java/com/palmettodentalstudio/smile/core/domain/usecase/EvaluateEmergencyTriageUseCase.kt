package com.palmettodentalstudio.smile.core.domain.usecase

import com.palmettodentalstudio.smile.core.model.EmergencyAnswers
import com.palmettodentalstudio.smile.core.model.EmergencyTriageResult
import com.palmettodentalstudio.smile.core.model.EmergencyUrgency
import javax.inject.Inject

/**
 * Deterministic, non-diagnostic triage: flags the most time-sensitive
 * symptoms (uncontrolled bleeding, facial swelling, knocked-out tooth,
 * severe pain) so the app can point the patient toward calling the office
 * or, for the rare true emergency, seeking immediate in-person/ER care —
 * it never claims to diagnose the cause.
 */
class EvaluateEmergencyTriageUseCase @Inject constructor() {

    operator fun invoke(answers: EmergencyAnswers): EmergencyTriageResult {
        val hasSevereWarningSign = answers.hasSevereBleeding ||
            answers.hasFacialSwelling ||
            answers.hasSevereTraumaOrKnockedOutTooth ||
            answers.painSeverity >= 9

        if (hasSevereWarningSign) {
            return EmergencyTriageResult(urgency = EmergencyUrgency.SEEK_IMMEDIATE_CARE, recommendCall = true)
        }

        val hasUrgentSign = answers.hasSevereUncontrolledPain ||
            answers.painSeverity >= 6 ||
            answers.hasBrokenOrCrackedTooth

        if (hasUrgentSign) {
            return EmergencyTriageResult(urgency = EmergencyUrgency.CONTACT_OFFICE_TODAY, recommendCall = true)
        }

        val hasModerateSign = answers.hasLostFillingOrCrown || answers.painSeverity in 1..5

        if (hasModerateSign) {
            return EmergencyTriageResult(urgency = EmergencyUrgency.SCHEDULE_SOON, recommendCall = false)
        }

        return EmergencyTriageResult(urgency = EmergencyUrgency.NOT_LIKELY_EMERGENCY, recommendCall = false)
    }
}
