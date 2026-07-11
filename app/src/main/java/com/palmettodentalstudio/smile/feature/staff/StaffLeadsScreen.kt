package com.palmettodentalstudio.smile.feature.staff

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.model.Lead
import com.palmettodentalstudio.smile.core.ui.components.FullScreenError
import com.palmettodentalstudio.smile.core.ui.components.FullScreenLoading
import com.palmettodentalstudio.smile.core.ui.labels.labelRes

@Composable
fun StaffLeadsScreen(
    onLeadSelected: (String) -> Unit,
    viewModel: StaffLeadsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is DataState.Loading -> FullScreenLoading()
        is DataState.Error -> FullScreenError(message = stringResource(R.string.error_generic), onRetry = viewModel::refresh)
        is DataState.Success -> {
            if (state.data.isEmpty()) {
                Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    Text(stringResource(R.string.staff_leads_title), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.staff_leads_empty), style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(24.dp)) {
                    item {
                        Text(stringResource(R.string.staff_leads_title), style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(16.dp))
                    }
                    items(state.data) { lead ->
                        LeadRow(lead, onClick = { onLeadSelected(lead.id) })
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
        else -> Unit
    }
}

@Composable
private fun LeadRow(lead: Lead, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${lead.contactInfo.firstName} ${lead.contactInfo.lastName}", style = MaterialTheme.typography.titleSmall)
                AssistChip(onClick = {}, label = { Text(stringResource(lead.status.labelRes())) })
            }
            Spacer(Modifier.height(4.dp))
            Text(stringResource(lead.source.labelRes()), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (lead.isEmergency) {
                Text(
                    stringResource(R.string.staff_lead_emergency_badge),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
