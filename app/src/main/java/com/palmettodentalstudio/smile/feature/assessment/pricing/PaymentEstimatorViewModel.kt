package com.palmettodentalstudio.smile.feature.assessment.pricing

import androidx.lifecycle.ViewModel
import com.palmettodentalstudio.smile.core.domain.usecase.CalculateMonthlyPaymentUseCase
import com.palmettodentalstudio.smile.core.domain.usecase.PaymentEstimateInput
import com.palmettodentalstudio.smile.core.domain.usecase.PaymentEstimateResult
import com.palmettodentalstudio.smile.core.model.FinancingConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class PaymentEstimatorUiState(
    val treatmentAmount: String = "3000",
    val downPayment: String = "0",
    val termMonths: Int = 12,
    val isZeroInterestTerm: Boolean = true,
    val result: PaymentEstimateResult? = null,
)

@HiltViewModel
class PaymentEstimatorViewModel @Inject constructor(
    private val calculateMonthlyPayment: CalculateMonthlyPaymentUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentEstimatorUiState())
    val uiState: StateFlow<PaymentEstimatorUiState> = _uiState.asStateFlow()

    fun setTreatmentAmount(value: String) = update { it.copy(treatmentAmount = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setDownPayment(value: String) = update { it.copy(downPayment = value.filter { c -> c.isDigit() || c == '.' }) }

    fun setTermMonths(months: Int, config: FinancingConfig) = update {
        it.copy(termMonths = months, isZeroInterestTerm = months in config.zeroInterestExampleTermsMonths)
    }

    fun recalculate(config: FinancingConfig) = update { state ->
        val result = calculateMonthlyPayment(
            PaymentEstimateInput(
                treatmentAmount = state.treatmentAmount.toDoubleOrNull() ?: 0.0,
                downPayment = state.downPayment.toDoubleOrNull() ?: 0.0,
                termMonths = state.termMonths,
                annualPercentageRate = config.exampleAnnualPercentageRate,
                isZeroInterestTerm = state.isZeroInterestTerm,
            ),
        )
        state.copy(result = result)
    }

    private fun update(transform: (PaymentEstimatorUiState) -> PaymentEstimatorUiState) {
        _uiState.update(transform)
    }
}
