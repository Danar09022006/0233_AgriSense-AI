package com.example.agrisenseai.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenseai.R
import com.example.agrisenseai.data.local.SessionManager
import com.example.agrisenseai.data.repository.CatalogRepository
import com.example.agrisenseai.util.Resource
import com.example.agrisenseai.util.ValidationUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatalogViewModel(
    private val catalogRepository: CatalogRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CatalogUiState(isAdmin = sessionManager.isAdmin())
    )
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun loadCatalog(query: String = _uiState.value.searchQuery) {
        val currentIsAdmin = sessionManager.isAdmin()
        _uiState.update { it.copy(isAdmin = currentIsAdmin) }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = catalogRepository.getCatalog(query)) {
                is Resource.Success -> {
                    _uiState.update { state ->
                        val refreshedSelected = state.selectedEntry?.let { current ->
                            result.data.firstOrNull { it.id == current.id } ?: current
                        }
                        state.copy(
                            isLoading = false,
                            entries = result.data,
                            selectedEntry = refreshedSelected,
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
            loadCatalog(newQuery)
        }
    }

    fun selectCatalogById(catalogId: String) {
        val currentIsAdmin = sessionManager.isAdmin()
        val found = _uiState.value.entries.firstOrNull { it.id == catalogId }
            ?: _uiState.value.selectedEntry?.takeIf { it.id == catalogId }

        if (found != null) {
            _uiState.update {
                it.copy(
                    isAdmin = currentIsAdmin,
                    selectedEntry = found,
                    errorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isAdmin = currentIsAdmin, isLoading = true, errorMessage = null) }
            when (val result = catalogRepository.getCatalog()) {
                is Resource.Success -> {
                    val target = result.data.firstOrNull { it.id == catalogId }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            entries = result.data,
                            selectedEntry = target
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
                diseaseNameErrorRes = null,
                hostPlantErrorRes = null,
                symptomsErrorRes = null,
                treatmentGuideErrorRes = null,
                errorMessage = null
            )
        }
    }

    fun saveCatalogEntry(
        editingCatalogId: String?,
        diseaseName: String,
        hostPlant: String,
        symptoms: String,
        treatmentGuide: String
    ) {
        val nameErr = if (!ValidationUtils.isNotBlank(diseaseName)) R.string.err_disease_name_required else null
        val hostErr = if (!ValidationUtils.isNotBlank(hostPlant)) R.string.err_host_plant_required else null
        val symptomsErr = if (!ValidationUtils.isNotBlank(symptoms)) R.string.err_symptoms_required else null
        val guideErr = if (!ValidationUtils.isNotBlank(treatmentGuide)) R.string.err_treatment_guide_required else null

        if (nameErr != null || hostErr != null || symptomsErr != null || guideErr != null) {
            _uiState.update {
                it.copy(
                    diseaseNameErrorRes = nameErr,
                    hostPlantErrorRes = hostErr,
                    symptomsErrorRes = symptomsErr,
                    treatmentGuideErrorRes = guideErr
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    diseaseNameErrorRes = null,
                    hostPlantErrorRes = null,
                    symptomsErrorRes = null,
                    treatmentGuideErrorRes = null
                )
            }

            val result = if (editingCatalogId.isNullOrBlank()) {
                catalogRepository.createCatalogEntry(
                    diseaseName = diseaseName,
                    hostPlant = hostPlant,
                    symptoms = symptoms,
                    treatmentGuide = treatmentGuide
                )
            } else {
                catalogRepository.updateCatalogEntry(
                    id = editingCatalogId,
                    diseaseName = diseaseName,
                    hostPlant = hostPlant,
                    symptoms = symptoms,
                    treatmentGuide = treatmentGuide
                )
            }

            when (result) {
                is Resource.Success -> {
                    val savedEntry = result.data
                    val activeAdminName = sessionManager.getUserSession()?.name
                    val enriched = savedEntry.copy(
                        updatedByName = savedEntry.updatedByName ?: activeAdminName
                    )
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedEntry = enriched,
                            isFormSaved = true,
                            successMessageRes = if (editingCatalogId.isNullOrBlank()) {
                                R.string.msg_catalog_saved
                            } else {
                                R.string.msg_catalog_updated
                            }
                        )
                    }
                    loadCatalog()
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

    fun deleteCatalogEntry(catalogId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = catalogRepository.deleteCatalogEntry(catalogId)) {
                is Resource.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            selectedEntry = null,
                            entries = state.entries.filterNot { it.id == catalogId },
                            isEntryDeleted = true,
                            successMessageRes = R.string.msg_catalog_deleted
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
                isEntryDeleted = false,
                successMessageRes = null,
                errorMessage = null
            )
        }
    }

    fun consumeFormSaved() {
        _uiState.update { it.copy(isFormSaved = false) }
    }

    fun consumeDeletedEvent() {
        _uiState.update { it.copy(isEntryDeleted = false) }
    }

    fun resetState() {
        searchJob?.cancel()
        _uiState.value = CatalogUiState(isAdmin = sessionManager.isAdmin())
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 300L
    }
}