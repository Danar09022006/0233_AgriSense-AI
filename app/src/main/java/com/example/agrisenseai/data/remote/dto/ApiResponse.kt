package com.example.agrisenseai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("disclaimer")
    val disclaimer: String? = null,
    @SerializedName("data")
    val data: T? = null
)