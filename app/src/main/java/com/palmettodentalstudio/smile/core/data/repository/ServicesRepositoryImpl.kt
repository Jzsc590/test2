package com.palmettodentalstudio.smile.core.data.repository

import com.palmettodentalstudio.smile.core.data.remote.dto.EducationArticleDto
import com.palmettodentalstudio.smile.core.data.remote.dto.ServiceItemDto
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.domain.repository.ServicesRepository
import com.palmettodentalstudio.smile.core.model.AppLanguage
import com.palmettodentalstudio.smile.core.model.ConcernOption
import com.palmettodentalstudio.smile.core.model.EducationArticle
import com.palmettodentalstudio.smile.core.model.ServiceCategory
import com.palmettodentalstudio.smile.core.model.ServiceItem
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServicesRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
) : ServicesRepository {

    override suspend fun getServices(language: AppLanguage): Result<List<ServiceItem>> = safeApiCall {
        val localized = supabaseClient.postgrest.from("services")
            .select { filter { eq("locale", language.tag) } }
            .decodeList<ServiceItemDto>()
        val results = localized.ifEmpty {
            supabaseClient.postgrest.from("services")
                .select { filter { eq("locale", AppLanguage.ENGLISH.tag) } }
                .decodeList<ServiceItemDto>()
        }
        results.map { it.toDomain() }
    }

    override suspend fun getServiceById(id: String): Result<ServiceItem?> = safeApiCall {
        supabaseClient.postgrest.from("services")
            .select {
                filter { eq("id", id) }
            }
            .decodeSingleOrNull<ServiceItemDto>()
            ?.toDomain()
    }

    override suspend fun getEducationArticles(language: AppLanguage): Result<List<EducationArticle>> = safeApiCall {
        val localized = supabaseClient.postgrest.from("education_articles")
            .select { filter { eq("locale", language.tag) } }
            .decodeList<EducationArticleDto>()
        val results = localized.ifEmpty {
            supabaseClient.postgrest.from("education_articles")
                .select { filter { eq("locale", AppLanguage.ENGLISH.tag) } }
                .decodeList<EducationArticleDto>()
        }
        results.map { it.toDomain() }
    }

    override suspend fun getArticleById(id: String): Result<EducationArticle?> = safeApiCall {
        supabaseClient.postgrest.from("education_articles")
            .select {
                filter { eq("id", id) }
            }
            .decodeSingleOrNull<EducationArticleDto>()
            ?.toDomain()
    }

    private fun ServiceItemDto.toDomain(): ServiceItem = ServiceItem(
        id = id,
        category = runCatching { ServiceCategory.valueOf(category) }.getOrDefault(ServiceCategory.COSMETIC),
        name = name,
        shortDescription = shortDescription,
        longDescription = longDescription,
        heroImageUrl = heroImageUrl,
        relatedConcerns = relatedConcerns.mapNotNull { runCatching { ConcernOption.valueOf(it) }.getOrNull() }.toSet(),
        relatedPricingId = relatedPricingId,
    )

    private fun EducationArticleDto.toDomain(): EducationArticle = EducationArticle(
        id = id,
        title = title,
        summary = summary,
        body = body,
        category = category?.let { runCatching { ServiceCategory.valueOf(it) }.getOrNull() },
        heroImageUrl = heroImageUrl,
    )
}
