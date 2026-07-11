package com.palmettodentalstudio.smile.core.data.repository

import com.palmettodentalstudio.smile.core.data.remote.dto.FinancingConfigDto
import com.palmettodentalstudio.smile.core.data.remote.dto.PricingItemDto
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.domain.repository.PricingRepository
import com.palmettodentalstudio.smile.core.model.FinancingConfig
import com.palmettodentalstudio.smile.core.model.PricingCategory
import com.palmettodentalstudio.smile.core.model.PricingItem
import com.palmettodentalstudio.smile.core.model.PricingUnit
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PricingRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
) : PricingRepository {

    override suspend fun getPricingItems(): Result<List<PricingItem>> = safeApiCall {
        supabaseClient.postgrest.from("pricing_items")
            .select()
            .decodeList<PricingItemDto>()
            .mapNotNull { it.toDomainOrNull() }
    }

    override suspend fun getFinancingConfig(): Result<FinancingConfig> = safeApiCall {
        val dto = supabaseClient.postgrest.from("financing_config")
            .select()
            .decodeSingleOrNull<FinancingConfigDto>()
            ?: return@safeApiCall FinancingConfig()

        FinancingConfig(
            availableTermsMonths = dto.availableTermsMonths,
            zeroInterestExampleTermsMonths = dto.zeroInterestTermsMonths.toSet(),
            exampleAnnualPercentageRate = dto.exampleApr,
            thirdPartyProviderName = dto.thirdPartyProviderName,
        )
    }

    private fun PricingItemDto.toDomainOrNull(): PricingItem? {
        val mappedCategory = runCatching { PricingCategory.valueOf(category) }.getOrNull() ?: return null
        return PricingItem(
            id = id,
            category = mappedCategory,
            displayName = displayName,
            startingPrice = startingPrice,
            estimatedMin = estimatedMin,
            estimatedMax = estimatedMax,
            unit = runCatching { PricingUnit.valueOf(unit) }.getOrDefault(PricingUnit.FLAT),
            examinationRequired = examinationRequired,
            financingAvailable = financingAvailable,
            lastUpdatedMillis = lastUpdated?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() } ?: 0L,
            notes = notes,
        )
    }
}
