package com.example.agrisenseai.ui.diagnosis

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.agrisenseai.R
import com.example.agrisenseai.data.local.LocalImageManager
import com.example.agrisenseai.ui.components.ImagePickerSection
import com.example.agrisenseai.ui.components.LoadingView
import com.example.agrisenseai.ui.plants.PlantViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanAiScreen(
    preselectedPlantId: String?,
    plantViewModel: PlantViewModel,
    diagnosisViewModel: DiagnosisViewModel,
    localImageManager: LocalImageManager,
    onScanSuccessNavigateDetail: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val plantState by plantViewModel.uiState.collectAsState()
    val diagnosisState by diagnosisViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var selectedPlantId by rememberSaveable(preselectedPlantId) {
        mutableStateOf(preselectedPlantId)
    }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var plantMenuExpanded by remember { mutableStateOf(false) }

    val cameraPermissionError = stringResource(R.string.err_camera_permission)
    val validationErrorText = diagnosisState.validationErrorRes?.let { stringResource(it) }

    LaunchedEffect(Unit) {
        if (plantState.plants.isEmpty()) {
            plantViewModel.loadPlants()
        }
    }

    LaunchedEffect(preselectedPlantId, plantState.plants) {
        if (!preselectedPlantId.isNullOrBlank()) {
            selectedPlantId = preselectedPlantId
        } else if (selectedPlantId.isNullOrBlank() && plantState.plants.isNotEmpty()) {
            selectedPlantId = plantState.plants.first().id
        }
    }

    LaunchedEffect(validationErrorText) {
        if (validationErrorText != null) {
            snackbarHostState.showSnackbar(validationErrorText)
            diagnosisViewModel.consumeEvents()
        }
    }

    LaunchedEffect(diagnosisState.errorMessage) {
        diagnosisState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            diagnosisViewModel.consumeEvents()
        }
    }

    LaunchedEffect(diagnosisState.scannedDiagnosisId) {
        diagnosisState.scannedDiagnosisId?.let { newId ->
            selectedImageUri = null
            diagnosisViewModel.consumeEvents()
            onScanSuccessNavigateDetail(newId)
        }
    }

    val selectedPlant = remember(selectedPlantId, plantState.plants) {
        plantState.plants.firstOrNull { it.id == selectedPlantId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.scan_title)) },
                actions = {
                    IconButton(onClick = onOpenHistory) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = stringResource(R.string.diagnosis_history_title)
                        )
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = stringResource(R.string.cd_profile)
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (diagnosisState.isScanning) {
            LoadingView(
                message = stringResource(R.string.scan_loading_msg),
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.spacing_md)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
            ) {
                Text(
                    text = stringResource(R.string.scan_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Akses cepat ke Riwayat Diagnosa (terutama memudahkan Admin / Pakar Agronomi)
                OutlinedButton(
                    onClick = onOpenHistory,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Text(text = stringResource(R.string.btn_open_history))
                }

                // Pilih Tanaman yang Akan Di-Scan
                if (plantState.plants.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        ),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md))
                    ) {
                        Text(
                            text = stringResource(R.string.scan_no_plants_warning),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(dimensionResource(R.dimen.spacing_md))
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
                        Text(
                            text = stringResource(R.string.scan_select_plant),
                            style = MaterialTheme.typography.titleMedium
                        )

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedPlant?.let { "${it.plantName} (${it.species})" }.orEmpty(),
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                placeholder = {
                                    Text(text = stringResource(R.string.scan_select_plant_hint))
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { plantMenuExpanded = true }
                            )

                            DropdownMenu(
                                expanded = plantMenuExpanded,
                                onDismissRequest = { plantMenuExpanded = false },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                plantState.plants.forEach { plant ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = plant.plantName,
                                                    style = MaterialTheme.typography.bodyLarge
                                                )
                                                Text(
                                                    text = plant.species,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedPlantId = plant.id
                                            plantMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Ambil / Pilih Foto Daun
                ImagePickerSection(
                    localImageManager = localImageManager,
                    selectedUri = selectedImageUri,
                    hintText = stringResource(R.string.scan_photo_hint),
                    onImageSelected = { uri -> selectedImageUri = uri },
                    onCameraPermissionDenied = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(cameraPermissionError)
                        }
                    }
                )

                Button(
                    onClick = {
                        diagnosisViewModel.scanPlantDisease(
                            plantId = selectedPlantId,
                            imageUri = selectedImageUri
                        )
                    },
                    enabled = plantState.plants.isNotEmpty() && !diagnosisState.isScanning,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.button_height))
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Text(
                        text = stringResource(R.string.btn_start_scan),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))
            }
        }
    }
}