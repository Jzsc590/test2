package com.palmettodentalstudio.smile.core.model

/**
 * Centralized office information. Every phone number, address, email, and
 * booking link shown in the app must be read from this type — never
 * hard-coded inside a composable. Populated from BuildConfig (build-time
 * local.properties) with an optional Supabase override for values that may
 * change without a new app release (see OfficeConfigRepository).
 */
data class OfficeConfig(
    val practiceName: String = "Palmetto Dental Studio",
    val phoneNumber: String,
    val email: String,
    val address: String,
    val bookingUrl: String?,
    val mapsQuery: String = address,
) {
    val isConfigured: Boolean
        get() = phoneNumber.isNotBlank() && !phoneNumber.contains("000-000-0000")
}
