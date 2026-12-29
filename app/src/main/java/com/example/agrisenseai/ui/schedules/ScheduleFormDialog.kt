package com.example.agrisenseai.ui.schedules

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.agrisenseai.R
import com.example.agrisenseai.data.remote.dto.PlantDto
import com.example.agrisenseai.data.remote.dto.ScheduleDto
import com.example.agrisenseai.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleFormDialog(
    editingSchedule: ScheduleDto?,
    plants: List<PlantDto>,
    defaultPlantId: String?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (plantId: String?, actionType: String, scheduleDate: String, notes: String) -> Unit
) {
    val isEditMode = editingSchedule != null

    val actionWatering = stringResource(R.string.action_watering)
    val actionFertilizing = stringResource(R.string.action_fertilizing)
    val actionTreatment = stringResource(R.string.action_treatment)
    val actionPruning = stringResource(R.string.action_pruning)
    val actionOptions = remember(actionWatering, actionFertilizing, actionTreatment, actionPruning) {
        listOf(actionWatering, actionFertilizing, actionTreatment, actionPruning)
    }

    var selectedPlantId by rememberSaveable {
        mutableStateOf(
            editingSchedule?.plantId
                ?: defaultPlantId
                ?: plants.firstOrNull()?.id
        )
    }
    var selectedActionType by rememberSaveable {
        mutableStateOf(editingSchedule?.actionType ?: actionWatering)
    }
    var scheduleDateApi by rememberSaveable {
        mutableStateOf(
            if (editingSchedule != null) {
                DateUtils.normalizeToApiDate(editingSchedule.scheduleDate)
            } else {
                DateUtils.todayApiFormat()
            }
        )
    }
    var notes by rememberSaveable {
        mutableStateOf(editingSchedule?.notes.orEmpty())
    }

    var plantMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedPlant = remember(selectedPlantId, plants) {
        plants.firstOrNull { it.id == selectedPlantId }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.apiDateToMillis(scheduleDateApi)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            scheduleDateApi = DateUtils.millisToApiDate(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(text = stringResource(R.string.btn_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.btn_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text = if (isEditMode) {
                    stringResource(R.string.schedule_edit_title)
                } else {
                    stringResource(R.string.schedule_add_title)
                },
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
            ) {
                // Pemilihan Tanaman (editable hanya saat Tambah baru)
                if (!isEditMode) {
                    if (plants.isEmpty()) {
                        Text(
                            text = stringResource(R.string.scan_no_plants_warning),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedPlant?.plantName.orEmpty(),
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(text = stringResource(R.string.scan_select_plant)) },
                                placeholder = { Text(text = stringResource(R.string.scan_select_plant_hint)) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { plantMenuExpanded = true }
                            )

                            DropdownMenu(
                                expanded = plantMenuExpanded,
                                onDismissRequest = { plantMenuExpanded = false }
                            ) {
                                plants.forEach { plant ->
                                    DropdownMenuItem(
                                        text = { Text(text = plant.plantName) },
                                        onClick = {
                                            selectedPlantId = plant.id
                                            plantMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else if (!editingSchedule?.plantName.isNullOrBlank()) {
                    Text(
                        text = editingSchedule?.plantName.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Pilih Jenis Tindakan
                Text(
                    text = stringResource(R.string.label_action_type),
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                ) {
                    items(actionOptions) { option ->
                        FilterChip(
                            selected = selectedActionType.equals(option, ignoreCase = true),
                            onClick = { selectedActionType = option },
                            label = { Text(text = option) }
                        )
                    }
                }

                // Pilih Tanggal via Material 3 DatePicker
                OutlinedTextField(
                    value = DateUtils.formatDisplayDate(scheduleDateApi),
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    label = { Text(text = stringResource(R.string.label_schedule_date)) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = stringResource(R.string.btn_pick_date)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                )

                // Catatan / Dosis Perawatan
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(text = stringResource(R.string.label_schedule_notes)) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_md)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        selectedPlantId,
                        selectedActionType,
                        scheduleDateApi,
                        notes
                    )
                },
                enabled = !isSubmitting && (isEditMode || plants.isNotEmpty())
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                    )
                } else {
                    Text(
                        text = if (isEditMode) {
                            stringResource(R.string.btn_update)
                        } else {
                            stringResource(R.string.btn_save)
                        }
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text(text = stringResource(R.string.btn_cancel))
            }
        }
    )
}