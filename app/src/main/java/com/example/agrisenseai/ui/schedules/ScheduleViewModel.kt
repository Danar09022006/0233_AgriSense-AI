package com.example.agrisenseai.ui.schedules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenseai.R
import com.example.agrisenseai.data.remote.dto.ScheduleDto
import com.example.agrisenseai.data.repository.ScheduleRepository
import com.example.agrisenseai.util.DateUtils
import com.example.agrisenseai.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ScheduleViewModel(
    private val scheduleRepository: ScheduleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun loadSchedules(
        plantId: String? = _uiState.value.activePlantIdFilter,
        query: String = _uiState.value.searchQuery,
        actionType: String? = _uiState.value.selectedActionFilter
    ) {
        _uiState.update {
            it.copy(
                activePlantIdFilter = plantId,
                searchQuery = query,
                selectedActionFilter = actionType
            )
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = scheduleRepository.getSchedules(
                    search = query,
                    plantId = plantId,
                    actionType = actionType
                )
            ) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            schedules = result.data,
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadSchedules(query = newQuery)
        }
    }

    fun onActionFilterChange(actionType: String?) {
        loadSchedules(actionType = actionType)
    }

    fun saveSchedule(
        editingSchedule: ScheduleDto?,
        plantId: String?,
        actionType: String,
        scheduleDate: String,
        notes: String
    ) {
        if (editingSchedule == null && plantId.isNullOrBlank()) {
            _uiState.update { it.copy(validationErrorRes = R.string.err_select_plant_first) }
            return
        }
        if (scheduleDate.isBlank()) {
            _uiState.update { it.copy(validationErrorRes = R.string.err_date_required) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    validationErrorRes = null
                )
            }

            val result = if (editingSchedule == null) {
                scheduleRepository.createSchedule(
                    plantId = plantId.orEmpty(),
                    actionType = actionType,
                    scheduleDate = scheduleDate,
                    notes = notes
                )
            } else {
                scheduleRepository.updateSchedule(
                    id = editingSchedule.id,
                    actionType = actionType,
                    scheduleDate = scheduleDate,
                    notes = notes
                )
            }

            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isFormSaved = true,
                            successMessageRes = if (editingSchedule == null) {
                                R.string.msg_schedule_saved
                            } else {
                                R.string.msg_schedule_updated
                            }
                        )
                    }
                    loadSchedules()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun toggleCompleted(schedule: ScheduleDto) {
        val nextCompleted = !schedule.isCompleted
        viewModelScope.launch {
            when (
                val result = scheduleRepository.updateSchedule(
                    id = schedule.id,
                    isCompleted = nextCompleted
                )
            ) {
                is Resource.Success -> {
                    val updatedFromServer = result.data
                    // Pertahankan plantName & species karena PATCH schedules hanya mengembalikan kolom tabel care_schedules
                    val merged = updatedFromServer.copy(
                        plantName = updatedFromServer.plantName ?: schedule.plantName,
                        species = updatedFromServer.species ?: schedule.species
                    )
                    _uiState.update { state ->
                        val nextList = state.schedules
                            .map { if (it.id == schedule.id) merged else it }
                            .sortedWith(
                                compareBy<ScheduleDto> { it.isCompleted }
                                    .thenBy { DateUtils.normalizeToApiDate(it.scheduleDate) }
                            )
                        state.copy(
                            schedules = nextList,
                            successMessageRes = R.string.msg_schedule_updated
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun deleteSchedule(scheduleId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = scheduleRepository.deleteSchedule(scheduleId)) {
                is Resource.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            schedules = state.schedules.filterNot { it.id == scheduleId },
                            successMessageRes = R.string.msg_schedule_deleted
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun consumeEvents() {
        _uiState.update {
            it.copy(
                isFormSaved = false,
                successMessageRes = null,
                validationErrorRes = null,
                errorMessage = null
            )
        }
    }

    fun resetState() {
        searchJob?.cancel()
        _uiState.value = ScheduleUiState()
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 300L
    }
}