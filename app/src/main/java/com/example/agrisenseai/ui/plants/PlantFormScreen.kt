package com.example.agrisenseai.ui.plants

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.example.agrisenseai.R
import com.example.agrisenseai.data.local.LocalImageManager
import com.example.agrisenseai.ui.components.ImagePickerSection
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantFormScreen(
    plantId: String?,
    viewModel: PlantViewModel,
    localImageManager: LocalImageManager,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val isEditMode = !plantId.isNullOrBlank()

    var plantName by rememberSaveable { mutableStateOf("") }
    var species by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var existingLocalPath by rememberSaveable { mutableStateOf<String?>(null) }
    var isInitialized by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(plantId) {
        if (!plantId.isNullOrBlank()) {
            viewModel.loadPlantDetail(plantId)
        }
    }

    val editingPlant = remember(plantId, uiState.selectedPlant, uiState.plants) {
        if (plantId.isNullOrBlank()) null
        else uiState.selectedPlant?.takeIf { it.id == plantId }
            ?: uiState.plants.firstOrNull { it.id == plantId }
    }

    LaunchedEffect(editingPlant) {
        if (isEditMode && editingPlant != null && !isInitialized) {
            plantName = editingPlant.plantName
            species = editingPlant.species
            location = editingPlant.location
            existingLocalPath = editingPlant.localImagePath
            isInitialized = true
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(uiState.isFormSaved) {
        if (uiState.isFormSaved) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) {
                            stringResource(R.string.plant_edit_title)
                        } else {
                            stringResource(R.string.plant_add_title)
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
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
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Text(
                text = stringResource(R.string.label_plant_photo),
                style = MaterialTheme.typography.titleMedium
            )

            ImagePickerSection(
                localImageManager = localImageManager,
                selectedUri = selectedImageUri,
                existingLocalPath = existingLocalPath,
                onImageSelected = { uri -> selectedImageUri = uri },
                onCameraPermissionDenied = {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.err_camera_permission)
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))

            OutlinedTextField(
                value = plantName,
                onValueChange = {
                    plantName = it
                    viewModel.clearFormErrors()
                },
                label = { Text(text = stringResource(R.string.label_plant_name)) },
                isError = uiState.nameErrorRes != null,
                supportingText = {
                    uiState.nameErrorRes?.let { Text(text = stringResource(it)) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = species,
                onValueChange = {
                    species = it
                    viewModel.clearFormErrors()
                },
                label = { Text(text = stringResource(R.string.label_species)) },
                isError = uiState.speciesErrorRes != null,
                supportingText = {
                    uiState.speciesErrorRes?.let { Text(text = stringResource(it)) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = location,
                onValueChange = {
                    location = it
                    viewModel.clearFormErrors()
                },
                label = { Text(text = stringResource(R.string.label_location)) },
                isError = uiState.locationErrorRes != null,
                supportingText = {
                    uiState.locationErrorRes?.let { Text(text = stringResource(it)) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))

            Button(
                onClick = {
                    viewModel.savePlant(
                        editingPlantId = plantId,
                        plantName = plantName,
                        species = species,
                        location = location,
                        newImageUri = selectedImageUri,
                        previousLocalImagePath = existingLocalPath
                    )
                },
                enabled = !uiState.isSubmitting,
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height))
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_md))
                    )
                } else {
                    Text(
                        text = if (isEditMode) {
                            stringResource(R.string.btn_update)
                        } else {
                            stringResource(R.string.btn_save)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_lg)))
        }
    }
}