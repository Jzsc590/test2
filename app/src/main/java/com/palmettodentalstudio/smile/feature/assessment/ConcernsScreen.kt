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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.model.CONCERN_NOTES_MAX_LENGTH
import com.palmettodentalstudio.smile.core.model.ConcernOption
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.components.SelectableChipGroup
import com.palmettodentalstudio.smile.core.ui.labels.labelRes

@Composable
fun ConcernsScreen(
    viewModel: AssessmentViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSaveAndExit: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val draft = uiState.safeDraft

    AssessmentStepScaffold(
        stepIndex = 1,
        stepLabel = stringResource(R.string.assessment_step_label_concerns),
        onBack = onBack,
        onContinue = onContinue,
        onSaveAndExit = onSaveAndExit,
        continueEnabled = draft.concerns.isNotEmpty(),
    ) {
        SectionHeader(
            title = stringResource(R.string.assessment_concerns_title),
            subtitle = stringResource(R.string.assessment_concerns_subtitle),
        )
        SelectableChipGroup(
            options = ConcernOption.entries,
            selected = draft.concerns,
            onToggle = { viewModel.toggleConcern(it) },
            label = { stringResource(it.labelRes()) },
        )
        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.assessment_concerns_notes_label), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = draft.concernNotes,
            onValueChange = { viewModel.setConcernNotes(it) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 6,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text(
                text = stringResource(
                    R.string.assessment_concerns_notes_char_count,
                    draft.concernNotes.length,
                    CONCERN_NOTES_MAX_LENGTH,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
