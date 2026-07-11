package com.palmettodentalstudio.smile.feature.assessment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import com.palmettodentalstudio.smile.core.ui.components.DisclaimerCard
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.labels.labelRes

@Composable
fun OptionsScreen(
    viewModel: AssessmentViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSaveAndExit: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AssessmentStepScaffold(
        stepIndex = 6,
        stepLabel = stringResource(R.string.assessment_step_label_options),
        onBack = onBack,
        onContinue = onContinue,
        onSaveAndExit = onSaveAndExit,
    ) {
        SectionHeader(title = stringResource(R.string.options_title))
        DisclaimerCard(text = stringResource(R.string.options_disclaimer))
        Spacer(Modifier.height(16.dp))

        if (uiState.educationalOptions.isEmpty()) {
            Text(
                stringResource(R.string.options_empty_state),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        uiState.educationalOptions.forEach { group ->
            Card(modifier = Modifier.padding(bottom = 12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(group.forConcern.labelRes()), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    group.possibilities.forEach { possibility ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text("•  ", style = MaterialTheme.typography.bodyMedium)
                            Text(stringResource(possibility.labelRes()), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
