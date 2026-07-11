package com.palmettodentalstudio.smile.core.data.repository

import com.palmettodentalstudio.smile.BuildConfig
import com.palmettodentalstudio.smile.core.data.remote.dto.OfficeConfigDto
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.domain.repository.OfficeConfigRepository
import com.palmettodentalstudio.smile.core.model.OfficeConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Office contact information always has a usable value: build-time
 * BuildConfig fields (from local.properties, see app/build.gradle.kts) act
 * as the source of truth, with an optional `office_config` row in Supabase
 * allowed to override individual fields without shipping a new app build.
 */
@Singleton
class OfficeConfigRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
) : OfficeConfigRepository {

    private val fallback = OfficeConfig(
        phoneNumber = BuildConfig.OFFICE_PHONE,
        email = BuildConfig.OFFICE_EMAIL,
        address = BuildConfig.OFFICE_ADDRESS,
        bookingUrl = BuildConfig.OFFICE_BOOKING_URL.ifBlank { null },
    )

    override suspend fun getOfficeConfig(): OfficeConfig {
        val remote = safeApiCall {
            supabaseClient.postgrest.from("office_config")
                .select()
                .decodeSingleOrNull<OfficeConfigDto>()
        }.getOrNull()

        return remote?.let {
            OfficeConfig(
                practiceName = it.practiceName,
                phoneNumber = it.phoneNumber,
                email = it.email,
                address = it.address,
                bookingUrl = it.bookingUrl,
                mapsQuery = it.mapsQuery ?: it.address,
            )
        } ?: fallback
    }
}
