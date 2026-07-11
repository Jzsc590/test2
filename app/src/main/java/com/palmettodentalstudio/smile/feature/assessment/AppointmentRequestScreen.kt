package com.palmettodentalstudio.smile.feature.assessment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.model.TimeOfDayPreference
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.labels.labelRes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentRequestScreen(
    viewModel: AssessmentViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSaveAndExit: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preference = uiState.safeDraft.appointmentPreference
    var showDatePicker by remember { mutableStateOf(false) }

    AssessmentStepScaffold(
        stepIndex = 9,
        stepLabel = stringResource(R.string.appointment_request_title),
        onBack = onBack,
        onContinue = onContinue,
        onSaveAndExit = onSaveAndExit,
    ) {
        SectionHeader(
            title = stringResource(R.string.appointment_request_title),
            subtitle = stringResource(R.string.appointment_request_subtitle),
        )

        val dateLabel = preference.preferredDateMillis?.let {
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(it))
        } ?: stringResource(R.string.appointment_pick_date)

        androidx.compose.material3.OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(dateLabel)
        }

        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = preference.preferredDateMillis)
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.updateAppointmentPreference { it.copy(preferredDateMillis = millis) }
                        }
                        showDatePicker = false
                    }) { Text(stringResource(R.string.action_done)) }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.action_cancel)) }
                },
            ) {
                DatePicker(state = datePickerState)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.appointment_time_of_day_title), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeOfDayPreference.entries.forEach { time ->
                FilterChip(
                    selected = preference.preferredTimeOfDay == time,
                    onClick = { viewModel.updateAppointmentPreference { it.copy(preferredTimeOfDay = time) } },
                    label = { Text(stringResource(time.labelRes())) },
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = preference.note,
            onValueChange = { value -> viewModel.updateAppointmentPreference { it.copy(note = value) } },
            label = { Text(stringResource(R.string.appointment_note_label)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
        )
    }
}
