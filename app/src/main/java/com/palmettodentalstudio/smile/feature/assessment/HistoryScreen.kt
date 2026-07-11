package com.palmettodentalstudio.smile.feature.assessment

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import com.palmettodentalstudio.smile.core.model.AnxietyConcern
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.components.SelectableChipGroup
import com.palmettodentalstudio.smile.core.ui.labels.labelRes

@Composable
fun HistoryScreen(
    viewModel: AssessmentViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSaveAndExit: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val draft = uiState.safeDraft
    val history = draft.dentalHistory

    AssessmentStepScaffold(
        stepIndex = 3,
        stepLabel = stringResource(R.string.assessment_step_label_history),
        onBack = onBack,
        onContinue = onContinue,
        onSaveAndExit = onSaveAndExit,
    ) {
        SectionHeader(title = stringResource(R.string.assessment_step_label_history))

        YesNoQuestion(
            questionRes = R.string.history_has_pain,
            value = history.hasPain,
            onChange = { viewModel.updateDentalHistory { h -> h.copy(hasPain = it) } },
        )

        AnimatedVisibility(visible = history.hasPain == true) {
            Column(modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)) {
                Text(stringResource(R.string.history_pain_severity), style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = history.painSeverity.toFloat(),
                    onValueChange = { viewModel.updateDentalHistory { h -> h.copy(painSeverity = it.toInt()) } },
                    valueRange = 0f..10f,
                    steps = 9,
                )
                Text("${history.painSeverity} / 10", style = MaterialTheme.typography.bodyMedium)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        YesNoQuestion(R.string.history_has_swelling, history.hasSwelling) { viewModel.updateDentalHistory { h -> h.copy(hasSwelling = it) } }
        YesNoQuestion(R.string.history_has_bleeding, history.hasActiveBleeding) { viewModel.updateDentalHistory { h -> h.copy(hasActiveBleeding = it) } }
        YesNoQuestion(R.string.history_has_broken_tooth, history.hasBrokenTooth) { viewModel.updateDentalHistory { h -> h.copy(hasBrokenTooth = it) } }
        YesNoQuestion(R.string.history_tooth_knocked_out, history.toothKnockedOut) { viewModel.updateDentalHistory { h -> h.copy(toothKnockedOut = it) } }
        YesNoQuestion(R.string.history_recent_trauma, history.recentTrauma) { viewModel.updateDentalHistory { h -> h.copy(recentTrauma = it) } }
        YesNoQuestion(R.string.history_seeing_another_dentist, history.seeingAnotherDentist) { viewModel.updateDentalHistory { h -> h.copy(seeingAnotherDentist = it) } }
        YesNoQuestion(R.string.history_has_treatment_plan, history.hasExistingTreatmentPlan) { viewModel.updateDentalHistory { h -> h.copy(hasExistingTreatmentPlan = it) } }
        YesNoQuestion(R.string.history_has_insurance, history.hasDentalInsurance) { viewModel.updateDentalHistory { h -> h.copy(hasDentalInsurance = it) } }
        YesNoQuestion(R.string.history_wants_payment_plans, history.interestedInPaymentPlans) { viewModel.updateDentalHistory { h -> h.copy(interestedInPaymentPlans = it) } }
        YesNoQuestion(R.string.history_has_anxiety, history.hasDentalAnxiety) { viewModel.updateDentalHistory { h -> h.copy(hasDentalAnxiety = it) } }

        AnimatedVisibility(visible = history.hasDentalAnxiety == true) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                SectionHeader(title = stringResource(R.string.history_anxiety_followup))
                SelectableChipGroup(
                    options = AnxietyConcern.entries,
                    selected = history.anxietyConcerns,
                    onToggle = { viewModel.toggleAnxietyConcern(it) },
                    label = { stringResource(it.labelRes()) },
                )
            }
        }
    }
}

@Composable
private fun YesNoQuestion(
    questionRes: Int,
    value: Boolean?,
    onChange: (Boolean) -> Unit,
) {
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
        Switch(checked = value == true, onCheckedChange = onChange)
    }
}
