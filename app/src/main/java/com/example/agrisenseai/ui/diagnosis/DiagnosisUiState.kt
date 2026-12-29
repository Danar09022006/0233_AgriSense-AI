package com.example.agrisenseai.ui.diagnosis

import androidx.annotation.StringRes
import com.example.agrisenseai.data.remote.dto.DiagnosisDto

enum class DiagnosisVerifyFilter(val apiValue: Boolean?) {
    ALL(null),
    VERIFIED(true),
    UNVERIFIED(false)
}

data class DiagnosisUiState(
    val diagnoses: List<DiagnosisDto> = emptyList(),
    val selectedDiagnosis: DiagnosisDto? = null,
    val disclaimer: String? = null,
    val searchQuery: String = "",
    val activePlantIdFilter: String? = null,
    val verifyFilter: DiagnosisVerifyFilter = DiagnosisVerifyFilter.ALL,
    val isAdmin: Boolean = false,
    val isLoading: Boolean = false,
    val isScanning: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    @StringRes val validationErrorRes: Int? = null,
    @StringRes val successMessageRes: Int? = null,
    val scannedDiagnosisId: String? = null,
    val isDiagnosisDeleted: Boolean = false
)