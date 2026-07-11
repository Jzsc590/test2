package com.palmettodentalstudio.smile.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.palmettodentalstudio.smile.core.security.SecurePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SplashDestination {
    data object Onboarding : SplashDestination
    data object Home : SplashDestination
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val securePreferences: SecurePreferences,
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            // A brief, calm branded pause — never longer than needed (product
            // spec section 7: "Do not keep the splash screen visible longer
            // than necessary").
            delay(MINIMUM_DISPLAY_MILLIS)
            _destination.value = if (securePreferences.hasCompletedOnboarding) {
                SplashDestination.Home
            } else {
                SplashDestination.Onboarding
            }
        }
    }

    private companion object {
        const val MINIMUM_DISPLAY_MILLIS = 700L
    }
}
