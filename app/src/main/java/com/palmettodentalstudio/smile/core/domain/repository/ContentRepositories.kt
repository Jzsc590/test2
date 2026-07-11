package com.palmettodentalstudio.smile.core.domain.repository

import com.palmettodentalstudio.smile.core.model.AppLanguage
import com.palmettodentalstudio.smile.core.model.EducationArticle
import com.palmettodentalstudio.smile.core.model.FinancingConfig
import com.palmettodentalstudio.smile.core.model.OfficeConfig
import com.palmettodentalstudio.smile.core.model.PricingItem
import com.palmettodentalstudio.smile.core.model.ServiceItem

interface OfficeConfigRepository {
    /** Always returns a usable [OfficeConfig] (falls back to BuildConfig values if Supabase is unreachable). */
    suspend fun getOfficeConfig(): OfficeConfig
}

interface PricingRepository {
    /** Empty list means "not configured" — the pricing screen must show a contact-office message, never invented numbers. */
    suspend fun getPricingItems(): Result<List<PricingItem>>
    suspend fun getFinancingConfig(): Result<FinancingConfig>
}

interface ServicesRepository {
    suspend fun getServices(language: AppLanguage): Result<List<ServiceItem>>
    suspend fun getServiceById(id: String): Result<ServiceItem?>
    suspend fun getEducationArticles(language: AppLanguage): Result<List<EducationArticle>>
    suspend fun getArticleById(id: String): Result<EducationArticle?>
}
