package com.palmettodentalstudio.smile.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.i18n.LocaleManager
import com.palmettodentalstudio.smile.core.model.AppLanguage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val localeManager: LocaleManager,
) : ViewModel() {
    fun currentLanguage() = localeManager.currentLanguage()
    fun setLanguage(language: AppLanguage) = localeManager.setLanguage(language)
}

@Composable
fun LanguageScreen(viewModel: LanguageViewModel = hiltViewModel()) {
    var selected by remember { mutableStateOf(viewModel.currentLanguage()) }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(stringResource(R.string.onboarding_language_prompt), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(
                selected = selected == AppLanguage.ENGLISH,
                onClick = { selected = AppLanguage.ENGLISH; viewModel.setLanguage(AppLanguage.ENGLISH) },
                label = { Text(stringResource(R.string.onboarding_language_english)) },
            )
            FilterChip(
                selected = selected == AppLanguage.SPANISH,
                onClick = { selected = AppLanguage.SPANISH; viewModel.setLanguage(AppLanguage.SPANISH) },
                label = { Text(stringResource(R.string.onboarding_language_spanish)) },
            )
        }
    }
}
