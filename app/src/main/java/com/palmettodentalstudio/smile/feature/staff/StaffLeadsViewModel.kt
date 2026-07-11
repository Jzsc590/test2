package com.palmettodentalstudio.smile.feature.staff

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.domain.repository.LeadRepository
import com.palmettodentalstudio.smile.core.model.Lead
import com.palmettodentalstudio.smile.core.model.LeadStatus
import com.palmettodentalstudio.smile.core.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StaffLeadsViewModel @Inject constructor(
    private val leadRepository: LeadRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DataState<List<Lead>>>(DataState.Loading)
    val uiState: StateFlow<DataState<List<Lead>>> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = DataState.Loading
            leadRepository.getLeads().fold(
                onSuccess = { _uiState.value = DataState.Success(it) },
                onFailure = { _uiState.value = DataState.Error(it.message ?: "") },
            )
        }
    }
}

@HiltViewModel
class StaffLeadDetailViewModel @Inject constructor(
    private val leadRepository: LeadRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val leadId: String = checkNotNull(savedStateHandle.get<String>(Routes.ARG_LEAD_ID))

    private val _uiState = MutableStateFlow<DataState<Lead?>>(DataState.Loading)
    val uiState: StateFlow<DataState<Lead?>> = _uiState.asStateFlow()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            leadRepository.getLeadById(leadId).fold(
                onSuccess = { _uiState.value = DataState.Success(it) },
                onFailure = { _uiState.value = DataState.Error(it.message ?: "") },
            )
        }
    }

    fun updateStatus(status: LeadStatus) {
        viewModelScope.launch {
            leadRepository.updateLeadStatus(leadId, status)
            load()
        }
    }
}
