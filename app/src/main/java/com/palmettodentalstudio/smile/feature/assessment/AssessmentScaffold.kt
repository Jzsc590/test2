package com.palmettodentalstudio.smile.feature.assessment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.model.ASSESSMENT_TOTAL_STEPS
import com.palmettodentalstudio.smile.core.ui.components.PrimaryButton
import com.palmettodentalstudio.smile.core.ui.components.SecondaryButton
import com.palmettodentalstudio.smile.core.ui.components.StepProgressHeader
import com.palmettodentalstudio.smile.core.ui.components.TextLinkButton

/**
 * Common chrome for every step of the smile assessment wizard: progress
 * header, scrollable content, and a Back / Continue footer, plus a
 * "Save and exit" action so the patient never feels trapped in the flow
 * (product spec section 9).
 */
@Composable
fun AssessmentStepScaffold(
    stepIndex: Int,
    stepLabel: String,
    onBack: (() -> Unit)?,
    onContinue: () -> Unit,
    onSaveAndExit: () -> Unit,
    continueEnabled: Boolean = true,
    continueLabel: String = stringResource(R.string.action_continue),
    isLoading: Boolean = false,
    content: @Composable () -> Unit,
) {
    Scaffold(
        bottomBar = {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (onBack != null) {
                        SecondaryButton(
                            text = stringResource(R.string.action_back),
                            onClick = onBack,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    PrimaryButton(
                        text = continueLabel,
                        onClick = onContinue,
                        enabled = continueEnabled,
                        loading = isLoading,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(4.dp))
                TextLinkButton(
                    text = stringResource(R.string.action_save_and_exit),
                    onClick = onSaveAndExit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(8.dp))
            StepProgressHeader(
                currentStep = stepIndex,
                totalSteps = ASSESSMENT_TOTAL_STEPS,
                stepLabel = stepLabel,
            )
            Spacer(Modifier.height(24.dp))
            content()
            Spacer(Modifier.height(24.dp))
        }
    }
}
