package com.palmettodentalstudio.smile.core.i18n

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.palmettodentalstudio.smile.core.model.AppLanguage
import com.palmettodentalstudio.smile.core.security.SecurePreferences
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Applies the patient's English/Spanish choice as a per-app locale override
 * (AppCompat's backported per-app language API works down to API 21, unlike
 * the platform's native per-app language settings which start at API 33).
 * The choice is persisted in [SecurePreferences] so it survives process
 * death and is available before the first Compose frame.
 */
@Singleton
class LocaleManager @Inject constructor(
    private val securePreferences: SecurePreferences,
) {
    fun currentLanguage(): AppLanguage = AppLanguage.fromTag(securePreferences.languageTag)

    fun applyPersistedLocale() {
        setLanguage(currentLanguage())
    }

    fun setLanguage(language: AppLanguage) {
        securePreferences.languageTag = language.tag
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
    }
}
