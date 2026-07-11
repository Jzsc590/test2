package com.palmettodentalstudio.smile.feature.staff

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.domain.repository.PreviewRepository
import com.palmettodentalstudio.smile.core.model.SmilePreviewRequest
import com.palmettodentalstudio.smile.core.ui.components.FullScreenError
import com.palmettodentalstudio.smile.core.ui.components.FullScreenLoading
import com.palmettodentalstudio.smile.core.ui.components.PrimaryButton
import com.palmettodentalstudio.smile.core.ui.components.SecondaryButton
import com.palmettodentalstudio.smile.core.ui.labels.labelRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StaffPreviewsViewModel @Inject constructor(
    private val previewRepository: PreviewRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DataState<List<SmilePreviewRequest>>>(DataState.Loading)
    val uiState: StateFlow<DataState<List<SmilePreviewRequest>>> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            previewRepository.getPendingPreviewRequests().fold(
                onSuccess = { _uiState.value = DataState.Success(it) },
                onFailure = { _uiState.value = DataState.Error(it.message ?: "") },
            )
        }
    }

    fun approve(request: SmilePreviewRequest) {
        viewModelScope.launch {
            previewRepository.approveAndSendPreview(request.id, request.generatedImageUrl)
            refresh()
        }
    }

    fun decline(request: SmilePreviewRequest) {
        viewModelScope.launch {
            previewRepository.declinePreview(request.id)
            refresh()
        }
    }
}

@Composable
fun StaffPreviewsScreen(viewModel: StaffPreviewsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is DataState.Loading -> FullScreenLoading()
        is DataState.Error -> FullScreenError(message = stringResource(R.string.error_generic), onRetry = viewModel::refresh)
        is DataState.Success -> {
            if (state.data.isEmpty()) {
                Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    Text(stringResource(R.string.staff_previews_title), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.staff_previews_empty), style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(24.dp)) {
                    item {
                        Text(stringResource(R.string.staff_previews_title), style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(16.dp))
                    }
                    items(state.data) { request ->
                        PreviewRequestCard(
                            request = request,
                            onApprove = { viewModel.approve(request) },
                            onDecline = { viewModel.decline(request) },
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
        else -> Unit
    }
}

@Composable
private fun PreviewRequestCard(
    request: SmilePreviewRequest,
    onApprove: () -> Unit,
    onDecline: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                request.interests.joinToString { stringResource(it.labelRes()) },
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(4.dp))
            Text(request.status.name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Row {
                SecondaryButton(text = stringResource(R.string.staff_preview_decline), onClick = onDecline, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                PrimaryButton(text = stringResource(R.string.staff_preview_approve), onClick = onApprove, modifier = Modifier.weight(1f))
            }
        }
    }
}
