package com.example.agrisenseai.ui.plants

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.example.agrisenseai.R
import com.example.agrisenseai.ui.components.ConfirmDeleteDialog
import com.example.agrisenseai.ui.components.ErrorStateView
import com.example.agrisenseai.ui.components.LoadingView
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailScreen(
    plantId: String,
    viewModel: PlantViewModel,
    onNavigateBack: () -> Unit,
    onEditPlant: (String) -> Unit,
    onScanThisPlant: (String) -> Unit,
    onViewPlantDiagnoses: (String) -> Unit,
    onViewPlantSchedules: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val successMessage = uiState.successMessageRes?.let { stringResource(it) }

    LaunchedEffect(plantId) {
        viewModel.loadPlantDetail(plantId)
    }

    LaunchedEffect(uiState.isPlantDeleted) {
        if (uiState.isPlantDeleted) {
            onNavigateBack()
        }
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            snackbarHostState.showSnackbar(successMessage)
            viewModel.consumeEvents()
        }
    }

    LaunchedEffect(uiState.isPlantDeleted) {
        if (uiState.isPlantDeleted) {
            viewModel.consumeDeletedEvent()
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val plant = uiState.selectedPlant?.takeIf { it.id == plantId }

    if (showDeleteDialog && plant != null) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.plant_delete_title),
            message = stringResource(R.string.plant_delete_msg),
            onConfirm = {
                showDeleteDialog = false
                viewModel.deletePlant(plant)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.plant_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    if (plant != null) {
                        IconButton(onClick = { onEditPlant(plant.id) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.btn_edit)
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.btn_delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when {
            uiState.isLoading && plant == null -> {
                LoadingView(modifier = Modifier.padding(innerPadding))
            }
            plant == null -> {
                ErrorStateView(
                    message = uiState.errorMessage.orEmpty(),
                    onRetry = { viewModel.loadPlantDetail(plantId) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            else -> {
                val imageModel = remember(plant.localImagePath) {
                    plant.localImagePath
                        ?.takeIf { it.isNotBlank() }
                        ?.let { File(it) }
                        ?.takeIf { it.exists() }
                        ?: R.drawable.img_plant_placeholder
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.spacing_md)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    AsyncImage(
                        model = imageModel,
                        contentDescription = stringResource(R.string.cd_plant_photo),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.img_plant_placeholder),
                        error = painterResource(R.drawable.img_plant_placeholder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.plant_detail_image_height))
                            .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_lg)))
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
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
                            Text(
                                text = plant.plantName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = plant.species,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm)),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                                Text(
                                    text = plant.location,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!plant.localImagePath.isNullOrBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Folder,
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm)),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                                    Text(
                                        text = "${stringResource(R.string.label_local_path)}: ${plant.localImagePath}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Aksi Cepat Lintas Fitur (Scan AI, Riwayat Diagnosa, Jadwal Perawatan)
                    Button(
                        onClick = { onScanThisPlant(plant.id) },
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height))
                    ) {
                        Icon(
                            imageVector = Icons.Default.CenterFocusStrong,
                            contentDescription = null,
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                        Text(
                            text = stringResource(R.string.btn_scan_this_plant),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        OutlinedButton(
                            onClick = { onViewPlantDiagnoses(plant.id) },
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                            Text(text = stringResource(R.string.btn_view_plant_diagnoses), maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { onViewPlantSchedules(plant.id) },
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                            Text(text = stringResource(R.string.btn_view_plant_schedules), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
