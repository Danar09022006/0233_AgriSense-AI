package com.example.agrisenseai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DiagnosisDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("plant_id")
    val plantId: String,
    @SerializedName("plant_name")
    val plantName: String? = null,
    @SerializedName("species")
    val species: String? = null,
    @SerializedName("user_id")
    val userId: String? = null,
    @SerializedName("owner_name")
    val ownerName: String? = null,
    @SerializedName("disease_name")
    val diseaseName: String,
    @SerializedName("confidence_score")
    val confidenceScore: Double,
    @SerializedName("symptoms")
    val symptoms: String,
    @SerializedName("treatment_recommendation")
    val treatmentRecommendation: String,
    @SerializedName("is_verified_by_expert")
    val isVerifiedByExpert: Boolean = false,
    @SerializedName("expert_notes")
    val expertNotes: String? = null,
    @SerializedName("scan_date")
    val scanDate: String? = null
)

data class ScanDiagnosisRequest(
    @SerializedName("plant_id")
    val plantId: String,
    @SerializedName("image_base64")
    val imageBase64: String,
    @SerializedName("mime_type")
    val mimeType: String
)

data class VerifyDiagnosisRequest(
    @SerializedName("is_verified_by_expert")
    val isVerifiedByExpert: Boolean,
    @SerializedName("expert_notes")
    val expertNotes: String?
)