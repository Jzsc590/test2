package com.palmettodentalstudio.smile.feature.assessment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.model.PatientStatus
import com.palmettodentalstudio.smile.core.model.PreferredContactMethod
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.labels.labelRes
import android.util.Patterns

@Composable
fun ContactScreen(
    viewModel: AssessmentViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSaveAndExit: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val contact = uiState.safeDraft.contactInfo

    val isValid = contact.firstName.isNotBlank() &&
        contact.lastName.isNotBlank() &&
        Patterns.EMAIL_ADDRESS.matcher(contact.email).matches() &&
        contact.mobilePhone.isNotBlank()

    AssessmentStepScaffold(
        stepIndex = 8,
        stepLabel = stringResource(R.string.assessment_step_label_contact),
        onBack = onBack,
        onContinue = onContinue,
        onSaveAndExit = onSaveAndExit,
        continueEnabled = isValid,
    ) {
        SectionHeader(title = stringResource(R.string.contact_title), subtitle = stringResource(R.string.contact_subtitle))

        OutlinedTextField(
            value = contact.firstName,
            onValueChange = { value -> viewModel.updateContactInfo { it.copy(firstName = value) } },
            label = { Text(stringResource(R.string.contact_first_name)) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )
        OutlinedTextField(
            value = contact.lastName,
            onValueChange = { value -> viewModel.updateContactInfo { it.copy(lastName = value) } },
            label = { Text(stringResource(R.string.contact_last_name)) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )
        OutlinedTextField(
            value = contact.email,
            onValueChange = { value -> viewModel.updateContactInfo { it.copy(email = value) } },
            label = { Text(stringResource(R.string.contact_email)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )
        OutlinedTextField(
            value = contact.mobilePhone,
            onValueChange = { value -> viewModel.updateContactInfo { it.copy(mobilePhone = value) } },
            label = { Text(stringResource(R.string.contact_mobile_phone)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
        )

        Text(stringResource(R.string.contact_preferred_method_title), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PreferredContactMethod.entries.forEach { method ->
                androidx.compose.material3.FilterChip(
                    selected = contact.preferredContactMethod == method,
                    onClick = { viewModel.updateContactInfo { it.copy(preferredContactMethod = method) } },
                    label = { Text(stringResource(method.labelRes())) },
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.contact_patient_status_title), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PatientStatus.entries.forEach { status ->
                androidx.compose.material3.FilterChip(
                    selected = contact.patientStatus == status,
                    onClick = { viewModel.updateContactInfo { it.copy(patientStatus = status) } },
                    label = { Text(stringResource(status.labelRes())) },
                )
            }
        }
    }
}
