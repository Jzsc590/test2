package com.palmettodentalstudio.smile.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.palmettodentalstudio.smile.R

@Composable
private fun StaticTextScreen(titleRes: Int, bodyRes: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(stringResource(titleRes), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(bodyRes), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun PrivacyScreen() = StaticTextScreen(R.string.privacy_title, R.string.privacy_body)

@Composable
fun TermsScreen() = StaticTextScreen(R.string.terms_title, R.string.terms_body)

@Composable
fun AccessibilityScreen() = StaticTextScreen(R.string.accessibility_title, R.string.accessibility_body)
