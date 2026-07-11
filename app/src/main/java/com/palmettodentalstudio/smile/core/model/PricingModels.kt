package com.palmettodentalstudio.smile.core.model

/**
 * Administrator-configured pricing ranges, loaded from Supabase
 * (`pricing_items` table). Never hard-coded in composables — when the
 * repository returns an empty list the pricing screen shows a
 * "contact the office" message instead of inventing numbers.
 */
data class PricingItem(
    val id: String,
    val category: PricingCategory,
    val displayName: String,
    val startingPrice: Double? = null,
    val estimatedMin: Double? = null,
    val estimatedMax: Double? = null,
    val unit: PricingUnit = PricingUnit.FLAT,
    val examinationRequired: Boolean = true,
    val financingAvailable: Boolean = true,
    val lastUpdatedMillis: Long = 0L,
    val notes: String? = null,
)

enum class PricingCategory {
    PROFESSIONAL_WHITENING,
    DENTAL_BONDING,
    PORCELAIN_VENEERS,
    CLEAR_ALIGNERS,
    DENTAL_IMPLANT,
    CROWN,
    BRIDGE,
    EMERGENCY_EXAMINATION,
    NEW_PATIENT_EXAMINATION,
    CLEANING,
}

enum class PricingUnit { FLAT, PER_TOOTH, PER_ARCH, PER_VISIT }

/**
 * Financing example configuration for the monthly payment estimator. Loaded
 * from Supabase (`financing_config`); falls back to sane, clearly-labeled
 * example terms if unconfigured so the calculator still functions offline.
 */
data class FinancingConfig(
    val availableTermsMonths: List<Int> = listOf(6, 12, 18, 24, 36, 48, 60),
    val zeroInterestExampleTermsMonths: Set<Int> = setOf(6, 12),
    val exampleAnnualPercentageRate: Double = 15.9,
    val thirdPartyProviderName: String? = null,
)
