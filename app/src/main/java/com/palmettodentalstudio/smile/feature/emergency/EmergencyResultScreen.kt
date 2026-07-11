package com.palmettodentalstudio.smile.feature.emergency

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.model.EmergencyUrgency
import com.palmettodentalstudio.smile.core.ui.components.EmergencyButton
import com.palmettodentalstudio.smile.core.ui.components.PrimaryButton
import com.palmettodentalstudio.smile.core.ui.components.TextLinkButton
import com.palmettodentalstudio.smile.core.ui.labels.bodyRes
import com.palmettodentalstudio.smile.core.ui.labels.titleRes
import com.palmettodentalstudio.smile.core.ui.util.launchDialer

@Composable
fun EmergencyResultScreen(
    viewModel: EmergencyViewModel,
    onDone: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val result = uiState.result ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (result.urgency == EmergencyUrgency.SEEK_IMMEDIATE_CARE || result.urgency == EmergencyUrgency.CONTACT_OFFICE_TODAY) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
            ),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(stringResource(result.urgency.titleRes()), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(result.urgency.bodyRes()), style = MaterialTheme.typography.bodyLarge)
            }
        }

        Spacer(Modifier.height(20.dp))

        if (result.recommendCall) {
            EmergencyButton(
                text = stringResource(R.string.emergency_start_call_now),
                onClick = { uiState.officeConfig?.let { context.launchDialer(it.phoneNumber) } },
            )
            Spacer(Modifier.height(20.dp))
        }

        if (uiState.callbackSubmitted) {
            Text(stringResource(R.string.emergency_callback_submitted), style = MaterialTheme.typography.bodyLarge)
        } else {
            Text(stringResource(R.string.emergency_callback_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.emergency_callback_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = uiState.callbackContact.firstName,
                onValueChange = { value -> viewModel.updateCallbackContact { it.copy(firstName = value) } },
                label = { Text(stringResource(R.string.contact_first_name)) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            )
            OutlinedTextField(
                value = uiState.callbackContact.mobilePhone,
                onValueChange = { value -> viewModel.updateCallbackContact { it.copy(mobilePhone = value) } },
                label = { Text(stringResource(R.string.contact_mobile_phone)) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            )
            PrimaryButton(
                text = stringResource(R.string.emergency_callback_submit),
                onClick = { viewModel.submitCallbackRequest() },
                loading = uiState.isSubmittingCallback,
                enabled = uiState.callbackContact.firstName.isNotBlank() && uiState.callbackContact.mobilePhone.isNotBlank(),
            )
        }

        Spacer(Modifier.height(12.dp))
        TextLinkButton(text = stringResource(R.string.confirmation_done_button), onClick = onDone)
    }
}
