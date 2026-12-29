package com.example.agrisenseai.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.example.agrisenseai.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogFormScreen(
    catalogId: String?,
    viewModel: CatalogViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val isEditMode = !catalogId.isNullOrBlank()

    var diseaseName by rememberSaveable { mutableStateOf("") }
    var hostPlant by rememberSaveable { mutableStateOf("") }
    var symptoms by rememberSaveable { mutableStateOf("") }
    var treatmentGuide by rememberSaveable { mutableStateOf("") }
    var isInitialized by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(catalogId) {
        if (!catalogId.isNullOrBlank()) {
            viewModel.selectCatalogById(catalogId)
        }
    }

    val editingEntry = remember(catalogId, uiState.selectedEntry, uiState.entries) {
        if (catalogId.isNullOrBlank()) null
        else uiState.selectedEntry?.takeIf { it.id == catalogId }
            ?: uiState.entries.firstOrNull { it.id == catalogId }
    }

    LaunchedEffect(editingEntry) {
        if (isEditMode && editingEntry != null && !isInitialized) {
            diseaseName = editingEntry.diseaseName
            hostPlant = editingEntry.hostPlant
            symptoms = editingEntry.symptoms
            treatmentGuide = editingEntry.treatmentGuide
            isInitialized = true
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.consumeEvents()
        }
    }

    LaunchedEffect(uiState.isFormSaved) {
        if (uiState.isFormSaved) {
            viewModel.consumeFormSaved()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) {
                            stringResource(R.string.catalog_edit_title)
                        } else {
                            stringResource(R.string.catalog_add_title)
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
        bottomBar = {
            Surface(
                shadowElevation = dimensionResource(R.dimen.elevation_card),
                color = MaterialTheme.colorScheme.surface
            ) {
                Button(
                    onClick = {
                        viewModel.saveCatalogEntry(
                            editingCatalogId = catalogId,
                            diseaseName = diseaseName,
                            hostPlant = hostPlant,
                            symptoms = symptoms,
                            treatmentGuide = treatmentGuide
                        )
                    },
                    enabled = !uiState.isSubmitting,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(dimensionResource(R.dimen.spacing_md))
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
            }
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
            OutlinedTextField(
                value = diseaseName,
                onValueChange = {
                    diseaseName = it
                    viewModel.clearFormErrors()
                },
                label = { Text(text = stringResource(R.string.label_disease_name)) },
                isError = uiState.diseaseNameErrorRes != null,
                supportingText = {
                    uiState.diseaseNameErrorRes?.let { Text(text = stringResource(it)) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = hostPlant,
                onValueChange = {
                    hostPlant = it
                    viewModel.clearFormErrors()
                },
                label = { Text(text = stringResource(R.string.label_host_plant)) },
                isError = uiState.hostPlantErrorRes != null,
                supportingText = {
                    uiState.hostPlantErrorRes?.let { Text(text = stringResource(it)) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = symptoms,
                onValueChange = {
                    symptoms = it
                    viewModel.clearFormErrors()
                },
                label = { Text(text = stringResource(R.string.label_disease_symptoms)) },
                isError = uiState.symptomsErrorRes != null,
                supportingText = {
                    uiState.symptomsErrorRes?.let { Text(text = stringResource(it)) }
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = treatmentGuide,
                onValueChange = {
                    treatmentGuide = it
                    viewModel.clearFormErrors()
                },
                label = { Text(text = stringResource(R.string.label_treatment_guide)) },
                isError = uiState.treatmentGuideErrorRes != null,
                supportingText = {
                    uiState.treatmentGuideErrorRes?.let { Text(text = stringResource(it)) }
                },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))
        }
    }
}