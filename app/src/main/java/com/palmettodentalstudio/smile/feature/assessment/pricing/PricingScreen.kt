package com.palmettodentalstudio.smile.feature.assessment.pricing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.model.FinancingConfig
import com.palmettodentalstudio.smile.core.model.PricingItem
import com.palmettodentalstudio.smile.core.ui.components.DisclaimerCard
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.labels.labelRes
import com.palmettodentalstudio.smile.feature.assessment.AssessmentStepScaffold
import com.palmettodentalstudio.smile.feature.assessment.AssessmentViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PricingScreen(
    viewModel: AssessmentViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSaveAndExit: () -> Unit,
    estimatorViewModel: PaymentEstimatorViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AssessmentStepScaffold(
        stepIndex = 7,
        stepLabel = stringResource(R.string.assessment_step_label_pricing),
        onBack = onBack,
        onContinue = onContinue,
        onSaveAndExit = onSaveAndExit,
    ) {
        SectionHeader(title = stringResource(R.string.pricing_title))
        DisclaimerCard(text = stringResource(R.string.pricing_disclaimer))
        Spacer(Modifier.height(16.dp))

        when (val pricing = uiState.pricingItems) {
            is DataState.Loading -> CircularProgressIndicator()
            is DataState.Success -> {
                if (pricing.data.isEmpty()) {
                    Text(
                        stringResource(R.string.pricing_not_configured),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    pricing.data.forEach { item -> PricingItemCard(item) }
                }
            }
            else -> Unit
        }

        Spacer(Modifier.height(28.dp))
        PaymentEstimatorSection(estimatorViewModel, uiState.financingConfig)
    }
}

@Composable
private fun PricingItemCard(item: PricingItem) {
    val currency = NumberFormat.getCurrencyInstance(Locale.US)
    Card(modifier = Modifier.padding(bottom = 12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(item.category.labelRes()), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(item.unit.labelRes()), style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(6.dp))
            when {
                item.estimatedMin != null && item.estimatedMax != null -> Text(
                    stringResource(R.string.pricing_range, currency.format(item.estimatedMin), currency.format(item.estimatedMax)),
                    style = MaterialTheme.typography.headlineSmall,
                )
                item.startingPrice != null -> Text(
                    stringResource(R.string.pricing_starting_at, currency.format(item.startingPrice)),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            if (item.examinationRequired) {
                Text(
                    stringResource(R.string.pricing_examination_required),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (item.financingAvailable) {
                Text(
                    stringResource(R.string.pricing_financing_available),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (item.lastUpdatedMillis > 0) {
                val formatted = remember(item.lastUpdatedMillis) {
                    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(item.lastUpdatedMillis))
                }
                Text(
                    stringResource(R.string.pricing_last_updated, formatted),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PaymentEstimatorSection(viewModel: PaymentEstimatorViewModel, financingConfig: FinancingConfig) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currency = NumberFormat.getCurrencyInstance(Locale.US)

    LaunchedEffect(uiState.treatmentAmount, uiState.downPayment, uiState.termMonths, financingConfig) {
        viewModel.recalculate(financingConfig)
    }

    Column {
        SectionHeader(title = stringResource(R.string.estimator_title))

        OutlinedTextField(
            value = uiState.treatmentAmount,
            onValueChange = { viewModel.setTreatmentAmount(it) },
            label = { Text(stringResource(R.string.estimator_treatment_amount)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )
        OutlinedTextField(
            value = uiState.downPayment,
            onValueChange = { viewModel.setDownPayment(it) },
            label = { Text(stringResource(R.string.estimator_down_payment)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )

        Text(stringResource(R.string.estimator_term_title), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            financingConfig.availableTermsMonths.forEach { months ->
                SuggestionChip(
                    onClick = { viewModel.setTermMonths(months, financingConfig) },
                    label = { Text(stringResource(R.string.estimator_term_months, months)) },
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(
                if (uiState.isZeroInterestTerm) R.string.estimator_zero_interest_badge else R.string.estimator_interest_bearing_badge,
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )

        uiState.result?.let { result ->
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.estimator_monthly_payment) + ": " + currency.format(result.monthlyPayment),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                stringResource(R.string.estimator_total_of_payments) + ": " + currency.format(result.totalOfPayments),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (!result.isZeroInterest) {
                Text(
                    stringResource(R.string.estimator_total_interest) + ": " + currency.format(result.totalInterest),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        financingConfig.thirdPartyProviderName?.let { provider ->
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.estimator_third_party_note, provider),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))
        DisclaimerCard(text = stringResource(R.string.estimator_disclaimer))
    }
}
