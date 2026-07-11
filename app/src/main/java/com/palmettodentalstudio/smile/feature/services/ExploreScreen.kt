package com.palmettodentalstudio.smile.feature.services

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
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
import com.palmettodentalstudio.smile.core.model.EducationArticle
import com.palmettodentalstudio.smile.core.model.ServiceItem
import com.palmettodentalstudio.smile.core.ui.components.FullScreenError
import com.palmettodentalstudio.smile.core.ui.components.FullScreenLoading
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.labels.labelRes

@Composable
fun ExploreScreen(
    onServiceSelected: (String) -> Unit,
    onArticleSelected: (String) -> Unit,
    viewModel: ExploreViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val services = uiState.services) {
        is DataState.Loading -> FullScreenLoading()
        is DataState.Error -> FullScreenError(message = stringResource(R.string.explore_empty_state))
        is DataState.Success -> LazyColumn(contentPadding = PaddingValues(24.dp)) {
            item {
                Text(stringResource(R.string.explore_title), style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(20.dp))
                SectionHeader(title = stringResource(R.string.explore_services_section))
            }
            items(services.data) { service ->
                ServiceRow(service, onClick = { onServiceSelected(service.id) })
                Spacer(Modifier.height(12.dp))
            }
            item {
                Spacer(Modifier.height(12.dp))
                SectionHeader(title = stringResource(R.string.explore_education_section))
            }
            val articles = (uiState.articles as? DataState.Success)?.data.orEmpty()
            items(articles) { article ->
                ArticleRow(article, onClick = { onArticleSelected(article.id) })
                Spacer(Modifier.height(12.dp))
            }
        }
        else -> Unit
    }
}

@Composable
private fun ServiceRow(service: ServiceItem, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(service.category.labelRes()), style = MaterialTheme.typography.labelMedium)
            Text(service.name, style = MaterialTheme.typography.titleSmall)
            Text(
                service.shortDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ArticleRow(article: EducationArticle, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(article.title, style = MaterialTheme.typography.titleSmall)
            Text(
                article.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
