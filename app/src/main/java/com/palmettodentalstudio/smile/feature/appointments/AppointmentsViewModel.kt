package com.palmettodentalstudio.smile.feature.appointments

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.domain.repository.AppointmentRepository
import com.palmettodentalstudio.smile.core.model.Appointment
import com.palmettodentalstudio.smile.core.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppointmentsListViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DataState<List<Appointment>>>(DataState.Loading)
    val uiState: StateFlow<DataState<List<Appointment>>> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = DataState.Loading
            appointmentRepository.getAppointments().fold(
                onSuccess = { _uiState.value = DataState.Success(it) },
                onFailure = { _uiState.value = DataState.Success(emptyList()) },
            )
        }
    }
}

@HiltViewModel
class AppointmentDetailViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DataState<Appointment?>>(DataState.Loading)
    val uiState: StateFlow<DataState<Appointment?>> = _uiState.asStateFlow()

    init {
        val id = checkNotNull(savedStateHandle.get<String>(Routes.ARG_APPOINTMENT_ID))
        viewModelScope.launch {
            appointmentRepository.getAppointmentById(id).fold(
                onSuccess = { _uiState.value = DataState.Success(it) },
                onFailure = { _uiState.value = DataState.Error(it.message ?: "") },
            )
        }
    }
}
