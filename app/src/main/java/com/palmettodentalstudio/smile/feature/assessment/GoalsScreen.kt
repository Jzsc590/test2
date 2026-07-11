package com.palmettodentalstudio.smile.feature.assessment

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
import com.palmettodentalstudio.smile.core.model.PriorityOption
import com.palmettodentalstudio.smile.core.model.TimelineOption
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.components.SelectableChipGroup
import com.palmettodentalstudio.smile.core.ui.labels.labelRes

@Composable
fun GoalsScreen(
    viewModel: AssessmentViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSaveAndExit: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val draft = uiState.safeDraft

    AssessmentStepScaffold(
        stepIndex = 2,
        stepLabel = stringResource(R.string.assessment_step_label_goals),
        onBack = onBack,
        onContinue = onContinue,
        onSaveAndExit = onSaveAndExit,
        continueEnabled = draft.timeline != null,
    ) {
        SectionHeader(title = stringResource(R.string.assessment_goals_priority_title))
        SelectableChipGroup(
            options = PriorityOption.entries,
            selected = draft.priorities,
            onToggle = { viewModel.togglePriority(it) },
            label = { stringResource(it.labelRes()) },
        )
        Spacer(Modifier.height(28.dp))
        SectionHeader(title = stringResource(R.string.assessment_goals_timeline_title))
        Column {
            TimelineOption.entries.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.setTimeline(option) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = draft.timeline == option, onClick = { viewModel.setTimeline(option) })
                    Text(text = stringResource(option.labelRes()), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
