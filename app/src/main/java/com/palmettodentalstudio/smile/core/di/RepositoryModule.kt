package com.palmettodentalstudio.smile.core.di

import com.palmettodentalstudio.smile.core.data.repository.AppointmentRepositoryImpl
import com.palmettodentalstudio.smile.core.data.repository.AssessmentRepositoryImpl
import com.palmettodentalstudio.smile.core.data.repository.EmergencyRepositoryImpl
import com.palmettodentalstudio.smile.core.data.repository.LeadRepositoryImpl
import com.palmettodentalstudio.smile.core.data.repository.OfficeConfigRepositoryImpl
import com.palmettodentalstudio.smile.core.data.repository.PhotoRepositoryImpl
import com.palmettodentalstudio.smile.core.data.repository.PreviewRepositoryImpl
import com.palmettodentalstudio.smile.core.data.repository.PricingRepositoryImpl
import com.palmettodentalstudio.smile.core.data.repository.ServicesRepositoryImpl
import com.palmettodentalstudio.smile.core.data.repository.StaffAuthRepositoryImpl
import com.palmettodentalstudio.smile.core.data.repository.StaffTaskRepositoryImpl
import com.palmettodentalstudio.smile.core.domain.preview.ImagePreviewProvider
import com.palmettodentalstudio.smile.core.domain.preview.NoOpImagePreviewProvider
import com.palmettodentalstudio.smile.core.domain.repository.AppointmentRepository
import com.palmettodentalstudio.smile.core.domain.repository.AssessmentRepository
import com.palmettodentalstudio.smile.core.domain.repository.EmergencyRepository
import com.palmettodentalstudio.smile.core.domain.repository.LeadRepository
import com.palmettodentalstudio.smile.core.domain.repository.OfficeConfigRepository
import com.palmettodentalstudio.smile.core.domain.repository.PhotoRepository
import com.palmettodentalstudio.smile.core.domain.repository.PreviewRepository
import com.palmettodentalstudio.smile.core.domain.repository.PricingRepository
import com.palmettodentalstudio.smile.core.domain.repository.ServicesRepository
import com.palmettodentalstudio.smile.core.domain.repository.StaffAuthRepository
import com.palmettodentalstudio.smile.core.domain.repository.StaffTaskRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds every domain repository interface to its Supabase/Room-backed
 * implementation. Screens and use cases depend only on the interfaces
 * (core/domain/repository), never on this module or the impl classes,
 * which keeps the presentation and domain layers free of Supabase/Room
 * types per the Clean Architecture requirement in the product spec.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindOfficeConfigRepository(impl: OfficeConfigRepositoryImpl): OfficeConfigRepository

    @Binds
    @Singleton
    abstract fun bindPricingRepository(impl: PricingRepositoryImpl): PricingRepository

    @Binds
    @Singleton
    abstract fun bindServicesRepository(impl: ServicesRepositoryImpl): ServicesRepository

    @Binds
    @Singleton
    abstract fun bindAssessmentRepository(impl: AssessmentRepositoryImpl): AssessmentRepository

    @Binds
    @Singleton
    abstract fun bindPhotoRepository(impl: PhotoRepositoryImpl): PhotoRepository

    @Binds
    @Singleton
    abstract fun bindEmergencyRepository(impl: EmergencyRepositoryImpl): EmergencyRepository

    @Binds
    @Singleton
    abstract fun bindAppointmentRepository(impl: AppointmentRepositoryImpl): AppointmentRepository

    @Binds
    @Singleton
    abstract fun bindLeadRepository(impl: LeadRepositoryImpl): LeadRepository

    @Binds
    @Singleton
    abstract fun bindStaffAuthRepository(impl: StaffAuthRepositoryImpl): StaffAuthRepository

    @Binds
    @Singleton
    abstract fun bindStaffTaskRepository(impl: StaffTaskRepositoryImpl): StaffTaskRepository

    @Binds
    @Singleton
    abstract fun bindPreviewRepository(impl: PreviewRepositoryImpl): PreviewRepository

    @Binds
    @Singleton
    abstract fun bindImagePreviewProvider(impl: NoOpImagePreviewProvider): ImagePreviewProvider
}
