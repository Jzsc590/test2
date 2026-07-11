package com.palmettodentalstudio.smile.feature.staff

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.domain.repository.StaffTaskRepository
import com.palmettodentalstudio.smile.core.model.StaffTask
import com.palmettodentalstudio.smile.core.ui.components.FullScreenError
import com.palmettodentalstudio.smile.core.ui.components.FullScreenLoading
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StaffTasksViewModel @Inject constructor(
    private val staffTaskRepository: StaffTaskRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DataState<List<StaffTask>>>(DataState.Loading)
    val uiState: StateFlow<DataState<List<StaffTask>>> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            staffTaskRepository.getTasks().fold(
                onSuccess = { _uiState.value = DataState.Success(it) },
                onFailure = { _uiState.value = DataState.Error(it.message ?: "") },
            )
        }
    }

    fun toggleComplete(task: StaffTask) {
        viewModelScope.launch {
            staffTaskRepository.setTaskComplete(task.id, !task.isComplete)
            refresh()
        }
    }
}

@Composable
fun StaffTasksScreen(viewModel: StaffTasksViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is DataState.Loading -> FullScreenLoading()
        is DataState.Error -> FullScreenError(message = stringResource(R.string.error_generic), onRetry = viewModel::refresh)
        is DataState.Success -> {
            if (state.data.isEmpty()) {
                Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    Text(stringResource(R.string.staff_tasks_title), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.staff_tasks_empty), style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(24.dp)) {
                    item {
                        Text(stringResource(R.string.staff_tasks_title), style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(16.dp))
                    }
                    items(state.data) { task ->
                        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = task.isComplete, onCheckedChange = { viewModel.toggleComplete(task) })
                                Text(task.title, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
        }
        else -> Unit
    }
}
