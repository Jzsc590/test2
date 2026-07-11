package com.palmettodentalstudio.smile.feature.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.domain.repository.ServicesRepository
import com.palmettodentalstudio.smile.core.i18n.LocaleManager
import com.palmettodentalstudio.smile.core.model.EducationArticle
import com.palmettodentalstudio.smile.core.model.ServiceItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExploreUiState(
    val services: DataState<List<ServiceItem>> = DataState.Loading,
    val articles: DataState<List<EducationArticle>> = DataState.Loading,
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val servicesRepository: ServicesRepository,
    private val localeManager: LocaleManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        val language = localeManager.currentLanguage()
        viewModelScope.launch {
            servicesRepository.getServices(language).fold(
                onSuccess = { _uiState.value = _uiState.value.copy(services = DataState.Success(it)) },
                onFailure = { _uiState.value = _uiState.value.copy(services = DataState.Error(it.message ?: "")) },
            )
        }
        viewModelScope.launch {
            servicesRepository.getEducationArticles(language).fold(
                onSuccess = { _uiState.value = _uiState.value.copy(articles = DataState.Success(it)) },
                onFailure = { _uiState.value = _uiState.value.copy(articles = DataState.Error(it.message ?: "")) },
            )
        }
    }
}
