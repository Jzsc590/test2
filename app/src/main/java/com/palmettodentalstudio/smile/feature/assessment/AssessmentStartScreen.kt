package com.palmettodentalstudio.smile.feature.assessment

import androidx.compose.foundation.layout.Arrangement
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.ui.components.PrimaryButton
import com.palmettodentalstudio.smile.core.ui.components.TextLinkButton
import com.palmettodentalstudio.smile.core.ui.components.TrustBadgeRow

/**
 * The Home hero button and the "Assessment" bottom-nav tab both land here.
 * If a draft is already in progress it offers to resume it rather than
 * silently discarding answers.
 */
@Composable
fun AssessmentStartScreen(
    viewModel: AssessmentViewModel,
    onContinue: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hasProgress = (uiState.draft?.currentStep ?: 0) > 0

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(if (hasProgress) R.string.assessment_resume_title else R.string.assessment_start_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(if (hasProgress) R.string.assessment_resume_body else R.string.assessment_start_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        TrustBadgeRow(
            badges = listOf(
                stringResource(R.string.home_trust_private),
                stringResource(R.string.home_trust_time),
                stringResource(R.string.home_trust_no_obligation),
            ),
        )
        Spacer(Modifier.height(32.dp))
        PrimaryButton(
            text = stringResource(if (hasProgress) R.string.action_continue else R.string.action_get_started),
            onClick = onContinue,
        )
        if (hasProgress) {
            Spacer(Modifier.height(8.dp))
            TextLinkButton(
                text = stringResource(R.string.assessment_action_start_over),
                onClick = { viewModel.startNewAssessment() },
            )
        }
    }
}
