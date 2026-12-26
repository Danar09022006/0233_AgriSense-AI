package com.example.agrisenseai.ui.plants

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.agrisenseai.R
import com.example.agrisenseai.ui.components.AgriSearchBar
import com.example.agrisenseai.ui.components.EmptyStateView
import com.example.agrisenseai.ui.components.ErrorStateView
import com.example.agrisenseai.ui.components.LoadingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantListScreen(
    viewModel: PlantViewModel,
    onPlantClick: (String) -> Unit,
    onAddPlantClick: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadPlants()
    }

    LaunchedEffect(uiState.successMessageRes) {
        uiState.successMessageRes?.let { resId ->
            snackbarHostState.showSnackbar(context.getString(resId))
            viewModel.consumeEvents()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.plants_title)) },
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = stringResource(R.string.cd_profile)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddPlantClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.btn_add_plant)
                )
            }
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
                placeholder = stringResource(R.string.plants_search_hint),
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.spacing_md),
                    vertical = dimensionResource(R.dimen.spacing_xs)
                )
            )

            when {
                uiState.isLoading && uiState.plants.isEmpty() -> {
                    LoadingView()
                }
                uiState.errorMessage != null && uiState.plants.isEmpty() -> {
                    ErrorStateView(
                        message = uiState.errorMessage.orEmpty(),
                        onRetry = { viewModel.loadPlants() }
                    )
                }
                uiState.plants.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Default.Eco,
                        title = stringResource(R.string.plants_empty_title),
                        description = if (uiState.searchQuery.isNotBlank()) {
                            stringResource(R.string.plants_search_empty)
                        } else {
                            stringResource(R.string.plants_empty_desc)
                        },
                        actionLabel = if (uiState.searchQuery.isBlank()) {
                            stringResource(R.string.btn_add_plant)
                        } else {
                            null
                        },
                        onActionClick = if (uiState.searchQuery.isBlank()) onAddPlantClick else null
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = dimensionResource(R.dimen.spacing_md),
                            end = dimensionResource(R.dimen.spacing_md),
                            top = dimensionResource(R.dimen.spacing_xs),
                            bottom = dimensionResource(R.dimen.bottom_list_padding)
                        ),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        items(items = uiState.plants, key = { it.id }) { plant ->
                            PlantCardItem(
                                plant = plant,
                                onClick = { onPlantClick(plant.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

