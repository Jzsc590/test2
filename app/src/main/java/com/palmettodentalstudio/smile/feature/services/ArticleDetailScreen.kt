package com.palmettodentalstudio.smile.feature.services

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.ui.components.FullScreenError
import com.palmettodentalstudio.smile.core.ui.components.FullScreenLoading

@Composable
fun ArticleDetailScreen(
    viewModel: ArticleDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is DataState.Loading -> FullScreenLoading()
        is DataState.Error -> FullScreenError(message = stringResource(R.string.error_generic))
        is DataState.Success -> {
            val article = state.data ?: return FullScreenError(message = stringResource(R.string.error_generic))
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(article.title, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(16.dp))
                Text(article.body, style = MaterialTheme.typography.bodyLarge)
            }
        }
        else -> Unit
    }
}
