package com.palmettodentalstudio.smile.core.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CalculateMonthlyPaymentUseCaseTest {

    private lateinit var calculate: CalculateMonthlyPaymentUseCase

    @Before
    fun setUp() {
        calculate = CalculateMonthlyPaymentUseCase()
    }

    @Test
    fun `zero-interest term splits the financed amount evenly`() {
        val result = calculate(
            PaymentEstimateInput(
                treatmentAmount = 1200.0,
                downPayment = 0.0,
                termMonths = 12,
                annualPercentageRate = 15.9,
                isZeroInterestTerm = true,
            ),
        )

        assertEquals(1200.0, result.financedAmount, 0.001)
        assertEquals(100.0, result.monthlyPayment, 0.001)
        assertEquals(1200.0, result.totalOfPayments, 0.001)
        assertEquals(0.0, result.totalInterest, 0.001)
        assertTrue(result.isZeroInterest)
    }

    @Test
    fun `down payment reduces the financed amount before splitting`() {
        val result = calculate(
            PaymentEstimateInput(
                treatmentAmount = 1200.0,
                downPayment = 200.0,
                termMonths = 10,
                annualPercentageRate = 0.0,
                isZeroInterestTerm = true,
            ),
        )

        assertEquals(1000.0, result.financedAmount, 0.001)
        assertEquals(100.0, result.monthlyPayment, 0.001)
    }

    @Test
    fun `interest-bearing term produces a monthly payment above the flat split`() {
        val result = calculate(
            PaymentEstimateInput(
                treatmentAmount = 3000.0,
                downPayment = 0.0,
                termMonths = 24,
                annualPercentageRate = 15.9,
                isZeroInterestTerm = false,
            ),
        )

        val flatSplit = 3000.0 / 24.0
        assertTrue(result.monthlyPayment > flatSplit)
        assertTrue(result.totalInterest > 0.0)
        assertEquals(result.financedAmount + result.totalInterest, result.totalOfPayments, 0.05)
        assertTrue(!result.isZeroInterest)
    }

    @Test
    fun `a zero or negative apr is always treated as zero interest`() {
        val result = calculate(
            PaymentEstimateInput(
                treatmentAmount = 600.0,
                downPayment = 0.0,
                termMonths = 6,
                annualPercentageRate = 0.0,
                isZeroInterestTerm = false,
            ),
        )

        assertTrue(result.isZeroInterest)
        assertEquals(100.0, result.monthlyPayment, 0.001)
    }

    @Test
    fun `down payment covering the full amount produces no financed balance`() {
        val result = calculate(
            PaymentEstimateInput(
                treatmentAmount = 500.0,
                downPayment = 500.0,
                termMonths = 12,
                annualPercentageRate = 15.9,
                isZeroInterestTerm = false,
            ),
        )

        assertEquals(0.0, result.financedAmount, 0.001)
        assertEquals(0.0, result.monthlyPayment, 0.001)
    }

    @Test
    fun `a down payment larger than the treatment amount does not go negative`() {
        val result = calculate(
            PaymentEstimateInput(
                treatmentAmount = 400.0,
                downPayment = 900.0,
                termMonths = 12,
                annualPercentageRate = 15.9,
                isZeroInterestTerm = false,
            ),
        )

        assertEquals(0.0, result.financedAmount, 0.001)
        assertEquals(0.0, result.monthlyPayment, 0.001)
    }

    @Test
    fun `zero term months does not divide by zero`() {
        val result = calculate(
            PaymentEstimateInput(
                treatmentAmount = 1000.0,
                downPayment = 0.0,
                termMonths = 0,
                annualPercentageRate = 15.9,
                isZeroInterestTerm = false,
            ),
        )

        assertEquals(0.0, result.monthlyPayment, 0.001)
    }
}
