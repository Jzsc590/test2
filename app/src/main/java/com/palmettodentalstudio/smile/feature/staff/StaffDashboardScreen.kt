package com.palmettodentalstudio.smile.feature.staff

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.palmettodentalstudio.smile.core.domain.repository.StaffAuthRepository
import com.palmettodentalstudio.smile.core.ui.components.TextLinkButton
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StaffDashboardViewModel @Inject constructor(
    private val staffAuthRepository: StaffAuthRepository,
) : ViewModel() {
    val session = staffAuthRepository.session

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            staffAuthRepository.logout()
            onSignedOut()
        }
    }
}

@Composable
fun StaffDashboardScreen(
    onOpenLeads: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenPreviews: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: StaffDashboardViewModel = hiltViewModel(),
) {
    val session by viewModel.session.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(stringResource(R.string.staff_dashboard_title), style = MaterialTheme.typography.headlineMedium)
        session?.let {
            Text(
                stringResource(R.string.staff_dashboard_welcome, it.displayName),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(24.dp))

        DashboardTile(stringResource(R.string.staff_dashboard_leads), onOpenLeads)
        DashboardTile(stringResource(R.string.staff_dashboard_tasks), onOpenTasks)
        DashboardTile(stringResource(R.string.staff_dashboard_previews), onOpenPreviews)
        DashboardTile(stringResource(R.string.staff_dashboard_settings), onOpenSettings)

        Spacer(Modifier.height(20.dp))
        TextLinkButton(
            text = stringResource(R.string.staff_dashboard_sign_out),
            onClick = { viewModel.signOut(onSignedOut) },
        )
    }
}

@Composable
private fun DashboardTile(title: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.padding(bottom = 12.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(20.dp))
    }
}
