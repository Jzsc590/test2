package com.palmettodentalstudio.smile.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.common.DataState
import com.palmettodentalstudio.smile.core.model.OfficeConfig
import com.palmettodentalstudio.smile.core.model.ServiceItem
import com.palmettodentalstudio.smile.core.ui.components.EmergencyButton
import com.palmettodentalstudio.smile.core.ui.components.PrimaryButton
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.components.TrustBadgeRow
import com.palmettodentalstudio.smile.core.ui.util.launchDialer
import com.palmettodentalstudio.smile.core.ui.util.launchDirections

@Composable
fun HomeRoute(
    onStartAssessment: () -> Unit,
    onEmergency: () -> Unit,
    onRequestAppointment: () -> Unit,
    onExploreServices: () -> Unit,
    onViewPricing: () -> Unit,
    onAskQuestion: () -> Unit,
    onServiceSelected: (String) -> Unit,
    onOpenLanguage: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    HomeScreen(
        officeConfig = uiState.officeConfig,
        services = uiState.services,
        onStartAssessment = onStartAssessment,
        onEmergency = onEmergency,
        onRequestAppointment = onRequestAppointment,
        onCallOffice = { phone -> context.launchDialer(phone) },
        onGetDirections = { query -> context.launchDirections(query) },
        onExploreServices = onExploreServices,
        onViewPricing = onViewPricing,
        onAskQuestion = onAskQuestion,
        onServiceSelected = onServiceSelected,
        onOpenLanguage = onOpenLanguage,
    )
}

@Composable
private fun HomeScreen(
    officeConfig: OfficeConfig?,
    services: DataState<List<ServiceItem>>,
    onStartAssessment: () -> Unit,
    onEmergency: () -> Unit,
    onRequestAppointment: () -> Unit,
    onCallOffice: (String) -> Unit,
    onGetDirections: (String) -> Unit,
    onExploreServices: () -> Unit,
    onViewPricing: () -> Unit,
    onAskQuestion: () -> Unit,
    onServiceSelected: (String) -> Unit,
    onOpenLanguage: () -> Unit,
) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        item { HomeHeader(onOpenLanguage = onOpenLanguage) }
        item {
            HeroCard(
                onStartAssessment = onStartAssessment,
                onEmergency = onEmergency,
            )
        }
        item {
            Column {
                SectionHeader(title = stringResource(R.string.home_quick_actions_title))
                QuickActionsGrid(
                    officeConfig = officeConfig,
                    onRequestAppointment = onRequestAppointment,
                    onCallOffice = onCallOffice,
                    onGetDirections = onGetDirections,
                    onExploreServices = onExploreServices,
                    onViewPricing = onViewPricing,
                    onAskQuestion = onAskQuestion,
                )
            }
        }
        item {
            Column {
                SectionHeader(title = stringResource(R.string.home_popular_services_title))
                when (services) {
                    is DataState.Success -> ServicesRow(services.data, onServiceSelected)
                    else -> Unit
                }
            }
        }
        item { HowItWorksSection() }
        item { FinalCtaSection(onStartAssessment) }
    }
}

@Composable
private fun HomeHeader(onOpenLanguage: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
        Row {
            IconButton(onClick = onOpenLanguage) {
                Icon(Icons.Filled.Language, contentDescription = stringResource(R.string.onboarding_language_prompt))
            }
            IconButton(onClick = {}) {
                Icon(Icons.Filled.Notifications, contentDescription = null)
            }
        }
    }
}

@Composable
private fun HeroCard(onStartAssessment: () -> Unit, onEmergency: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                stringResource(R.string.home_hero_headline),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.home_hero_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(20.dp))
            PrimaryButton(text = stringResource(R.string.home_hero_primary_cta), onClick = onStartAssessment)
            Spacer(Modifier.height(12.dp))
            EmergencyButton(text = stringResource(R.string.home_hero_secondary_cta), onClick = onEmergency)
            Spacer(Modifier.height(16.dp))
            TrustBadgeRow(
                badges = listOf(
                    stringResource(R.string.home_trust_private),
                    stringResource(R.string.home_trust_time),
                    stringResource(R.string.home_trust_no_obligation),
                    stringResource(R.string.home_trust_bilingual),
                    stringResource(R.string.home_trust_reviewed),
                ),
            )
        }
    }
}

private data class QuickAction(val icon: ImageVector, val labelRes: Int, val onClick: () -> Unit)

@Composable
private fun QuickActionsGrid(
    officeConfig: OfficeConfig?,
    onRequestAppointment: () -> Unit,
    onCallOffice: (String) -> Unit,
    onGetDirections: (String) -> Unit,
    onExploreServices: () -> Unit,
    onViewPricing: () -> Unit,
    onAskQuestion: () -> Unit,
) {
    val actions = listOf(
        QuickAction(Icons.Filled.CalendarMonth, R.string.home_quick_action_appointment, onRequestAppointment),
        QuickAction(Icons.Filled.Call, R.string.home_quick_action_call, { officeConfig?.let { onCallOffice(it.phoneNumber) } }),
        QuickAction(Icons.Filled.Place, R.string.home_quick_action_directions, { officeConfig?.let { onGetDirections(it.mapsQuery) } }),
        QuickAction(Icons.Filled.Explore, R.string.home_quick_action_services, onExploreServices),
        QuickAction(Icons.Filled.Payments, R.string.home_quick_action_pricing, onViewPricing),
        QuickAction(Icons.Filled.Chat, R.string.home_quick_action_question, onAskQuestion),
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.height(180.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        gridItems(actions) { action ->
            Card(
                onClick = action.onClick,
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(action.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(action.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun ServicesRow(services: List<ServiceItem>, onServiceSelected: (String) -> Unit) {
    if (services.isEmpty()) return
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(services) { service ->
            Card(
                onClick = { onServiceSelected(service.id) },
                modifier = Modifier.width(200.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(service.name, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        service.shortDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                    )
                }
            }
        }
    }
}

@Composable
private fun HowItWorksSection() {
    Column {
        SectionHeader(title = stringResource(R.string.home_how_it_works_title))
        val steps = listOf(
            R.string.home_how_it_works_step1,
            R.string.home_how_it_works_step2,
            R.string.home_how_it_works_step3,
        )
        steps.forEachIndexed { index, res ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, androidx.compose.foundation.shape.CircleShape),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${index + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(stringResource(res), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun FinalCtaSection(onStartAssessment: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.home_final_cta_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton(text = stringResource(R.string.home_final_cta_button), onClick = onStartAssessment)
        }
    }
}
