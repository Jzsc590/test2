package com.palmettodentalstudio.smile.feature.services

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.domain.repository.ServicesRepository
import com.palmettodentalstudio.smile.core.model.EducationArticle
import com.palmettodentalstudio.smile.core.model.ServiceItem
import com.palmettodentalstudio.smile.core.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ServiceDetailViewModel @Inject constructor(
    private val servicesRepository: ServicesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DataState<ServiceItem?>>(DataState.Loading)
    val uiState: StateFlow<DataState<ServiceItem?>> = _uiState.asStateFlow()

    init {
        val id = checkNotNull(savedStateHandle.get<String>(Routes.ARG_SERVICE_ID))
        viewModelScope.launch {
            servicesRepository.getServiceById(id).fold(
                onSuccess = { _uiState.value = DataState.Success(it) },
                onFailure = { _uiState.value = DataState.Error(it.message ?: "") },
            )
        }
    }
}

@HiltViewModel
class ArticleDetailViewModel @Inject constructor(
    private val servicesRepository: ServicesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DataState<EducationArticle?>>(DataState.Loading)
    val uiState: StateFlow<DataState<EducationArticle?>> = _uiState.asStateFlow()

    init {
        val id = checkNotNull(savedStateHandle.get<String>(Routes.ARG_ARTICLE_ID))
        viewModelScope.launch {
            servicesRepository.getArticleById(id).fold(
                onSuccess = { _uiState.value = DataState.Success(it) },
                onFailure = { _uiState.value = DataState.Error(it.message ?: "") },
            )
        }
    }
}
