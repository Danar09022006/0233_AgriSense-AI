package com.example.agrisenseai.ui.plants

import androidx.annotation.StringRes
import com.example.agrisenseai.data.remote.dto.PlantDto

data class PlantUiState(
    val plants: List<PlantDto> = emptyList(),
    val selectedPlant: PlantDto? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    @StringRes val nameErrorRes: Int? = null,
    @StringRes val speciesErrorRes: Int? = null,
    @StringRes val locationErrorRes: Int? = null,
    @StringRes val successMessageRes: Int? = null,
    val isFormSaved: Boolean = false,
    val isPlantDeleted: Boolean = false
)