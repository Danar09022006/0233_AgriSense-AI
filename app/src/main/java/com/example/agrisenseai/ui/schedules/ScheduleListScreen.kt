package com.example.agrisenseai.ui.schedules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import com.example.agrisenseai.R
import com.example.agrisenseai.data.remote.dto.ScheduleDto
import com.example.agrisenseai.ui.components.AgriSearchBar
import com.example.agrisenseai.ui.components.ConfirmDeleteDialog
import com.example.agrisenseai.ui.components.EmptyStateView
import com.example.agrisenseai.ui.components.ErrorStateView
import com.example.agrisenseai.ui.components.InlineLoadingBar
import com.example.agrisenseai.ui.components.LoadingView
import com.example.agrisenseai.ui.components.PlantFilterBanner
import com.example.agrisenseai.ui.components.StatusBadge
import com.example.agrisenseai.ui.plants.PlantViewModel
import com.example.agrisenseai.ui.theme.StatusPendingBg
import com.example.agrisenseai.ui.theme.StatusPendingText
import com.example.agrisenseai.ui.theme.StatusVerifiedBg
import com.example.agrisenseai.ui.theme.StatusVerifiedText
import com.example.agrisenseai.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleListScreen(
    plantIdFilter: String?,
    scheduleViewModel: ScheduleViewModel,
    plantViewModel: PlantViewModel,
    onNavigateBack: (() -> Unit)? = null,
    onOpenProfile: () -> Unit
) {
    val uiState by scheduleViewModel.uiState.collectAsState()
    val plantState by plantViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingSchedule by remember { mutableStateOf<ScheduleDto?>(null) }
    var deletingSchedule by remember { mutableStateOf<ScheduleDto?>(null) }

    val actionWatering = stringResource(R.string.action_watering)
    val actionFertilizing = stringResource(R.string.action_fertilizing)
    val actionTreatment = stringResource(R.string.action_treatment)
    val actionPruning = stringResource(R.string.action_pruning)
    val actionFilters = remember(actionWatering, actionFertilizing, actionTreatment, actionPruning) {
        listOf(actionWatering, actionFertilizing, actionTreatment, actionPruning)
    }

    val successMessage = uiState.successMessageRes?.let { stringResource(it) }
    val validationMessage = uiState.validationErrorRes?.let { stringResource(it) }

    LaunchedEffect(plantIdFilter) {
        scheduleViewModel.loadSchedules(plantId = plantIdFilter)
        if (plantState.plants.isEmpty()) {
            plantViewModel.loadPlants()
        }
    }

    LaunchedEffect(uiState.isFormSaved) {
        if (uiState.isFormSaved) {
            showFormDialog = false
            editingSchedule = null
        }
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            snackbarHostState.showSnackbar(successMessage)
            scheduleViewModel.consumeEvents()
        }
    }

    LaunchedEffect(validationMessage) {
        if (validationMessage != null) {
            snackbarHostState.showSnackbar(validationMessage)
            scheduleViewModel.consumeEvents()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            scheduleViewModel.consumeEvents()
        }
    }

    if (showFormDialog) {
        ScheduleFormDialog(
            editingSchedule = editingSchedule,
            plants = plantState.plants,
            defaultPlantId = plantIdFilter,
            isSubmitting = uiState.isSubmitting,
            onDismiss = {
                showFormDialog = false
                editingSchedule = null
            },
            onSave = { plantId, actionType, scheduleDate, notes ->
                scheduleViewModel.saveSchedule(
                    editingSchedule = editingSchedule,
                    plantId = plantId,
                    actionType = actionType,
                    scheduleDate = scheduleDate,
                    notes = notes
                )
            }
        )
    }

    deletingSchedule?.let { target ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.schedule_delete_title),
            message = stringResource(R.string.schedule_delete_msg),
            onConfirm = {
                deletingSchedule = null
                scheduleViewModel.deleteSchedule(target.id)
            },
            onDismiss = { deletingSchedule = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.schedules_title)) },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { scheduleViewModel.loadSchedules(plantId = uiState.activePlantIdFilter) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh)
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingSchedule = null
                    showFormDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.btn_add_schedule)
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
                onQueryChange = scheduleViewModel::onSearchQueryChange,
                placeholder = stringResource(R.string.schedules_search_hint),
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.spacing_md),
                    vertical = dimensionResource(R.dimen.spacing_xs)
                )
            )

            val filteredPlantName = remember(uiState.activePlantIdFilter, plantState.plants) {
                uiState.activePlantIdFilter?.let { id ->
                    plantState.plants.firstOrNull { it.id == id }?.plantName
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.spacing_md)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedActionFilter == null,
                        onClick = { scheduleViewModel.onActionFilterChange(null) },
                        label = { Text(text = stringResource(R.string.filter_all)) }
                    )
                }
                items(actionFilters) { action ->
                    FilterChip(
                        selected = uiState.selectedActionFilter.equals(action, ignoreCase = true),
                        onClick = { scheduleViewModel.onActionFilterChange(action) },
                        label = { Text(text = action) }
                    )
                }

                if (!filteredPlantName.isNullOrBlank()) {
                    item {
                        PlantFilterBanner(
                            plantName = filteredPlantName,
                            onClearFilter = { scheduleViewModel.loadSchedules(plantId = null) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
            InlineLoadingBar(isVisible = uiState.isLoading && uiState.schedules.isNotEmpty())

            when {
                uiState.isLoading && uiState.schedules.isEmpty() -> {
                    LoadingView()
                }
                uiState.errorMessage != null && uiState.schedules.isEmpty() -> {
                    ErrorStateView(
                        message = uiState.errorMessage.orEmpty(),
                        onRetry = { scheduleViewModel.loadSchedules(plantId = plantIdFilter) }
                    )
                }
                uiState.schedules.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Default.CalendarMonth,
                        title = stringResource(R.string.schedules_empty_title),
                        description = stringResource(R.string.schedules_empty_desc),
                        actionLabel = stringResource(R.string.btn_add_schedule),
                        onActionClick = {
                            editingSchedule = null
                            showFormDialog = true
                        }
                    )
                }
                else -> {
                    val upcoming = uiState.upcomingSchedules
                    val completed = uiState.completedSchedules

                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = dimensionResource(R.dimen.spacing_md),
                            end = dimensionResource(R.dimen.spacing_md),
                            top = dimensionResource(R.dimen.spacing_xs),
                            bottom = dimensionResource(R.dimen.bottom_list_padding)
                        ),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        // Kelompok 1: Jadwal Mendatang (REQ-17)
                        if (upcoming.isNotEmpty()) {
                            item(key = "header_upcoming") {
                                Text(
                                    text = "${stringResource(R.string.section_upcoming)} (${upcoming.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_xs))
                                )
                            }
                            items(items = upcoming, key = { it.id }) { schedule ->
                                ScheduleCardItem(
                                    schedule = schedule,
                                    onToggleComplete = { scheduleViewModel.toggleCompleted(schedule) },
                                    onEdit = {
                                        editingSchedule = schedule
                                        showFormDialog = true
                                    },
                                    onDelete = { deletingSchedule = schedule }
                                )
                            }
                        }

                        // Kelompok 2: Jadwal Selesai (REQ-17)
                        if (completed.isNotEmpty()) {
                            item(key = "header_completed") {
                                Text(
                                    text = "${stringResource(R.string.section_completed)} (${completed.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_sm))
                                )
                            }
                            items(items = completed, key = { it.id }) { schedule ->
                                ScheduleCardItem(
                                    schedule = schedule,
                                    onToggleComplete = { scheduleViewModel.toggleCompleted(schedule) },
                                    onEdit = {
                                        editingSchedule = schedule
                                        showFormDialog = true
                                    },
                                    onDelete = { deletingSchedule = schedule }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleCardItem(
    schedule: ScheduleDto,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val textDecoration = if (schedule.isCompleted) {
        TextDecoration.LineThrough
    } else {
        TextDecoration.None
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_lg)),
        colors = CardDefaults.cardColors(
            containerColor = if (schedule.isCompleted) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.elevation_card)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_sm)),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = schedule.isCompleted,
                onCheckedChange = { onToggleComplete() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = dimensionResource(R.dimen.spacing_xxs)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                ) {
                    StatusBadge(
                        text = schedule.actionType,
                        backgroundColor = if (schedule.isCompleted) StatusVerifiedBg else StatusPendingBg,
                        contentColor = if (schedule.isCompleted) StatusVerifiedText else StatusPendingText
                    )
                }

                if (!schedule.plantName.isNullOrBlank()) {
                    Text(
                        text = schedule.plantName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textDecoration = textDecoration
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm)),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xxs)))
                    Text(
                        text = DateUtils.formatDisplayDate(schedule.scheduleDate),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = textDecoration
                    )
                }

                if (!schedule.notes.isNullOrBlank()) {
                    Text(
                        text = schedule.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = textDecoration
                    )
                }
            }

            Column {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.btn_edit),
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.btn_delete),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                    )
                }
            }
        }
    }
}