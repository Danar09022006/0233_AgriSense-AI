package com.example.agrisenseai.ui.diagnosis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.agrisenseai.R
import com.example.agrisenseai.ui.components.ConfirmDeleteDialog
import com.example.agrisenseai.ui.components.ErrorStateView
import com.example.agrisenseai.ui.components.LoadingView
import com.example.agrisenseai.ui.components.StatusBadge
import com.example.agrisenseai.ui.theme.BadgeAdminBg
import com.example.agrisenseai.ui.theme.BadgeAdminText
import com.example.agrisenseai.ui.theme.StatusPendingBg
import com.example.agrisenseai.ui.theme.StatusPendingText
import com.example.agrisenseai.ui.theme.StatusVerifiedBg
import com.example.agrisenseai.ui.theme.StatusVerifiedText
import com.example.agrisenseai.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosisDetailScreen(
    diagnosisId: String,
    viewModel: DiagnosisViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isAdmin = remember { viewModel.isAdmin() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val successMessage = uiState.successMessageRes?.let { stringResource(it) }

    LaunchedEffect(diagnosisId) {
        viewModel.selectDiagnosisById(diagnosisId)
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            snackbarHostState.showSnackbar(successMessage)
            viewModel.consumeEvents()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.consumeEvents()
        }
    }

    LaunchedEffect(uiState.isDiagnosisDeleted) {
        if (uiState.isDiagnosisDeleted) {
            viewModel.consumeEvents()
            onNavigateBack()
        }
    }

    val diagnosis = uiState.selectedDiagnosis?.takeIf { it.id == diagnosisId }

    if (showDeleteDialog && diagnosis != null) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.diagnosis_delete_title),
            message = stringResource(R.string.diagnosis_delete_msg),
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteDiagnosis(diagnosis.id)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.diagnosis_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    if (diagnosis != null) {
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
            uiState.isLoading && diagnosis == null -> {
                LoadingView(modifier = Modifier.padding(innerPadding))
            }
            diagnosis == null -> {
                ErrorStateView(
                    message = uiState.errorMessage.orEmpty(),
                    onRetry = { viewModel.selectDiagnosisById(diagnosisId) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            else -> {
                var verifiedInput by rememberSaveable(diagnosis.id, diagnosis.isVerifiedByExpert) {
                    mutableStateOf(diagnosis.isVerifiedByExpert)
                }
                var expertNotesInput by rememberSaveable(diagnosis.id, diagnosis.expertNotes) {
                    mutableStateOf(diagnosis.expertNotes.orEmpty())
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.spacing_md)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    // Kartu Ringkasan Penyakit & Confidence Score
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
                            StatusBadge(
                                text = if (diagnosis.isVerifiedByExpert) {
                                    stringResource(R.string.badge_verified)
                                } else {
                                    stringResource(R.string.badge_pending_verify)
                                },
                                backgroundColor = if (diagnosis.isVerifiedByExpert) StatusVerifiedBg else StatusPendingBg,
                                contentColor = if (diagnosis.isVerifiedByExpert) StatusVerifiedText else StatusPendingText
                            )

                            Text(
                                text = diagnosis.diseaseName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (!diagnosis.plantName.isNullOrBlank()) {
                                val plantSubtitle = if (!diagnosis.species.isNullOrBlank()) {
                                    "${diagnosis.plantName} (${diagnosis.species})"
                                } else {
                                    diagnosis.plantName
                                }
                                Text(
                                    text = plantSubtitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (!diagnosis.ownerName.isNullOrBlank()) {
                                Text(
                                    text = "${stringResource(R.string.label_owner_name)}: ${diagnosis.ownerName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = "${stringResource(R.string.label_scan_date)}: ${
                                    DateUtils.formatDisplayDateTime(diagnosis.scanDate)
                                }",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.label_confidence),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = stringResource(
                                        R.string.label_confidence_format,
                                        diagnosis.confidenceScore
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            val progressFraction = (diagnosis.confidenceScore / 100.0)
                                .toFloat()
                                .coerceIn(0f, 1f)

                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.progress_bar_height))
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_sm))),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }

                    // Gejala Terdeteksi
                    DetailSectionCard(
                        title = stringResource(R.string.label_symptoms),
                        content = diagnosis.symptoms
                    )

                    // Rekomendasi Penanganan AI
                    DetailSectionCard(
                        title = stringResource(R.string.label_treatment),
                        content = diagnosis.treatmentRecommendation
                    )

                    // Catatan Pakar Agronomi
                    DetailSectionCard(
                        title = stringResource(R.string.label_expert_notes),
                        content = diagnosis.expertNotes?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.label_no_expert_notes)
                    )

                    // Role-Based UI: Panel Validasi Khusus Admin / Pakar Agronomi (REQ-04 & REQ-13)
                    if (isAdmin) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_lg)),
                            colors = CardDefaults.cardColors(containerColor = BadgeAdminBg)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.spacing_md)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = BadgeAdminText
                                    )
                                    Text(
                                        text = stringResource(R.string.expert_verify_section_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BadgeAdminText
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Checkbox(
                                        checked = verifiedInput,
                                        onCheckedChange = { verifiedInput = it }
                                    )
                                    Text(
                                        text = stringResource(R.string.label_verify_checkbox),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                OutlinedTextField(
                                    value = expertNotesInput,
                                    onValueChange = { expertNotesInput = it },
                                    label = { Text(text = stringResource(R.string.label_expert_notes)) },
                                    placeholder = { Text(text = stringResource(R.string.label_expert_notes_hint)) },
                                    minLines = 3,
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = {
                                        viewModel.verifyDiagnosis(
                                            diagnosisId = diagnosis.id,
                                            isVerified = verifiedInput,
                                            expertNotes = expertNotesInput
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
                                            text = stringResource(R.string.btn_save_verification),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Disclaimer Keamanan AI
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.spacing_md)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
                        ) {
                            Text(
                                text = stringResource(R.string.label_ai_disclaimer_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = uiState.disclaimer?.takeIf { it.isNotBlank() }
                                    ?: stringResource(R.string.label_ai_disclaimer_default),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    content: String
) {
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
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}