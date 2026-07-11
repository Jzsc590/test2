package com.palmettodentalstudio.smile.feature.assessment

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.model.SmilePreviewChoice
import com.palmettodentalstudio.smile.core.model.SmilePreviewInterest
import com.palmettodentalstudio.smile.core.ui.components.DisclaimerCard
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.components.SelectableChipGroup
import com.palmettodentalstudio.smile.core.ui.labels.labelRes

@Composable
fun PreviewScreen(
    viewModel: AssessmentViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSaveAndExit: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val draft = uiState.safeDraft

    AssessmentStepScaffold(
        stepIndex = 5,
        stepLabel = stringResource(R.string.assessment_step_label_preview),
        onBack = onBack,
        onContinue = {
            if (draft.smilePreviewChoice == SmilePreviewChoice.YES_SHOW_PREVIEW) {
                viewModel.submitPreviewRequest()
            }
            onContinue()
        },
        onSaveAndExit = onSaveAndExit,
        continueEnabled = draft.smilePreviewChoice != null,
    ) {
        SectionHeader(title = stringResource(R.string.preview_title))
        Column {
            SmilePreviewChoice.entries.forEach { choice ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.setSmilePreviewChoice(choice) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = draft.smilePreviewChoice == choice,
                        onClick = { viewModel.setSmilePreviewChoice(choice) },
                    )
                    Text(stringResource(choice.labelRes()), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        AnimatedVisibility(visible = draft.smilePreviewChoice == SmilePreviewChoice.YES_SHOW_PREVIEW) {
            Column(modifier = Modifier.padding(top = 20.dp)) {
                SectionHeader(title = stringResource(R.string.preview_interests_title))
                SelectableChipGroup(
                    options = SmilePreviewInterest.entries,
                    selected = draft.smilePreviewInterests,
                    onToggle = { viewModel.toggleSmilePreviewInterest(it) },
                    label = { stringResource(it.labelRes()) },
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        DisclaimerCard(text = stringResource(R.string.preview_disclaimer))
    }
}
