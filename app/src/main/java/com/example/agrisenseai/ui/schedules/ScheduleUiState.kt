package com.example.agrisenseai.ui.schedules

import androidx.annotation.StringRes
import com.example.agrisenseai.data.remote.dto.ScheduleDto

data class ScheduleUiState(
    val schedules: List<ScheduleDto> = emptyList(),
    val searchQuery: String = "",
    val activePlantIdFilter: String? = null,
    val selectedActionFilter: String? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    @StringRes val validationErrorRes: Int? = null,
    @StringRes val successMessageRes: Int? = null,
    val isFormSaved: Boolean = false
) {
    val upcomingSchedules: List<ScheduleDto>
        get() = schedules.filter { !it.isCompleted }

    val completedSchedules: List<ScheduleDto>
        get() = schedules.filter { it.isCompleted }
}