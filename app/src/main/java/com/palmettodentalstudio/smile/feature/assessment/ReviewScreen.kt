package com.palmettodentalstudio.smile.feature.assessment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.ui.components.PrivacyNoticeRow
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.components.TextLinkButton
import com.palmettodentalstudio.smile.core.ui.labels.labelRes

@Composable
fun ReviewScreen(
    viewModel: AssessmentViewModel,
    onBack: () -> Unit,
    onSubmitted: () -> Unit,
    onSaveAndExit: () -> Unit,
    onEditStep: (Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val draft = uiState.safeDraft

    androidx.compose.runtime.LaunchedEffect(uiState.submittedLeadId) {
        if (uiState.submittedLeadId != null) onSubmitted()
    }

    AssessmentStepScaffold(
        stepIndex = 10,
        stepLabel = stringResource(R.string.review_title),
        onBack = onBack,
        onContinue = { viewModel.submitAssessment() },
        onSaveAndExit = onSaveAndExit,
        continueLabel = stringResource(R.string.action_submit),
        isLoading = uiState.isSubmittingAssessment,
    ) {
        SectionHeader(title = stringResource(R.string.review_title), subtitle = stringResource(R.string.review_subtitle))

        ReviewSection(
            title = stringResource(R.string.review_section_concerns),
            onEdit = { onEditStep(1) },
        ) {
            Text(
                draft.concerns.joinToString { stringResource(it.labelRes()) },
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        ReviewSection(
            title = stringResource(R.string.review_section_goals),
            onEdit = { onEditStep(2) },
        ) {
            Text(
                draft.priorities.joinToString { stringResource(it.labelRes()) },
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        ReviewSection(
            title = stringResource(R.string.review_section_photos),
            onEdit = { onEditStep(4) },
        ) {
            Text(
                stringResource(R.string.review_photos_count, draft.photos.size),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        ReviewSection(
            title = stringResource(R.string.review_section_contact),
            onEdit = { onEditStep(8) },
        ) {
            Text("${draft.contactInfo.firstName} ${draft.contactInfo.lastName}", style = MaterialTheme.typography.bodyMedium)
            Text(draft.contactInfo.email, style = MaterialTheme.typography.bodyMedium)
            Text(draft.contactInfo.mobilePhone, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(12.dp))
        PrivacyNoticeRow(text = stringResource(R.string.review_privacy_notice))

        uiState.submitError?.let {
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.confirmation_error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun ReviewSection(
    title: String,
    onEdit: () -> Unit,
    content: @Composable () -> Unit,
) {
    Card(modifier = Modifier.padding(bottom = 12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                TextLinkButton(text = stringResource(R.string.review_edit), onClick = onEdit)
            }
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}
