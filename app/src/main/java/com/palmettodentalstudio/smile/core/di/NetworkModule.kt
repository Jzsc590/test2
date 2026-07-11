package com.palmettodentalstudio.smile.core.di

import com.palmettodentalstudio.smile.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import javax.inject.Qualifier
import javax.inject.Singleton

/** True when local.properties / CI has supplied real Supabase credentials. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BackendConfigured

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL.ifBlank { PLACEHOLDER_URL },
        supabaseKey = BuildConfig.SUPABASE_ANON_KEY.ifBlank { PLACEHOLDER_KEY },
    ) {
        install(Postgrest)
        install(Auth)
        install(Storage)
    }

    @Provides
    @Singleton
    @BackendConfigured
    fun provideBackendConfigured(): Boolean =
        BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    // A syntactically valid placeholder so SupabaseClient can be constructed
    // (and Hilt's graph built) even before local.properties is filled in.
    // Every real network call still fails fast and is caught by repositories,
    // which fall back to "not configured" UI states rather than crashing.
    private const val PLACEHOLDER_URL = "https://placeholder.supabase.co"
    private const val PLACEHOLDER_KEY = "placeholder-anon-key"
}
