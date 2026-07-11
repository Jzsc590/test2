package com.palmettodentalstudio.smile.feature.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.palmettodentalstudio.smile.core.domain.repository.StaffAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StaffLoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
)

@HiltViewModel
class StaffLoginViewModel @Inject constructor(
    private val staffAuthRepository: StaffAuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffLoginUiState())
    val uiState: StateFlow<StaffLoginUiState> = _uiState.asStateFlow()

    fun setEmail(value: String) { _uiState.value = _uiState.value.copy(email = value) }
    fun setPassword(value: String) { _uiState.value = _uiState.value.copy(password = value) }

    fun login() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)
            staffAuthRepository.login(state.email, state.password).fold(
                onSuccess = { _uiState.value = _uiState.value.copy(isLoading = false, loggedIn = true) },
                onFailure = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) },
            )
        }
    }
}
