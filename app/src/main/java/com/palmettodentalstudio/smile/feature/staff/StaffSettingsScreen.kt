package com.palmettodentalstudio.smile.feature.staff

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
import com.palmettodentalstudio.smile.core.ui.components.TextLinkButton

@Composable
fun StaffSettingsScreen(
    onSignedOut: () -> Unit,
    viewModel: StaffDashboardViewModel = hiltViewModel(),
) {
    val session by viewModel.session.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(stringResource(R.string.staff_settings_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        session?.let {
            Text(
                stringResource(R.string.staff_settings_signed_in_as, it.email),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Spacer(Modifier.height(24.dp))
        TextLinkButton(
            text = stringResource(R.string.staff_dashboard_sign_out),
            onClick = { viewModel.signOut(onSignedOut) },
        )
    }
}
