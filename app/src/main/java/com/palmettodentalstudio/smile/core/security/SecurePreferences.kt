package com.palmettodentalstudio.smile.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.palmettodentalstudio.smile.core.model.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Encrypted key-value store (AES256-GCM via Jetpack Security) for small,
 * sensitive local state: staff session token, language preference, and
 * onboarding/consent flags. Assessment answers and photos live in the Room
 * database instead (see core/database), which is protected separately by
 * SQLCipher-backed encryption in [com.palmettodentalstudio.smile.core.database.SupportFactoryProvider].
 */
@Singleton
class SecurePreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "palmetto_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    var languageTag: String
        get() = prefs.getString(KEY_LANGUAGE, null) ?: AppLanguage.ENGLISH.tag
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_DONE, value).apply()

    var staffAccessToken: String?
        get() = prefs.getString(KEY_STAFF_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_STAFF_TOKEN, value).apply()

    var staffRefreshToken: String?
        get() = prefs.getString(KEY_STAFF_REFRESH_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_STAFF_REFRESH_TOKEN, value).apply()

    fun clearStaffSession() {
        prefs.edit()
            .remove(KEY_STAFF_TOKEN)
            .remove(KEY_STAFF_REFRESH_TOKEN)
            .apply()
    }

    private companion object {
        const val KEY_LANGUAGE = "language_tag"
        const val KEY_ONBOARDING_DONE = "onboarding_done"
        const val KEY_STAFF_TOKEN = "staff_access_token"
        const val KEY_STAFF_REFRESH_TOKEN = "staff_refresh_token"
    }
}
