package com.palmettodentalstudio.smile.feature.appointments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.palmettodentalstudio.smile.core.model.Appointment
import com.palmettodentalstudio.smile.core.ui.components.FullScreenLoading
import com.palmettodentalstudio.smile.core.ui.components.PrimaryButton
import com.palmettodentalstudio.smile.core.ui.labels.labelRes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppointmentsListScreen(
    onAppointmentSelected: (String) -> Unit,
    onRequestAppointment: () -> Unit,
    viewModel: AppointmentsListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is DataState.Loading -> FullScreenLoading()
        is DataState.Success -> {
            if (state.data.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(stringResource(R.string.appointments_title), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.appointments_empty_state),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(24.dp))
                    PrimaryButton(text = stringResource(R.string.appointments_empty_cta), onClick = onRequestAppointment)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(24.dp)) {
                    item { Text(stringResource(R.string.appointments_title), style = MaterialTheme.typography.headlineMedium) }
                    item { Spacer(Modifier.height(20.dp)) }
                    items(state.data) { appointment ->
                        AppointmentCard(appointment, onClick = { onAppointmentSelected(appointment.id) })
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
        else -> Unit
    }
}

@Composable
private fun AppointmentCard(appointment: Appointment, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(appointment.status.labelRes()), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            val dateMillis = appointment.confirmedDateMillis ?: appointment.requestedDateMillis
            if (dateMillis != null) {
                Text(
                    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(dateMillis)),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            if (appointment.reasonSummary.isNotBlank()) {
                Text(
                    appointment.reasonSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
