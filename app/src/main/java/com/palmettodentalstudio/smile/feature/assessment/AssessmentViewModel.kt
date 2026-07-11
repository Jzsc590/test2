package com.palmettodentalstudio.smile.feature.assessment

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.domain.repository.AssessmentRepository
import com.palmettodentalstudio.smile.core.domain.repository.PhotoRepository
import com.palmettodentalstudio.smile.core.domain.repository.PreviewRepository
import com.palmettodentalstudio.smile.core.domain.repository.PricingRepository
import com.palmettodentalstudio.smile.core.domain.usecase.GetEducationalOptionsUseCase
import com.palmettodentalstudio.smile.core.media.ImageProcessor
import com.palmettodentalstudio.smile.core.media.PhotoTooLargeException
import com.palmettodentalstudio.smile.core.media.UnsupportedPhotoTypeException
import com.palmettodentalstudio.smile.core.model.AnxietyConcern
import com.palmettodentalstudio.smile.core.model.AppointmentPreference
import com.palmettodentalstudio.smile.core.model.AssessmentDraft
import com.palmettodentalstudio.smile.core.model.CONCERN_NOTES_MAX_LENGTH
import com.palmettodentalstudio.smile.core.model.ConcernOption
import com.palmettodentalstudio.smile.core.model.AssessmentPhoto
import com.palmettodentalstudio.smile.core.model.ContactInfo
import com.palmettodentalstudio.smile.core.model.DentalHistoryAnswers
import com.palmettodentalstudio.smile.core.model.PhotoSlotType
import com.palmettodentalstudio.smile.core.model.PriorityOption
import com.palmettodentalstudio.smile.core.model.SmilePreviewChoice
import com.palmettodentalstudio.smile.core.model.SmilePreviewInterest
import com.palmettodentalstudio.smile.core.model.TimelineOption
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Shared across every screen in the assessment nested nav graph (scoped to
 * the graph's back-stack entry, see PalmettoNavGraph) so answers survive
 * back/forward navigation between steps without being re-entered.
 */
@HiltViewModel
class AssessmentViewModel @Inject constructor(
    private val assessmentRepository: AssessmentRepository,
    private val photoRepository: PhotoRepository,
    private val pricingRepository: PricingRepository,
    private val previewRepository: PreviewRepository,
    private val getEducationalOptions: GetEducationalOptionsUseCase,
    private val imageProcessor: ImageProcessor,
) : ViewModel() {

    private val draftId = MutableStateFlow<String?>(null)
    private val transientState = MutableStateFlow(AssessmentUiState())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val draftFlow = draftId.flatMapLatest { id ->
        if (id == null) flowOf(null) else assessmentRepository.observeDraft(id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val photoUploadsFlow = draftId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else photoRepository.observeUploadsForDraft(id)
    }

    val uiState: StateFlow<AssessmentUiState> = combine(
        draftFlow,
        photoUploadsFlow,
        transientState,
    ) { draft, photoUploads, transient ->
        transient.copy(
            draft = draft,
            isLoading = draft == null,
            photoUploads = photoUploads,
            educationalOptions = draft?.let { getEducationalOptions(it.concerns) } ?: emptyList(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AssessmentUiState())

    init {
        resumeOrCreateDraft()
        loadPricing()
    }

    private fun resumeOrCreateDraft(marketingSource: String? = null) {
        viewModelScope.launch {
            // Take the first emission only, to decide whether to resume or create.
            val current = assessmentRepository.observeMostRecentUnsubmittedDraft().first()
            val draft = current ?: assessmentRepository.createDraft(marketingSource)
            draftId.value = draft.id
        }
    }

    private fun loadPricing() {
        viewModelScope.launch {
            transientState.value = transientState.value.copy(pricingItems = DataState.Loading)
            pricingRepository.getPricingItems().fold(
                onSuccess = { transientState.value = transientState.value.copy(pricingItems = DataState.Success(it)) },
                onFailure = { transientState.value = transientState.value.copy(pricingItems = DataState.Success(emptyList())) },
            )
            pricingRepository.getFinancingConfig().onSuccess {
                transientState.value = transientState.value.copy(financingConfig = it)
            }
        }
    }

    fun startNewAssessment(marketingSource: String? = null) {
        viewModelScope.launch {
            val draft = assessmentRepository.createDraft(marketingSource)
            draftId.value = draft.id
        }
    }

    private fun updateDraft(transform: (AssessmentDraft) -> AssessmentDraft) {
        val current = uiState.value.draft ?: return
        val updated = transform(current)
        viewModelScope.launch { assessmentRepository.saveDraft(updated) }
    }

    fun setStep(step: Int) = updateDraft { it.copy(currentStep = step) }

    fun toggleConcern(option: ConcernOption) = updateDraft {
        it.copy(concerns = it.concerns.toggle(option))
    }

    fun setConcernNotes(notes: String) = updateDraft {
        it.copy(concernNotes = notes.take(CONCERN_NOTES_MAX_LENGTH))
    }

    fun togglePriority(option: PriorityOption) = updateDraft {
        it.copy(priorities = it.priorities.toggle(option))
    }

    fun setTimeline(option: TimelineOption) = updateDraft { it.copy(timeline = option) }

    fun updateDentalHistory(transform: (DentalHistoryAnswers) -> DentalHistoryAnswers) = updateDraft {
        it.copy(dentalHistory = transform(it.dentalHistory))
    }

    fun toggleAnxietyConcern(option: AnxietyConcern) = updateDraft {
        it.copy(dentalHistory = it.dentalHistory.copy(anxietyConcerns = it.dentalHistory.anxietyConcerns.toggle(option)))
    }

    fun setPhotoConsent(consented: Boolean) {
        updateDraft { it.copy(photoConsentGiven = consented) }
        if (consented) queueAllUnuploadedPhotos()
    }

    /** Runs EXIF-strip/compress/orientation-fix (see ImageProcessor) on a just-captured or picked photo, then stores it in the draft. */
    fun processAndAddPhoto(slotType: PhotoSlotType, sourceUri: Uri) {
        viewModelScope.launch {
            transientState.value = transientState.value.copy(photoError = null)
            try {
                val processed = imageProcessor.process(sourceUri)
                addPhoto(slotType, processed.uri.toString())
            } catch (e: UnsupportedPhotoTypeException) {
                transientState.value = transientState.value.copy(photoError = PhotoError.UNSUPPORTED_TYPE)
            } catch (e: PhotoTooLargeException) {
                transientState.value = transientState.value.copy(photoError = PhotoError.TOO_LARGE)
            } catch (e: Exception) {
                transientState.value = transientState.value.copy(photoError = PhotoError.UNKNOWN)
            }
        }
    }

    private fun addPhoto(slotType: PhotoSlotType, localUri: String) {
        val consentGiven = uiState.value.draft?.photoConsentGiven == true
        updateDraft { draft ->
            val withoutSlot = draft.photos.filterNot { it.slotType == slotType }
            draft.copy(
                photos = withoutSlot + AssessmentPhoto(slotType = slotType, localUri = localUri),
            )
        }
        if (consentGiven) {
            viewModelScope.launch {
                val id = draftId.value ?: return@launch
                photoRepository.queuePhotoForUpload(id, slotType, localUri)
            }
        }
    }

    private fun queueAllUnuploadedPhotos() {
        val draft = uiState.value.draft ?: return
        viewModelScope.launch {
            val id = draftId.value ?: return@launch
            draft.photos.forEach { photo ->
                photoRepository.queuePhotoForUpload(id, photo.slotType, photo.localUri)
            }
        }
    }

    fun removePhoto(slotType: PhotoSlotType) {
        updateDraft { draft -> draft.copy(photos = draft.photos.filterNot { it.slotType == slotType }) }
        viewModelScope.launch {
            val id = draftId.value ?: return@launch
            photoRepository.removePhoto(id, slotType)
        }
    }

    fun setSmilePreviewChoice(choice: SmilePreviewChoice) = updateDraft { it.copy(smilePreviewChoice = choice) }

    fun toggleSmilePreviewInterest(interest: SmilePreviewInterest) = updateDraft {
        it.copy(smilePreviewInterests = it.smilePreviewInterests.toggle(interest))
    }

    fun submitPreviewRequest() {
        val draft = uiState.value.draft ?: return
        if (draft.smilePreviewChoice != SmilePreviewChoice.YES_SHOW_PREVIEW) return
        viewModelScope.launch {
            transientState.value = transientState.value.copy(isSubmittingPreview = true)
            val sourcePhotoUrl = uiState.value.photoUploads.firstOrNull { it.remoteUrl != null }?.remoteUrl
            previewRepository.submitPreviewRequest(draft.id, draft.smilePreviewInterests, sourcePhotoUrl)
            transientState.value = transientState.value.copy(isSubmittingPreview = false, previewSubmitted = true)
        }
    }

    fun updateContactInfo(transform: (ContactInfo) -> ContactInfo) = updateDraft {
        it.copy(contactInfo = transform(it.contactInfo))
    }

    fun updateAppointmentPreference(transform: (AppointmentPreference) -> AppointmentPreference) = updateDraft {
        it.copy(appointmentPreference = transform(it.appointmentPreference))
    }

    fun submitAssessment() {
        val draft = uiState.value.draft ?: return
        viewModelScope.launch {
            transientState.value = transientState.value.copy(isSubmittingAssessment = true, submitError = null)
            assessmentRepository.submitDraft(draft).fold(
                onSuccess = { leadId ->
                    transientState.value = transientState.value.copy(
                        isSubmittingAssessment = false,
                        submittedLeadId = leadId,
                    )
                },
                onFailure = { error ->
                    transientState.value = transientState.value.copy(
                        isSubmittingAssessment = false,
                        submitError = error.message,
                    )
                },
            )
        }
    }

    private fun <T> Set<T>.toggle(value: T): Set<T> = if (value in this) this - value else this + value
}
