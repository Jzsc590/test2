package com.palmettodentalstudio.smile.feature.onboarding

import androidx.lifecycle.ViewModel
import com.palmettodentalstudio.smile.core.i18n.LocaleManager
import com.palmettodentalstudio.smile.core.model.AppLanguage
import com.palmettodentalstudio.smile.core.security.SecurePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val securePreferences: SecurePreferences,
    private val localeManager: LocaleManager,
) : ViewModel() {

    fun currentLanguage(): AppLanguage = localeManager.currentLanguage()

    fun selectLanguage(language: AppLanguage) {
        localeManager.setLanguage(language)
    }

    fun completeOnboarding() {
        securePreferences.hasCompletedOnboarding = true
    }
}
