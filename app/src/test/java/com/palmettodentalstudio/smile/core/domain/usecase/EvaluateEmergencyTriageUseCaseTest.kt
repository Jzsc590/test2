package com.palmettodentalstudio.smile.core.domain.usecase

import com.palmettodentalstudio.smile.core.model.EmergencyAnswers
import com.palmettodentalstudio.smile.core.model.EmergencyUrgency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EvaluateEmergencyTriageUseCaseTest {

    private lateinit var evaluate: EvaluateEmergencyTriageUseCase

    @Before
    fun setUp() {
        evaluate = EvaluateEmergencyTriageUseCase()
    }

    @Test
    fun `no symptoms is not likely an emergency`() {
        val result = evaluate(EmergencyAnswers())
        assertEquals(EmergencyUrgency.NOT_LIKELY_EMERGENCY, result.urgency)
        assertEquals(false, result.recommendCall)
    }

    @Test
    fun `severe bleeding always seeks immediate care`() {
        val result = evaluate(EmergencyAnswers(hasSevereBleeding = true))
        assertEquals(EmergencyUrgency.SEEK_IMMEDIATE_CARE, result.urgency)
        assertTrue(result.recommendCall)
    }

    @Test
    fun `facial swelling always seeks immediate care`() {
        val result = evaluate(EmergencyAnswers(hasFacialSwelling = true))
        assertEquals(EmergencyUrgency.SEEK_IMMEDIATE_CARE, result.urgency)
    }

    @Test
    fun `knocked out tooth always seeks immediate care`() {
        val result = evaluate(EmergencyAnswers(hasSevereTraumaOrKnockedOutTooth = true))
        assertEquals(EmergencyUrgency.SEEK_IMMEDIATE_CARE, result.urgency)
    }

    @Test
    fun `pain rated 9 or higher seeks immediate care even without other symptoms`() {
        val result = evaluate(EmergencyAnswers(painSeverity = 9))
        assertEquals(EmergencyUrgency.SEEK_IMMEDIATE_CARE, result.urgency)
    }

    @Test
    fun `moderate-high pain without severe warning signs recommends contacting the office today`() {
        val result = evaluate(EmergencyAnswers(painSeverity = 6))
        assertEquals(EmergencyUrgency.CONTACT_OFFICE_TODAY, result.urgency)
        assertTrue(result.recommendCall)
    }

    @Test
    fun `broken or cracked tooth alone recommends contacting the office today`() {
        val result = evaluate(EmergencyAnswers(hasBrokenOrCrackedTooth = true))
        assertEquals(EmergencyUrgency.CONTACT_OFFICE_TODAY, result.urgency)
    }

    @Test
    fun `mild pain or a lost restoration suggests scheduling soon, not urgent care`() {
        val result = evaluate(EmergencyAnswers(hasLostFillingOrCrown = true))
        assertEquals(EmergencyUrgency.SCHEDULE_SOON, result.urgency)
        assertEquals(false, result.recommendCall)
    }

    @Test
    fun `low pain severity alone suggests scheduling soon`() {
        val result = evaluate(EmergencyAnswers(painSeverity = 2))
        assertEquals(EmergencyUrgency.SCHEDULE_SOON, result.urgency)
    }
}
