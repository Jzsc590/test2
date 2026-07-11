package com.palmettodentalstudio.smile.core.database.entity

import com.palmettodentalstudio.smile.core.model.AppLanguage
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
import com.palmettodentalstudio.smile.core.model.TimelineOption
import org.junit.Assert.assertEquals
import org.junit.Test

class AssessmentDraftJsonTest {

    @Test
    fun `a fully populated draft survives an encode-decode round trip`() {
        val original = AssessmentDraft(
            id = "draft-1",
            currentStep = 4,
            concerns = setOf(ConcernOption.WHITEN_TEETH, ConcernOption.CLOSE_GAPS),
            concernNotes = "Some notes with unicode: café",
            priorities = setOf(PriorityOption.NATURAL_LOOKING_RESULT),
            timeline = TimelineOption.WITHIN_ONE_MONTH,
            dentalHistory = DentalHistoryAnswers(hasPain = true, painSeverity = 5),
            photos = listOf(
                AssessmentPhoto(
                    slotType = PhotoSlotType.FULL_SMILE,
                    localUri = "file:///cache/smile.jpg",
                    uploadState = PhotoUploadState.UPLOADED,
                ),
            ),
            photoConsentGiven = true,
            contactInfo = ContactInfo(
                firstName = "Jane",
                lastName = "Doe",
                email = "jane@example.com",
                mobilePhone = "555-0100",
                preferredContactMethod = PreferredContactMethod.TEXT_MESSAGE,
                preferredLanguage = AppLanguage.SPANISH,
                patientStatus = PatientStatus.NEW_PATIENT,
            ),
            marketingSource = "google_ads",
            createdAtMillis = 1000L,
            updatedAtMillis = 2000L,
        )

        val encoded = AssessmentDraftJson.encode(original)
        val decoded = AssessmentDraftJson.decode(encoded).toDomain(
            id = original.id,
            currentStep = original.currentStep,
            createdAtMillis = original.createdAtMillis,
            updatedAtMillis = original.updatedAtMillis,
            submittedAtMillis = null,
        )

        assertEquals(original, decoded)
    }

    @Test
    fun `an empty draft still round-trips`() {
        val original = AssessmentDraft(id = "draft-empty")
        val decoded = AssessmentDraftJson.decode(AssessmentDraftJson.encode(original)).toDomain(
            id = original.id,
            currentStep = original.currentStep,
            createdAtMillis = original.createdAtMillis,
            updatedAtMillis = original.updatedAtMillis,
            submittedAtMillis = null,
        )
        assertEquals(original, decoded)
    }
}
