package com.example.agrisenseai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PlantDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("plant_name")
    val plantName: String,
    @SerializedName("species")
    val species: String,
    @SerializedName("location")
    val location: String,
    @SerializedName("local_image_path")
    val localImagePath: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class PlantRequest(
    @SerializedName("plant_name")
    val plantName: String,
    @SerializedName("species")
    val species: String,
    @SerializedName("location")
    val location: String,
    @SerializedName("local_image_path")
    val localImagePath: String? = null
)