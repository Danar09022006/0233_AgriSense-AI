package com.example.agrisenseai.ui.diagnosis

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenseai.R
import com.example.agrisenseai.data.local.SessionManager
import com.example.agrisenseai.data.repository.DiagnosisRepository
import com.example.agrisenseai.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DiagnosisViewModel(
    private val diagnosisRepository: DiagnosisRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DiagnosisUiState(isAdmin = sessionManager.isAdmin())
    )
    val uiState: StateFlow<DiagnosisUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun isAdmin(): Boolean = sessionManager.isAdmin()

    fun loadDiagnoses(
        plantId: String? = _uiState.value.activePlantIdFilter,
        query: String = _uiState.value.searchQuery,
        filter: DiagnosisVerifyFilter = _uiState.value.verifyFilter
    ) {
        _uiState.update {
            it.copy(
                activePlantIdFilter = plantId,
                searchQuery = query,
                verifyFilter = filter,
                isAdmin = sessionManager.isAdmin()
            )
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = diagnosisRepository.getDiagnoses(
                    search = query,
                    plantId = plantId,
                    verified = filter.apiValue
                )
            ) {
                is Resource.Success -> {
                    _uiState.update { state ->
                        val refreshedSelected = state.selectedDiagnosis?.let { current ->
                            result.data.items.firstOrNull { it.id == current.id } ?: current
                        }
                        state.copy(
                            isLoading = false,
                            diagnoses = result.data.items,
                            selectedDiagnosis = refreshedSelected,
                            disclaimer = result.data.disclaimer ?: state.disclaimer,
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
            loadDiagnoses(query = newQuery)
        }
    }

    fun onVerifyFilterChange(filter: DiagnosisVerifyFilter) {
        loadDiagnoses(filter = filter)
    }

    fun selectDiagnosisById(diagnosisId: String) {
        val currentIsAdmin = sessionManager.isAdmin()
        val found = _uiState.value.diagnoses.firstOrNull { it.id == diagnosisId }
            ?: _uiState.value.selectedDiagnosis?.takeIf { it.id == diagnosisId }

        if (found != null) {
            _uiState.update {
                it.copy(
                    isAdmin = currentIsAdmin,
                    selectedDiagnosis = found,
                    errorMessage = null
                )
            }
            return
        }

        // Jika belum ada di cache lokal, muat ulang dari server lalu cari berdasarkan ID
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = diagnosisRepository.getDiagnoses()) {
                is Resource.Success -> {
                    val target = result.data.items.firstOrNull { it.id == diagnosisId }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            diagnoses = result.data.items,
                            selectedDiagnosis = target,
                            disclaimer = result.data.disclaimer ?: it.disclaimer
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

    fun scanPlantDisease(plantId: String?, imageUri: Uri?) {
        if (plantId.isNullOrBlank()) {
            _uiState.update { it.copy(validationErrorRes = R.string.err_select_plant_first) }
            return
        }
        if (imageUri == null) {
            _uiState.update { it.copy(validationErrorRes = R.string.err_select_image_first) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanning = true,
                    errorMessage = null,
                    validationErrorRes = null,
                    scannedDiagnosisId = null
                )
            }
            when (val result = diagnosisRepository.scanPlantDisease(plantId, imageUri)) {
                is Resource.Success -> {
                    val created = result.data.diagnosis
                    _uiState.update { state ->
                        state.copy(
                            isScanning = false,
                            selectedDiagnosis = created,
                            diagnoses = listOf(created) + state.diagnoses.filterNot { it.id == created.id },
                            disclaimer = result.data.disclaimer ?: state.disclaimer,
                            scannedDiagnosisId = created.id
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isScanning = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun verifyDiagnosis(
        diagnosisId: String,
        isVerified: Boolean,
        expertNotes: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = diagnosisRepository.verifyDiagnosis(diagnosisId, isVerified, expertNotes)) {
                is Resource.Success -> {
                    val updatedFromServer = result.data
                    _uiState.update { state ->
                        // Pertahankan plantName, species, dan ownerName karena PATCH verify hanya mengembalikan kolom tabel ai_diagnoses
                        val previous = state.selectedDiagnosis?.takeIf { it.id == diagnosisId }
                            ?: state.diagnoses.firstOrNull { it.id == diagnosisId }
                        val merged = updatedFromServer.copy(
                            plantName = updatedFromServer.plantName ?: previous?.plantName,
                            species = updatedFromServer.species ?: previous?.species,
                            userId = updatedFromServer.userId ?: previous?.userId,
                            ownerName = updatedFromServer.ownerName ?: previous?.ownerName
                        )
                        state.copy(
                            isSubmitting = false,
                            selectedDiagnosis = merged,
                            diagnoses = state.diagnoses.map { if (it.id == diagnosisId) merged else it },
                            successMessageRes = R.string.msg_diagnosis_verified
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

    fun deleteDiagnosis(diagnosisId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = diagnosisRepository.deleteDiagnosis(diagnosisId)) {
                is Resource.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            selectedDiagnosis = null,
                            diagnoses = state.diagnoses.filterNot { it.id == diagnosisId },
                            isDiagnosisDeleted = true,
                            successMessageRes = R.string.msg_diagnosis_deleted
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
                scannedDiagnosisId = null,
                isDiagnosisDeleted = false,
                successMessageRes = null,
                validationErrorRes = null,
                errorMessage = null
            )
        }
    }

    fun consumeDeletedEvent() {
        _uiState.update { it.copy(isDiagnosisDeleted = false) }
    }

    fun resetState() {
        searchJob?.cancel()
        _uiState.value = DiagnosisUiState(isAdmin = sessionManager.isAdmin())
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 300L
    }
}