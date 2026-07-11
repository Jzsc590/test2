package com.palmettodentalstudio.smile.core.model

enum class ServiceCategory { COSMETIC, RESTORATIVE, PREVENTIVE, IMPLANTS, EMERGENCY, ORTHODONTIC }

data class ServiceItem(
    val id: String,
    val category: ServiceCategory,
    val name: String,
    val shortDescription: String,
    val longDescription: String,
    val heroImageUrl: String? = null,
    val relatedConcerns: Set<ConcernOption> = emptySet(),
    val relatedPricingId: String? = null,
)

data class EducationArticle(
    val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val category: ServiceCategory? = null,
    val heroImageUrl: String? = null,
)
