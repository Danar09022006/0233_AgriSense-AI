package com.example.agrisenseai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CatalogDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("disease_name")
    val diseaseName: String,
    @SerializedName("host_plant")
    val hostPlant: String,
    @SerializedName("symptoms")
    val symptoms: String,
    @SerializedName("treatment_guide")
    val treatmentGuide: String,
    @SerializedName("updated_by")
    val updatedBy: String? = null,
    @SerializedName("updated_by_name")
    val updatedByName: String? = null
)

data class CatalogRequest(
    @SerializedName("disease_name")
    val diseaseName: String,
    @SerializedName("host_plant")
    val hostPlant: String,
    @SerializedName("symptoms")
    val symptoms: String,
    @SerializedName("treatment_guide")
    val treatmentGuide: String
)