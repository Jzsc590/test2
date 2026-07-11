package com.palmettodentalstudio.smile.core.domain.usecase

import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject
import kotlin.math.pow

/**
 * Pure, side-effect-free monthly payment estimator (product spec section
 * 17). No Android dependency, so it is directly unit-testable — see
 * test/.../CalculateMonthlyPaymentUseCaseTest.kt. Every output is clearly
 * an *estimate*; nothing here is a real financing offer.
 */
class CalculateMonthlyPaymentUseCase @Inject constructor() {

    operator fun invoke(input: PaymentEstimateInput): PaymentEstimateResult {
        val financedAmount = (input.treatmentAmount - input.downPayment).coerceAtLeast(0.0)

        if (financedAmount <= 0.0 || input.termMonths <= 0) {
            return PaymentEstimateResult(
                financedAmount = 0.0,
                monthlyPayment = 0.0,
                totalOfPayments = 0.0,
                totalInterest = 0.0,
                isZeroInterest = true,
            )
        }

        val isZeroInterest = input.isZeroInterestTerm || input.annualPercentageRate <= 0.0

        val monthlyPayment = if (isZeroInterest) {
            financedAmount / input.termMonths
        } else {
            val monthlyRate = input.annualPercentageRate / 100.0 / 12.0
            val factor = (1 + monthlyRate).pow(input.termMonths)
            financedAmount * (monthlyRate * factor) / (factor - 1)
        }

        val roundedMonthly = monthlyPayment.roundToCents()
        val totalOfPayments = (roundedMonthly * input.termMonths).roundToCents()
        val totalInterest = (totalOfPayments - financedAmount).coerceAtLeast(0.0).roundToCents()

        return PaymentEstimateResult(
            financedAmount = financedAmount.roundToCents(),
            monthlyPayment = roundedMonthly,
            totalOfPayments = totalOfPayments,
            totalInterest = if (isZeroInterest) 0.0 else totalInterest,
            isZeroInterest = isZeroInterest,
        )
    }

    private fun Double.roundToCents(): Double =
        BigDecimal(this).setScale(2, RoundingMode.HALF_UP).toDouble()
}

data class PaymentEstimateInput(
    val treatmentAmount: Double,
    val downPayment: Double,
    val termMonths: Int,
    val annualPercentageRate: Double,
    val isZeroInterestTerm: Boolean,
)

data class PaymentEstimateResult(
    val financedAmount: Double,
    val monthlyPayment: Double,
    val totalOfPayments: Double,
    val totalInterest: Double,
    val isZeroInterest: Boolean,
)
