package com.palmettodentalstudio.smile.core.domain.usecase

import com.palmettodentalstudio.smile.core.model.ConcernOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetEducationalOptionsUseCaseTest {

    private lateinit var getEducationalOptions: GetEducationalOptionsUseCase

    @Before
    fun setUp() {
        getEducationalOptions = GetEducationalOptionsUseCase()
    }

    @Test
    fun `no concerns produces no groups`() {
        val result = getEducationalOptions(emptySet())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `whitening concern maps to whitening-related possibilities only`() {
        val result = getEducationalOptions(setOf(ConcernOption.WHITEN_TEETH))

        assertEquals(1, result.size)
        val group = result.first()
        assertEquals(ConcernOption.WHITEN_TEETH, group.forConcern)
        assertTrue(TreatmentPossibility.PROFESSIONAL_IN_OFFICE_WHITENING in group.possibilities)
        assertTrue(TreatmentPossibility.DENTAL_IMPLANT !in group.possibilities)
    }

    @Test
    fun `missing tooth concern never suggests a specific procedure as certain`() {
        val result = getEducationalOptions(setOf(ConcernOption.REPLACE_MISSING_TOOTH))

        val possibilities = result.first().possibilities
        assertTrue(TreatmentPossibility.DENTAL_IMPLANT in possibilities)
        assertTrue(TreatmentPossibility.DENTAL_BRIDGE in possibilities)
        assertTrue(TreatmentPossibility.REMOVABLE_PARTIAL_DENTURE in possibilities)
        // Never a single deterministic answer -- always presented as a general set of possibilities.
        assertTrue(possibilities.size > 1)
    }

    @Test
    fun `not sure and something else never produce a group`() {
        val result = getEducationalOptions(setOf(ConcernOption.NOT_SURE, ConcernOption.SOMETHING_ELSE))
        assertTrue(result.isEmpty())
    }

    @Test
    fun `multiple concerns produce one group per concern with a mapping`() {
        val result = getEducationalOptions(
            setOf(ConcernOption.WHITEN_TEETH, ConcernOption.REPLACE_MISSING_TOOTH, ConcernOption.NOT_SURE),
        )

        assertEquals(2, result.size)
        assertTrue(result.any { it.forConcern == ConcernOption.WHITEN_TEETH })
        assertTrue(result.any { it.forConcern == ConcernOption.REPLACE_MISSING_TOOTH })
    }

    @Test
    fun `broken tooth concern includes an examination as a possibility, never a guaranteed diagnosis`() {
        val result = getEducationalOptions(setOf(ConcernOption.REPAIR_BROKEN_TOOTH))
        val possibilities = result.first().possibilities
        assertTrue(TreatmentPossibility.DENTAL_EXAMINATION in possibilities)
        assertTrue(TreatmentPossibility.OTHER_CARE_DEPENDING_ON_CAUSE in possibilities)
    }
}
