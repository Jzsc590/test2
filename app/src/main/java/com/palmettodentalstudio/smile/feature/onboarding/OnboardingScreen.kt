package com.palmettodentalstudio.smile.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.model.AppLanguage
import com.palmettodentalstudio.smile.core.ui.components.PrimaryButton
import com.palmettodentalstudio.smile.core.ui.components.TextLinkButton
import kotlinx.coroutines.launch

private data class OnboardingSlide(val titleRes: Int, val bodyRes: Int)

private val slides = listOf(
    OnboardingSlide(R.string.onboarding_slide1_title, R.string.onboarding_slide1_body),
    OnboardingSlide(R.string.onboarding_slide2_title, R.string.onboarding_slide2_body),
    OnboardingSlide(R.string.onboarding_slide3_title, R.string.onboarding_slide3_body),
)

@Composable
fun OnboardingRoute(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    var selectedLanguage by remember { mutableStateOf(viewModel.currentLanguage()) }

    OnboardingScreen(
        selectedLanguage = selectedLanguage,
        onLanguageSelected = {
            selectedLanguage = it
            viewModel.selectLanguage(it)
        },
        onFinished = {
            viewModel.completeOnboarding()
            onFinished()
        },
    )
}

@Composable
private fun OnboardingScreen(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onFinished: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextLinkButton(text = stringResource(R.string.action_skip), onClick = onFinished)
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
        ) { page ->
            val slide = slides[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(slide.titleRes),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(slide.bodyRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            slides.indices.forEach { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (isSelected) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(dotColor(isSelected)),
                )
            }
        }

        Text(
            text = stringResource(R.string.onboarding_language_prompt),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedLanguage == AppLanguage.ENGLISH,
                onClick = { onLanguageSelected(AppLanguage.ENGLISH) },
                label = { Text(stringResource(R.string.onboarding_language_english)) },
            )
            FilterChip(
                selected = selectedLanguage == AppLanguage.SPANISH,
                onClick = { onLanguageSelected(AppLanguage.SPANISH) },
                label = { Text(stringResource(R.string.onboarding_language_spanish)) },
            )
        }

        Spacer(Modifier.height(24.dp))

        PrimaryButton(
            text = if (pagerState.currentPage == slides.lastIndex) {
                stringResource(R.string.action_get_started)
            } else {
                stringResource(R.string.action_continue)
            },
            onClick = {
                if (pagerState.currentPage == slides.lastIndex) {
                    onFinished()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
        )
    }
}

@Composable
private fun dotColor(isSelected: Boolean): Color =
    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
