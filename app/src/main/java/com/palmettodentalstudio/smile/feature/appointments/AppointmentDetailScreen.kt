package com.palmettodentalstudio.smile.feature.appointments

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.palmettodentalstudio.smile.core.ui.components.FullScreenError
import com.palmettodentalstudio.smile.core.ui.components.FullScreenLoading
import com.palmettodentalstudio.smile.core.ui.labels.labelRes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppointmentDetailScreen(viewModel: AppointmentDetailViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is DataState.Loading -> FullScreenLoading()
        is DataState.Error -> FullScreenError(message = stringResource(R.string.error_generic))
        is DataState.Success -> {
            val appointment = state.data ?: return FullScreenError(message = stringResource(R.string.error_generic))
            val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
            Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                Text(stringResource(R.string.appointment_detail_title), style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(appointment.status.labelRes()), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(20.dp))

                appointment.requestedDateMillis?.let {
                    LabeledValue(stringResource(R.string.appointment_detail_requested_date), formatter.format(Date(it)))
                }
                appointment.confirmedDateMillis?.let {
                    LabeledValue(stringResource(R.string.appointment_detail_confirmed_date), formatter.format(Date(it)))
                }
                appointment.timeOfDayPreference?.let {
                    LabeledValue(stringResource(R.string.appointment_detail_time_preference), stringResource(it.labelRes()))
                }
                if (appointment.reasonSummary.isNotBlank()) {
                    LabeledValue(stringResource(R.string.appointment_detail_note), appointment.reasonSummary)
                }
            }
        }
        else -> Unit
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
