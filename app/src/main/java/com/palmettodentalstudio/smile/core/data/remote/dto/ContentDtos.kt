package com.palmettodentalstudio.smile.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Mirrors the `pricing_items` table. See supabase/schema.sql. */
@Serializable
data class PricingItemDto(
    val id: String,
    val category: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("starting_price") val startingPrice: Double? = null,
    @SerialName("estimated_min") val estimatedMin: Double? = null,
    @SerialName("estimated_max") val estimatedMax: Double? = null,
    val unit: String = "FLAT",
    @SerialName("examination_required") val examinationRequired: Boolean = true,
    @SerialName("financing_available") val financingAvailable: Boolean = true,
    @SerialName("last_updated") val lastUpdated: String? = null,
    val notes: String? = null,
)

/** Mirrors the single-row `financing_config` table. */
@Serializable
data class FinancingConfigDto(
    @SerialName("available_terms_months") val availableTermsMonths: List<Int> = listOf(6, 12, 18, 24, 36, 48, 60),
    @SerialName("zero_interest_terms_months") val zeroInterestTermsMonths: List<Int> = listOf(6, 12),
    @SerialName("example_apr") val exampleApr: Double = 15.9,
    @SerialName("third_party_provider_name") val thirdPartyProviderName: String? = null,
)

/** Mirrors the `services` table. */
@Serializable
data class ServiceItemDto(
    val id: String,
    val locale: String = "en",
    val category: String,
    val name: String,
    @SerialName("short_description") val shortDescription: String,
    @SerialName("long_description") val longDescription: String,
    @SerialName("hero_image_url") val heroImageUrl: String? = null,
    @SerialName("related_concerns") val relatedConcerns: List<String> = emptyList(),
    @SerialName("related_pricing_id") val relatedPricingId: String? = null,
)

/** Mirrors the `education_articles` table. */
@Serializable
data class EducationArticleDto(
    val id: String,
    val locale: String = "en",
    val title: String,
    val summary: String,
    val body: String,
    val category: String? = null,
    @SerialName("hero_image_url") val heroImageUrl: String? = null,
)

/** Mirrors the single-row `office_config` table. */
@Serializable
data class OfficeConfigDto(
    @SerialName("practice_name") val practiceName: String,
    @SerialName("phone_number") val phoneNumber: String,
    val email: String,
    val address: String,
    @SerialName("booking_url") val bookingUrl: String? = null,
    @SerialName("maps_query") val mapsQuery: String? = null,
)
