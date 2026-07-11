package com.palmettodentalstudio.smile.feature.emergency

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.ui.components.PrimaryButton
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader

@Composable
fun EmergencyQuestionsScreen(
    viewModel: EmergencyViewModel,
    onContinue: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val answers = uiState.answers

    Scaffold(
        bottomBar = {
            Column(modifier = Modifier.padding(24.dp)) {
                PrimaryButton(
                    text = stringResource(R.string.emergency_see_guidance),
                    onClick = {
                        viewModel.evaluate()
                        onContinue()
                    },
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
                .fillMaxSize(),
        ) {
            Spacer(Modifier.height(16.dp))
            SectionHeader(title = stringResource(R.string.emergency_questions_title))

            EmergencyToggle(R.string.emergency_q_bleeding, answers.hasSevereBleeding) {
                viewModel.updateAnswers { a -> a.copy(hasSevereBleeding = it) }
            }
            EmergencyToggle(R.string.emergency_q_swelling, answers.hasFacialSwelling) {
                viewModel.updateAnswers { a -> a.copy(hasFacialSwelling = it) }
            }
            EmergencyToggle(R.string.emergency_q_trauma, answers.hasSevereTraumaOrKnockedOutTooth) {
                viewModel.updateAnswers { a -> a.copy(hasSevereTraumaOrKnockedOutTooth = it) }
            }

            Text(stringResource(R.string.emergency_q_pain_severity), style = MaterialTheme.typography.titleSmall)
            Slider(
                value = answers.painSeverity.toFloat(),
                onValueChange = { value -> viewModel.updateAnswers { it.copy(painSeverity = value.toInt()) } },
                valueRange = 0f..10f,
                steps = 9,
            )
            Text("${answers.painSeverity} / 10", style = MaterialTheme.typography.bodyMedium)

            AnimatedVisibility(visible = answers.painSeverity >= 4) {
                EmergencyToggle(R.string.emergency_q_uncontrolled_pain, answers.hasSevereUncontrolledPain) {
                    viewModel.updateAnswers { a -> a.copy(hasSevereUncontrolledPain = it) }
                }
            }

            EmergencyToggle(R.string.emergency_q_broken_tooth, answers.hasBrokenOrCrackedTooth) {
                viewModel.updateAnswers { a -> a.copy(hasBrokenOrCrackedTooth = it) }
            }
            EmergencyToggle(R.string.emergency_q_lost_restoration, answers.hasLostFillingOrCrown) {
                viewModel.updateAnswers { a -> a.copy(hasLostFillingOrCrown = it) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun EmergencyToggle(questionRes: Int, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(questionRes),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        )
        Switch(checked = value, onCheckedChange = onChange)
    }
}
