package com.example.agrisenseai.ui.diagnosis

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.agrisenseai.R
import com.example.agrisenseai.data.remote.dto.DiagnosisDto
import com.example.agrisenseai.ui.components.AgriSearchBar
import com.example.agrisenseai.ui.components.EmptyStateView
import com.example.agrisenseai.ui.components.ErrorStateView
import com.example.agrisenseai.ui.components.InlineLoadingBar
import com.example.agrisenseai.ui.components.LoadingView
import com.example.agrisenseai.ui.components.PlantFilterBanner
import com.example.agrisenseai.ui.components.StatusBadge
import com.example.agrisenseai.ui.theme.StatusPendingBg
import com.example.agrisenseai.ui.theme.StatusPendingText
import com.example.agrisenseai.ui.theme.StatusVerifiedBg
import com.example.agrisenseai.ui.theme.StatusVerifiedText
import com.example.agrisenseai.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosisHistoryScreen(
    plantIdFilter: String?,
    viewModel: DiagnosisViewModel,
    onNavigateBack: () -> Unit,
    onDiagnosisClick: (String) -> Unit,
    plantNameFilter: String? = null,
    onClearPlantFilter: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val successMessage = uiState.successMessageRes?.let { stringResource(it) }

    LaunchedEffect(plantIdFilter) {
        viewModel.loadDiagnoses(plantId = plantIdFilter)
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            snackbarHostState.showSnackbar(successMessage)
            viewModel.consumeEvents()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.diagnosis_history_title)) },
                actions = {
                    IconButton(
                        onClick = { viewModel.loadDiagnoses(plantId = uiState.activePlantIdFilter) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh)
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AgriSearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
                placeholder = stringResource(R.string.diagnosis_search_hint),
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.spacing_md),
                    vertical = dimensionResource(R.dimen.spacing_xs)
                )
            )
            if (!plantNameFilter.isNullOrBlank() && uiState.activePlantIdFilter != null && onClearPlantFilter != null) {
                PlantFilterBanner(
                    plantName = plantNameFilter,
                    onClearFilter = {
                        viewModel.loadDiagnoses(plantId = null)
                        onClearPlantFilter()
                    }
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.spacing_md)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
            ) {
                item {
                    FilterChip(
                        selected = uiState.verifyFilter == DiagnosisVerifyFilter.ALL,
                        onClick = { viewModel.onVerifyFilterChange(DiagnosisVerifyFilter.ALL) },
                        label = { Text(text = stringResource(R.string.filter_all)) }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.verifyFilter == DiagnosisVerifyFilter.VERIFIED,
                        onClick = { viewModel.onVerifyFilterChange(DiagnosisVerifyFilter.VERIFIED) },
                        label = { Text(text = stringResource(R.string.filter_verified)) }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.verifyFilter == DiagnosisVerifyFilter.UNVERIFIED,
                        onClick = { viewModel.onVerifyFilterChange(DiagnosisVerifyFilter.UNVERIFIED) },
                        label = { Text(text = stringResource(R.string.filter_unverified)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
            InlineLoadingBar(isVisible = uiState.isLoading && uiState.diagnoses.isNotEmpty())

            when {
                uiState.isLoading && uiState.diagnoses.isEmpty() -> {
                    LoadingView()
                }
                uiState.errorMessage != null && uiState.diagnoses.isEmpty() -> {
                    ErrorStateView(
                        message = uiState.errorMessage.orEmpty(),
                        onRetry = { viewModel.loadDiagnoses(plantId = plantIdFilter) }
                    )
                }
                uiState.diagnoses.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Default.History,
                        title = stringResource(R.string.diagnosis_empty_title),
                        description = stringResource(R.string.diagnosis_empty_desc)
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            horizontal = dimensionResource(R.dimen.spacing_md),
                            vertical = dimensionResource(R.dimen.spacing_xs)
                        ),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        items(items = uiState.diagnoses, key = { it.id }) { item ->
                            DiagnosisHistoryCard(
                                diagnosis = item,
                                showOwnerName = uiState.isAdmin,
                                onClick = { onDiagnosisClick(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosisHistoryCard(
    diagnosis: DiagnosisDto,
    showOwnerName: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_lg)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.elevation_card)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = diagnosis.diseaseName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                StatusBadge(
                    text = if (diagnosis.isVerifiedByExpert) {
                        stringResource(R.string.badge_verified)
                    } else {
                        stringResource(R.string.badge_pending_verify)
                    },
                    backgroundColor = if (diagnosis.isVerifiedByExpert) StatusVerifiedBg else StatusPendingBg,
                    contentColor = if (diagnosis.isVerifiedByExpert) StatusVerifiedText else StatusPendingText
                )
            }

            if (!diagnosis.plantName.isNullOrBlank()) {
                Text(
                    text = diagnosis.plantName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (showOwnerName && !diagnosis.ownerName.isNullOrBlank()) {
                Text(
                    text = "${stringResource(R.string.label_owner_name)}: ${diagnosis.ownerName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${stringResource(R.string.label_confidence)}: ${
                        stringResource(R.string.label_confidence_format, diagnosis.confidenceScore)
                    }",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = DateUtils.formatDisplayDateTime(diagnosis.scanDate),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}