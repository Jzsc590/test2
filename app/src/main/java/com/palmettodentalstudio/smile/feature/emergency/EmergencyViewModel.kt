package com.palmettodentalstudio.smile.feature.emergency

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.palmettodentalstudio.smile.core.domain.repository.EmergencyRepository
import com.palmettodentalstudio.smile.core.domain.repository.OfficeConfigRepository
import com.palmettodentalstudio.smile.core.domain.usecase.EvaluateEmergencyTriageUseCase
import com.palmettodentalstudio.smile.core.model.ContactInfo
import com.palmettodentalstudio.smile.core.model.EmergencyAnswers
import com.palmettodentalstudio.smile.core.model.EmergencyTriageResult
import com.palmettodentalstudio.smile.core.model.OfficeConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EmergencyUiState(
    val officeConfig: OfficeConfig? = null,
    val answers: EmergencyAnswers = EmergencyAnswers(),
    val result: EmergencyTriageResult? = null,
    val callbackContact: ContactInfo = ContactInfo(),
    val isSubmittingCallback: Boolean = false,
    val callbackSubmitted: Boolean = false,
)

@HiltViewModel
class EmergencyViewModel @Inject constructor(
    private val officeConfigRepository: OfficeConfigRepository,
    private val evaluateTriage: EvaluateEmergencyTriageUseCase,
    private val emergencyRepository: EmergencyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmergencyUiState())
    val uiState: StateFlow<EmergencyUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(officeConfig = officeConfigRepository.getOfficeConfig()) }
        }
    }

    fun updateAnswers(transform: (EmergencyAnswers) -> EmergencyAnswers) {
        _uiState.update { it.copy(answers = transform(it.answers)) }
    }

    fun evaluate() {
        _uiState.update { it.copy(result = evaluateTriage(it.answers)) }
    }

    fun updateCallbackContact(transform: (ContactInfo) -> ContactInfo) {
        _uiState.update { it.copy(callbackContact = transform(it.callbackContact)) }
    }

    fun submitCallbackRequest() {
        val state = _uiState.value
        val result = state.result ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingCallback = true) }
            emergencyRepository.submitEmergencyLead(
                contactInfo = state.callbackContact,
                answers = state.answers,
                result = result,
                notes = "",
            )
            _uiState.update { it.copy(isSubmittingCallback = false, callbackSubmitted = true) }
        }
    }
}
