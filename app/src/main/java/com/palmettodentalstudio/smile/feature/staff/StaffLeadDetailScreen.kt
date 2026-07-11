package com.palmettodentalstudio.smile.feature.staff

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.model.LeadStatus
import com.palmettodentalstudio.smile.core.ui.components.FullScreenError
import com.palmettodentalstudio.smile.core.ui.components.FullScreenLoading
import com.palmettodentalstudio.smile.core.ui.labels.labelRes

@Composable
fun StaffLeadDetailScreen(viewModel: StaffLeadDetailViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is DataState.Loading -> FullScreenLoading()
        is DataState.Error -> FullScreenError(message = stringResource(R.string.error_generic))
        is DataState.Success -> {
            val lead = state.data ?: return FullScreenError(message = stringResource(R.string.error_generic))
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
            ) {
                Text(stringResource(R.string.staff_lead_detail_title), style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text("${lead.contactInfo.firstName} ${lead.contactInfo.lastName}", style = MaterialTheme.typography.titleLarge)
                Text(lead.contactInfo.email, style = MaterialTheme.typography.bodyMedium)
                Text(lead.contactInfo.mobilePhone, style = MaterialTheme.typography.bodyMedium)

                Spacer(Modifier.height(20.dp))
                Text(stringResource(R.string.staff_lead_status_label), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LeadStatus.entries.forEach { status ->
                        FilterChip(
                            selected = lead.status == status,
                            onClick = { viewModel.updateStatus(status) },
                            label = { Text(stringResource(status.labelRes())) },
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
                LabeledText(stringResource(R.string.staff_lead_source_label), stringResource(lead.source.labelRes()))
                if (lead.concerns.isNotEmpty()) {
                    LabeledText(
                        stringResource(R.string.staff_lead_concerns_label),
                        lead.concerns.joinToString { stringResource(it.labelRes()) },
                    )
                }
                if (lead.concernNotes.isNotBlank()) {
                    LabeledText(stringResource(R.string.staff_lead_notes_label), lead.concernNotes)
                }
                lead.marketingSource?.let {
                    LabeledText(stringResource(R.string.staff_lead_marketing_source_label), it)
                }
            }
        }
        else -> Unit
    }
}

@Composable
private fun LabeledText(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
