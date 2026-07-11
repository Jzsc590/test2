package com.palmettodentalstudio.smile.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.domain.repository.OfficeConfigRepository
import com.palmettodentalstudio.smile.core.domain.repository.ServicesRepository
import com.palmettodentalstudio.smile.core.i18n.LocaleManager
import com.palmettodentalstudio.smile.core.model.OfficeConfig
import com.palmettodentalstudio.smile.core.model.ServiceItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val officeConfig: OfficeConfig? = null,
    val services: DataState<List<ServiceItem>> = DataState.Loading,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val officeConfigRepository: OfficeConfigRepository,
    private val servicesRepository: ServicesRepository,
    private val localeManager: LocaleManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(officeConfig = officeConfigRepository.getOfficeConfig())
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(services = DataState.Loading)
            servicesRepository.getServices(localeManager.currentLanguage()).fold(
                onSuccess = { _uiState.value = _uiState.value.copy(services = DataState.Success(it)) },
                onFailure = { _uiState.value = _uiState.value.copy(services = DataState.Success(emptyList())) },
            )
        }
    }
}
