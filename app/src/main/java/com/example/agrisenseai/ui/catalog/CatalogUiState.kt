package com.example.agrisenseai.ui.catalog

import androidx.annotation.StringRes
import com.example.agrisenseai.data.remote.dto.CatalogDto

data class CatalogUiState(
    val entries: List<CatalogDto> = emptyList(),
    val selectedEntry: CatalogDto? = null,
    val searchQuery: String = "",
    val isAdmin: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    @StringRes val diseaseNameErrorRes: Int? = null,
    @StringRes val hostPlantErrorRes: Int? = null,
    @StringRes val symptomsErrorRes: Int? = null,
    @StringRes val treatmentGuideErrorRes: Int? = null,
    @StringRes val successMessageRes: Int? = null,
    val isFormSaved: Boolean = false,
    val isEntryDeleted: Boolean = false
)