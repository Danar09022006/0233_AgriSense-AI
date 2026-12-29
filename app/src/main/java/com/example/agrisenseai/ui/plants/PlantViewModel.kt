package com.example.agrisenseai.ui.plants

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenseai.R
import com.example.agrisenseai.data.remote.dto.PlantDto
import com.example.agrisenseai.data.repository.PlantRepository
import com.example.agrisenseai.util.Resource
import com.example.agrisenseai.util.ValidationUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlantViewModel(
    private val plantRepository: PlantRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlantUiState())
    val uiState: StateFlow<PlantUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun loadPlants(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = plantRepository.getPlants(query)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            plants = result.data,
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
            loadPlants(newQuery)
        }
    }

    fun loadPlantDetail(plantId: String) {
        val cached = _uiState.value.plants.firstOrNull { it.id == plantId }
        if (cached != null) {
            _uiState.update { it.copy(selectedPlant = cached) }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = cached == null, errorMessage = null) }
            when (val result = plantRepository.getPlantById(plantId)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedPlant = result.data,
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

    fun clearFormErrors() {
        _uiState.update {
            it.copy(
                nameErrorRes = null,
                speciesErrorRes = null,
                locationErrorRes = null,
                errorMessage = null
            )
        }
    }

    fun consumeEvents() {
        _uiState.update {
            it.copy(
                isFormSaved = false,
                isPlantDeleted = false,
                successMessageRes = null,
                errorMessage = null
            )
        }
    }

    fun savePlant(
        editingPlantId: String?,
        plantName: String,
        species: String,
        location: String,
        newImageUri: Uri?,
        previousLocalImagePath: String?
    ) {
        val nameErr = if (!ValidationUtils.isNotBlank(plantName)) R.string.err_plant_name_required else null
        val speciesErr = if (!ValidationUtils.isNotBlank(species)) R.string.err_species_required else null
        val locErr = if (!ValidationUtils.isNotBlank(location)) R.string.err_location_required else null

        if (nameErr != null || speciesErr != null || locErr != null) {
            _uiState.update {
                it.copy(
                    nameErrorRes = nameErr,
                    speciesErrorRes = speciesErr,
                    locationErrorRes = locErr
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    nameErrorRes = null,
                    speciesErrorRes = null,
                    locationErrorRes = null
                )
            }

            val result = if (editingPlantId.isNullOrBlank()) {
                plantRepository.createPlant(
                    plantName = plantName,
                    species = species,
                    location = location,
                    imageUri = newImageUri
                )
            } else {
                plantRepository.updatePlant(
                    id = editingPlantId,
                    plantName = plantName,
                    species = species,
                    location = location,
                    newImageUri = newImageUri,
                    previousLocalImagePath = previousLocalImagePath
                )
            }

            when (result) {
                is Resource.Success -> {
                    val savedPlant = result.data
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedPlant = savedPlant,
                            isFormSaved = true,
                            successMessageRes = if (editingPlantId.isNullOrBlank()) {
                                R.string.msg_plant_saved
                            } else {
                                R.string.msg_plant_updated
                            }
                        )
                    }
                    loadPlants()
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

    fun deletePlant(plant: PlantDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = plantRepository.deletePlant(plant.id, plant.localImagePath)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedPlant = null,
                            isPlantDeleted = true,
                            successMessageRes = R.string.msg_plant_deleted
                        )
                    }
                    loadPlants()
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

    fun consumeFormSaved() {
        _uiState.update { it.copy(isFormSaved = false) }
    }

    fun consumeDeletedEvent() {
        _uiState.update { it.copy(isPlantDeleted = false) }
    }

    fun resetState() {
        searchJob?.cancel()
        _uiState.value = PlantUiState()
    }
    companion object {
        private const val SEARCH_DEBOUNCE_MS = 300L
    }
}